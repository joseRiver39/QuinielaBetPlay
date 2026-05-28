package com.quinielabetplay.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.quinielabetplay.MainActivity
import com.quinielabetplay.R
import com.quinielabetplay.utils.NotificationUtils

// Responsabilidad: Servicio FCM — gestiona tokens nuevos y mensajes push entrantes.
class QuinielaFirebaseMessagingService : FirebaseMessagingService() {

    // Se llama cuando se genera un nuevo token FCM (primer inicio o después de borrar datos)
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        guardarTokenEnFirestore(token)
    }

    // Se llama cuando llega una notificación push con la app en primer o segundo plano
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "QuinielaBetPlay"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Tienes una novedad en tu quiniela 🏆"

        mostrarNotificacion(title, body)
    }

    // Guarda el token FCM en Firestore bajo usuarios/{userId}/fcmToken
    private fun guardarTokenEnFirestore(token: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(userId)
            .update("fcmToken", token)
            .addOnFailureListener {
                // Si el documento no existe aún, créalo con set
                FirebaseFirestore.getInstance()
                    .collection("usuarios")
                    .document(userId)
                    .set(mapOf("fcmToken" to token))
            }
    }

    // Construye y muestra la notificación local
    private fun mostrarNotificacion(title: String, body: String) {
        // Intent que abre MainActivity al tocar la notificación
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, NotificationUtils.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(0xFF1B5E20.toInt())
            .build()

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
