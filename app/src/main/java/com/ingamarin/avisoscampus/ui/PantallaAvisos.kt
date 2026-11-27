package com.ingamarin.avisoscampus.ui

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

    // Ya viene hecho: el ViewModel emite un evento y la pantalla (que si tiene Context) notifica.
    LaunchedEffect(Unit) {
        vm.eventos.collect { aviso ->
            val mostrado = Notificador.mostrar(contexto, aviso)
            // TODO Paso 8: si no se mostro, avisar al ViewModel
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
            Text("TODO Paso 2: estado del permiso y botón Permitir notificaciones")
        }
        Tarjeta("Avisos") {
            Text("TODO Paso 3: botón Mostrar aviso")
        }
        Tarjeta("Recordatorio") {
            Text("TODO Paso 5: Recordar en 10 s, Cancelar y Faltan N s")
        }
        Tarjeta("Receptor de anuncios") {
            Text("TODO Paso 6: switch Escuchar el modo avión")
        }
        Tarjeta("Historial") {
            Text("TODO Paso 7: lista de avisos")
        }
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
