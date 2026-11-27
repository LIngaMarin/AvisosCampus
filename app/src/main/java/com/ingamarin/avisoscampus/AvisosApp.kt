package com.ingamarin.avisoscampus

import android.app.Application

/** [G] Se crea antes que cualquier pantalla: aqui se crea el canal una sola vez. */
class AvisosApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // TODO Paso 1: Notificador.crearCanal(this)
    }
}
