package com.ingamarin.avisoscampus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ingamarin.avisoscampus.data.AvisosRepository
import com.ingamarin.avisoscampus.model.Aviso
import com.ingamarin.avisoscampus.model.Origen
import com.ingamarin.avisoscampus.model.PermisoUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** [Fase 2] Evento para la pantalla: el aviso y si debe ir por el canal Urgentes. */
data class EventoAviso(val aviso: Aviso, val urgente: Boolean = false)

/** [G] Lo completas en los pasos 2 a 8. Prohibido: Context, NotificationManager y BroadcastReceiver. */
class AvisosViewModel(private val repo: AvisosRepository) : ViewModel() {

    val avisos: StateFlow<List<Aviso>> = repo.avisos

    // Evento de una sola vez: "muestra esta notificacion".
    // El ViewModel NO tiene Context: lo recibe la pantalla.
    private val _eventos = MutableSharedFlow<EventoAviso>()
    val eventos: SharedFlow<EventoAviso> = _eventos.asSharedFlow()

    private val _permiso = MutableStateFlow<PermisoUi>(PermisoUi.SinPedir)
    val permiso: StateFlow<PermisoUi> = _permiso.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    /** La pantalla avisa la respuesta del usuario (o que ya estaba concedido). */
    fun permisoRespondido(concedido: Boolean) {
        _permiso.value = if (concedido) PermisoUi.Concedido else PermisoUi.Denegado
        if (concedido) _mensaje.value = null // Paso 8: con permiso, el mensaje de error se quita solo
    }

    /** Boton "Mostrar aviso": se anota en el historial y se pide a la pantalla que lo notifique. */
    fun avisarAhora() {
        viewModelScope.launch {
            val aviso = repo.registrar("Tarea lista", "Tu entrega fue registrada", Origen.BOTON)
            _eventos.emit(EventoAviso(aviso))
        }
    }

    // ---- Paso 5: recordatorio con cuenta regresiva (corrutina + Job, como en la Semana 14) ----
    private var trabajo: Job? = null
    private val _faltan = MutableStateFlow<Int?>(null)
    /** Segundos que faltan, o null si no hay recordatorio activo. */
    val faltan: StateFlow<Int?> = _faltan.asStateFlow()

    fun recordarEn(segundos: Int = 10) {
        if (trabajo?.isActive == true) return // ya hay uno corriendo
        trabajo = viewModelScope.launch {
            try {
                for (s in segundos downTo 1) {
                    _faltan.value = s
                    delay(1000) // si se cancela, la corrutina se detiene aqui
                }
                val aviso = repo.registrar("Recordatorio", "Revisa tu laboratorio pendiente", Origen.RECORDATORIO)
                _eventos.emit(EventoAviso(aviso, urgente = true)) // [Fase 2] el recordatorio va por Urgentes
            } finally {
                _faltan.value = null // termine bien o cancelado
            }
        }
    }

    /** Cancela el Job: no se registra ni se emite ningun aviso. */
    fun cancelarRecordatorio() {
        trabajo?.cancel()
    }

    // ---- Paso 6: receptor del modo avion (el ViewModel NO conoce el BroadcastReceiver) ----
    private val _escuchandoAvion = MutableStateFlow(false)
    val escuchandoAvion: StateFlow<Boolean> = _escuchandoAvion.asStateFlow()

    /** Switch "Escuchar el modo avion". */
    fun cambiarEscucha(valor: Boolean) {
        _escuchandoAvion.value = valor
    }

    /** La pantalla lo llama cuando el receptor recibe el anuncio. */
    fun alCambiarModoAvion(activo: Boolean) {
        viewModelScope.launch {
            val aviso = repo.registrar("Modo avión", if (activo) "Activado" else "Desactivado", Origen.MODO_AVION)
            _eventos.emit(EventoAviso(aviso))
        }
    }

    // ---- [Fase 2] Receptor del cargador, con su propio switch ----
    private val _escuchandoCargador = MutableStateFlow(false)
    val escuchandoCargador: StateFlow<Boolean> = _escuchandoCargador.asStateFlow()

    fun cambiarEscuchaCargador(valor: Boolean) {
        _escuchandoCargador.value = valor
    }

    /** La pantalla lo llama cuando el receptor recibe POWER_CONNECTED o POWER_DISCONNECTED. */
    fun alCambiarCargador(conectado: Boolean) {
        viewModelScope.launch {
            val aviso = repo.registrar("Cargador", if (conectado) "Conectado" else "Desconectado", Origen.CARGADOR)
            _eventos.emit(EventoAviso(aviso))
        }
    }

    /** Paso 8: la pantalla avisa que no pudo mostrar la notificacion (permiso denegado). */
    fun noSePudoMostrar() {
        _mensaje.value = "Sin permiso: el aviso se guardó en el historial, pero no se mostró"
    }
}
