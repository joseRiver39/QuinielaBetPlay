package com.quinielabetplay.utils

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

// Responsabilidad: Utilidades para crear el canal de notificaciones y solicitar permiso POST_NOTIFICATIONS.
object NotificationUtils {

    const val CHANNEL_ID   = "quiniela_channel"
    const val CHANNEL_NAME = "Quiniela BetPlay"
    const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001

    /**
     * Crea el canal de notificaciones requerido para Android 8+ (API 26+).
     * Debe llamarse al iniciar la app (en MainActivity.onCreate).
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de jornadas y votaciones de QuinielaBetPlay"
                enableLights(true)
                enableVibration(true)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Solicita el permiso POST_NOTIFICATIONS en Android 13+ (API 33+).
     * Llamar desde MainActivity después de onCreate.
     */
    fun requestNotificationPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(activity, permission)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(permission),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    /**
     * Verifica si el permiso de notificaciones está concedido.
     */
    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Permisos anteriores a Android 13 no requieren solicitud explícita
        }
    }
}
