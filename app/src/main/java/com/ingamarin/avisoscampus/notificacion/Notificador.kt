package com.ingamarin.avisoscampus.notificacion

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ingamarin.avisoscampus.MainActivity
import com.ingamarin.avisoscampus.R
import com.ingamarin.avisoscampus.model.Aviso

/** [G] Todo lo que toca el sistema de notificaciones vive aqui (no en el ViewModel). */
object Notificador {
    const val CANAL = "avisos"
    /** [Fase 2] Canal de importancia alta: la notificacion aparece emergente (heads-up). */
    const val CANAL_URGENTE = "urgentes"

    /** Crea el canal "Avisos" (Android 8+). Si ya existe, Android no lo duplica. */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL, "Avisos", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Avisos de tareas y del modo avión"
            }
            // [Fase 2] Segundo canal: IMPORTANCE_HIGH hace que la notificacion salga emergente
            val urgente = NotificationChannel(CANAL_URGENTE, "Urgentes", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Recordatorios que no puedes dejar pasar"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannels(listOf(canal, urgente))
        }
    }

    /** Antes de Android 13 no se pide permiso: siempre true. Desde Android 13 se revisa POST_NOTIFICATIONS. */
    fun tienePermiso(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Muestra el aviso como notificacion. Devuelve false (sin lanzar error) si no hay permiso.
     * El permiso ya se revisa al inicio, por eso se suprime la advertencia de notify.
     */
    @SuppressLint("MissingPermission")
    fun mostrar(context: Context, aviso: Aviso, urgente: Boolean = false): Boolean {
        if (!tienePermiso(context)) return false

        // Al tocar la notificacion se abre MainActivity. FLAG_IMMUTABLE: nadie puede modificar este Intent.
        val intent = Intent(context, MainActivity::class.java)
        val pendiente = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        // [Fase 2] El ViewModel decide si es urgente; aqui solo se elige el canal
        val canal = if (urgente) CANAL_URGENTE else CANAL
        val notificacion = NotificationCompat.Builder(context, canal)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(aviso.titulo)
            .setContentText(aviso.texto)
            // [Fase 2] Al expandir la notificacion se ve el texto completo con su detalle
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${aviso.texto}\n\nOrigen: ${aviso.origen.texto} · Registrado a las ${aviso.hora}")
            )
            .setPriority(if (urgente) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendiente)
            .setAutoCancel(true) // al tocarla, la notificacion se quita
            .build()

        // Cada aviso usa su propio id: dos avisos = dos notificaciones distintas
        NotificationManagerCompat.from(context).notify(aviso.id, notificacion)
        return true
    }
}
