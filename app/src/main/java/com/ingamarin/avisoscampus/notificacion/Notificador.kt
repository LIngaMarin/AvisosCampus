package com.ingamarin.avisoscampus.notificacion

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.ingamarin.avisoscampus.model.Aviso

/** [G] Todo lo que toca el sistema de notificaciones vive aqui (no en el ViewModel). */
object Notificador {
    const val CANAL = "avisos"

    /** Crea el canal "Avisos" (Android 8+). Si ya existe, Android no lo duplica. */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL, "Avisos", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Avisos de tareas, recordatorios y del modo avión"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(canal)
        }
    }

    // TODO Paso 2: fun tienePermiso(context: Context): Boolean

    fun mostrar(context: Context, aviso: Aviso): Boolean {
        // TODO Paso 3.1: si no tienePermiso(context) -> return false
        // TODO Paso 3.2: construir la notificacion con NotificationCompat.Builder
        // TODO Paso 3.3: NotificationManagerCompat.from(context).notify(aviso.id, ...)
        return true
    }
}
