package com.ingamarin.avisoscampus.ui

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.provider.Settings
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.DisposableEffect
import androidx.core.content.ContextCompat
import com.ingamarin.avisoscampus.receiver.CargadorReceiver
import com.ingamarin.avisoscampus.receiver.ModoAvionReceiver
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import com.ingamarin.avisoscampus.model.PermisoUi
import com.ingamarin.avisoscampus.ui.theme.GrisEstado
import com.ingamarin.avisoscampus.ui.theme.RojoEstado
import com.ingamarin.avisoscampus.ui.theme.VerdeEstado
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ingamarin.avisoscampus.notificacion.Notificador
import com.ingamarin.avisoscampus.viewmodel.AvisosViewModel

/** [G] Pantalla principal: una tarjeta por funcion. Las completas en los pasos 2 a 8. */
@Composable
fun PantallaAvisos(vm: AvisosViewModel, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val permiso by vm.permiso.collectAsState()
    val faltan by vm.faltan.collectAsState()
    val escuchando by vm.escuchandoAvion.collectAsState()
    val escuchandoCargador by vm.escuchandoCargador.collectAsState()

    // [Fase 2] Receptor del cargador: mismo patron, registrado solo con su switch y quitado en onDispose
    DisposableEffect(escuchandoCargador) {
        if (escuchandoCargador) {
            val receptor = CargadorReceiver { conectado -> vm.alCambiarCargador(conectado) }
            val filtro = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
            ContextCompat.registerReceiver(contexto, receptor, filtro, ContextCompat.RECEIVER_NOT_EXPORTED)
            onDispose { contexto.unregisterReceiver(receptor) }
        } else {
            onDispose { }
        }
    }
    val avisos by vm.avisos.collectAsState()
    val mensaje by vm.mensaje.collectAsState()

    // Paso 6: el receptor se registra solo mientras el switch esta activo
    // y SIEMPRE se quita en onDispose (al apagar el switch, rotar o salir).
    DisposableEffect(escuchando) {
        if (escuchando) {
            val receptor = ModoAvionReceiver { activo -> vm.alCambiarModoAvion(activo) }
            ContextCompat.registerReceiver(
                contexto,
                receptor,
                IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            onDispose { contexto.unregisterReceiver(receptor) }
        } else {
            onDispose { }
        }
    }

    // Paso 2: cuadro de permiso que dibuja Android. La respuesta va al ViewModel.
    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        vm.permisoRespondido(concedido)
    }

    // Al iniciar: si el permiso ya estaba concedido, se avisa al ViewModel.
    LaunchedEffect(Unit) {
        if (Notificador.tienePermiso(contexto)) vm.permisoRespondido(true)
    }

    // Ya viene hecho: el ViewModel emite un evento y la pantalla (que si tiene Context) notifica.
    LaunchedEffect(Unit) {
        vm.eventos.collect { evento ->
            val mostrado = Notificador.mostrar(contexto, evento.aviso, evento.urgente)
            if (!mostrado) vm.noSePudoMostrar() // Paso 8: sin permiso, la app no se cae
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Tarjeta("Permiso de notificaciones") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Estado:")
                EtiquetaPermiso(permiso)
            }
            Button(onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    lanzador.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    vm.permisoRespondido(true) // antes de Android 13 no hay que pedirlo
                }
            }) {
                Text("Permitir notificaciones")
            }

            // Paso 8: recuadro de error y acceso a los ajustes de notificaciones de la app
            mensaje?.let { texto ->
                Text(
                    texto,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                )
            }
            if (permiso == PermisoUi.Denegado || mensaje != null) {
                OutlinedButton(onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
                    contexto.startActivity(intent)
                }) {
                    Text("Abrir ajustes")
                }
            }
        }
        Tarjeta("Avisos") {
            Button(onClick = { vm.avisarAhora() }) {
                Text("Mostrar aviso")
            }
        }
        Tarjeta("Recordatorio") {
            val activo = faltan != null
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.recordarEn(10) }, enabled = !activo) {
                    Text("Recordar en 10 s")
                }
                OutlinedButton(onClick = { vm.cancelarRecordatorio() }, enabled = activo) {
                    Text("Cancelar")
                }
            }
            Text(
                if (activo) "Faltan $faltan s" else "Sin recordatorio activo",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal
            )
        }
        Tarjeta("Receptor de anuncios") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Escuchar el modo avión")
                Switch(checked = escuchando, onCheckedChange = { vm.cambiarEscucha(it) })
            }
            Text(
                "Activa o desactiva el modo avión desde el panel rápido para probar.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Escuchar el cargador")
                Switch(checked = escuchandoCargador, onCheckedChange = { vm.cambiarEscuchaCargador(it) })
            }
        }
        HistorialAvisos(avisos)
    }
}

/** [E] Tarjeta con el titulo en azul. */
@Composable
fun Tarjeta(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            contenido()
        }
    }
}

/** Etiqueta de color: Sin pedir (gris), Permitido (verde) o Denegado (rojo). */
@Composable
fun EtiquetaPermiso(permiso: PermisoUi) {
    val (texto, color) = when (permiso) {
        PermisoUi.SinPedir -> "Sin pedir" to GrisEstado
        PermisoUi.Concedido -> "Permitido" to VerdeEstado
        PermisoUi.Denegado -> "Denegado" to RojoEstado
    }
    Text(
        texto,
        color = Color.White,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .background(color, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}
