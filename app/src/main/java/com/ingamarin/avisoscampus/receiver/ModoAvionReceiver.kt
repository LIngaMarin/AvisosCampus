package com.ingamarin.avisoscampus.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Escucha el anuncio del sistema cuando se activa o desactiva el modo avion.
 * onReceive es corto: solo lee el dato y lo pasa por la funcion alCambiar.
 * No notifica ni guarda nada aqui (eso lo decide el ViewModel).
 */
class ModoAvionReceiver(private val alCambiar: (Boolean) -> Unit) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_AIRPLANE_MODE_CHANGED) {
            alCambiar(intent.getBooleanExtra("state", false))
        }
    }
}
