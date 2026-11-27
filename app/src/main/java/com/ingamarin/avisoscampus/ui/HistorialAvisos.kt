package com.ingamarin.avisoscampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ingamarin.avisoscampus.model.Aviso
import com.ingamarin.avisoscampus.model.Origen
import com.ingamarin.avisoscampus.ui.theme.Azul
import com.ingamarin.avisoscampus.ui.theme.Morado
import com.ingamarin.avisoscampus.ui.theme.Naranja
import com.ingamarin.avisoscampus.ui.theme.VerdeEstado

/**
 * Tarjeta Historial: los 20 avisos mas recientes (el Repository ya los guarda con lo mas reciente arriba).
 * No conoce el ViewModel: solo recibe la lista.
 * Usa Column + forEach (no LazyColumn) porque la pantalla ya se desplaza.
 */
@Composable
fun HistorialAvisos(avisos: List<Aviso>) {
    Tarjeta("Historial") {
        if (avisos.isEmpty()) {
            Text("Sin avisos todavía", style = MaterialTheme.typography.bodyMedium)
        } else {
            avisos.take(20).forEachIndexed { i, aviso ->
                if (i > 0) HorizontalDivider()
                FilaAviso(aviso)
            }
        }
    }
}

@Composable
private fun FilaAviso(aviso: Aviso) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EtiquetaOrigen(aviso.origen)
        Column(Modifier.weight(1f)) {
            Text(aviso.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(aviso.texto, style = MaterialTheme.typography.bodySmall)
        }
        Text(aviso.hora, style = MaterialTheme.typography.labelMedium)
    }
}

/** Etiqueta de color con el origen del aviso. */
@Composable
private fun EtiquetaOrigen(origen: Origen) {
    val color = when (origen) {
        Origen.BOTON -> Azul
        Origen.RECORDATORIO -> Naranja
        Origen.MODO_AVION -> Morado
        Origen.CARGADOR -> VerdeEstado
    }
    Text(
        origen.texto,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .background(color, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
