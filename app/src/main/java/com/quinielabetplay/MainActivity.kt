package com.quinielabetplay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.google.android.gms.ads.MobileAds
import com.quinielabetplay.navigation.AppNavigation
import com.quinielabetplay.ui.theme.QuinielaBetPlayTheme
import com.quinielabetplay.utils.NotificationUtils
import com.quinielabetplay.viewmodel.AuthViewModel

// Responsabilidad: Punto de entrada principal de QuinielaBetPlay.
// Inicializa AdMob, canal de notificaciones y solicita permiso POST_NOTIFICATIONS.

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar AdMob (debe llamarse antes de cargar cualquier anuncio)
        MobileAds.initialize(this) {}

        // Crear el canal de notificaciones (requerido para Android 8+)
        NotificationUtils.createNotificationChannel(this)

        // Solicitar permiso de notificaciones (Android 13+)
        NotificationUtils.requestNotificationPermission(this)

        enableEdgeToEdge()

        setContent {
            QuinielaBetPlayTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(viewModel = authViewModel)
                }
            }
        }
    }
}