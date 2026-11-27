package com.ingamarin.avisoscampus

import android.app.Application
import com.ingamarin.avisoscampus.notificacion.Notificador

/** [G] Se crea antes que cualquier pantalla: aqui se crea el canal una sola vez. */
class AvisosApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notificador.crearCanal(this) // una sola vez, al iniciar la app
    }
}
