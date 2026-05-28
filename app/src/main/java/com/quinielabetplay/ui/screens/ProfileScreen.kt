package com.quinielabetplay.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import com.quinielabetplay.utils.ConfigManager
import com.quinielabetplay.utils.Constants
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.quinielabetplay.ui.components.MainTopBar
import com.quinielabetplay.viewmodel.AuthUiState
import com.quinielabetplay.viewmodel.AuthViewModel
import com.quinielabetplay.ui.components.BannerAdView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

private data class UserStats(
    val puntos: Int = 0,
    val posicion: String = "\u2014",
    val aciertos: Int = 0
)

// Responsabilidad: Pantalla de perfil de usuario. Muestra información de la cuenta de Google, estadísticas y cierre de sesión.

@Composable
fun ProfileScreen(
    viewModel: AuthViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToAdmin: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // Redirección automática a Login cuando se cierra la sesión
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.LoggedOut) {
            onNavigateToLogin()
        }
    }

    var adminEmails by remember { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(Unit) {
        adminEmails = ConfigManager.getAdminEmails()
    }

    var userStats by remember { mutableStateOf(UserStats()) }
    LaunchedEffect(uiState) {
        val user = (uiState as? AuthUiState.LoggedIn)?.user ?: return@LaunchedEffect
        val uid = user.uid
        try {
            val db = FirebaseFirestore.getInstance()
            val rankingSnapshot = db.collection("ranking")
                .orderBy("puntosTotal", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()
            val index = rankingSnapshot.documents.indexOfFirst { it.id == uid }
            if (index >= 0) {
                val doc = rankingSnapshot.documents[index]
                userStats = UserStats(
                    puntos = (doc.getLong("puntosTotal") ?: 0L).toInt(),
                    posicion = "#${index + 1}",
                    aciertos = (doc.getLong("aciertosTotal") ?: 0L).toInt()
                )
            }
        } catch (_: Exception) { }
    }

    Scaffold(
        topBar = {
            MainTopBar(
                title = "Mi Perfil",
                onNotificationClick = {
                    Toast.makeText(context, "Notificaciones próximamente", Toast.LENGTH_SHORT).show()
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            Color(0xFF0F2610) // Tono verde oscuro
                        )
                    )
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Obtener datos del usuario logueado de Firebase Auth
                val user = (uiState as? AuthUiState.LoggedIn)?.user

                val name = user?.displayName ?: "Usuario Quiniela"
                val email = user?.email ?: "correo@ejemplo.com"
                val photoUrl = user?.photoUrl?.toString()

                // 1. Imagen de perfil con Coil e indicador circular premium
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        .border(3.dp, MaterialTheme.colorScheme.secondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUrl != null) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Iniciales del usuario como respaldo
                        Text(
                            text = name.take(1).uppercase(),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Nombre del usuario
                Text(
                    text = name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                // 3. Email del usuario
                Text(
                    text = email,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 4. Card con estadísticas ficticias
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Estadísticas Temporada",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(label = "Puntos", value = "${userStats.puntos}", emoji = "\u2B50")
                            StatItem(label = "Posici\u00f3n", value = userStats.posicion, emoji = "\uD83C\uDFC6")
                            StatItem(label = "Aciertos", value = "${userStats.aciertos}", emoji = "\u2705")
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Botón Panel Admin (solo visible para admins)
                if (email in (adminEmails ?: Constants.ADMIN_EMAILS.toSet())) {
                    Button(
                        onClick = onNavigateToAdmin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1B5E20).copy(alpha = 0.2f),
                            contentColor = Color(0xFFFDD835)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFFDD835)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Panel Admin",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Panel Admin",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 5. Botón de Cerrar Sesión
                Button(
                    onClick = { viewModel.signOut() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Cerrar Sesión",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cerrar sesión",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

            }
            BannerAdView(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            )
        }
    }
}

// El borde de BorderStroke se importa de forma nativa desde androidx.compose.foundation.BorderStroke

/**
 * Componente individual para representar estadísticas de perfil
 */
@Composable
fun StatItem(label: String, value: String, emoji: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}
