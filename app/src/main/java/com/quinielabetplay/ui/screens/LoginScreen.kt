package com.quinielabetplay.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.quinielabetplay.viewmodel.AuthUiState
import com.quinielabetplay.viewmodel.AuthViewModel

// Responsabilidad: Pantalla de Login con Google. Presenta la marca y gestiona el flujo del Google Sign-In con Firebase.

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToHome: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // TODO: Consigue tu Web Client ID en la consola de Firebase (Configuración del proyecto > Google Sign-In)
    // El Web Client ID vincula de forma segura tu aplicación de Android con tu base de datos de Firebase Auth.
    val webClientId = "426803181252-onprttpvhldovu4rcv3u42f6vqaccf33.apps.googleusercontent.com"

    val googleSignInOptions = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
    }

    val googleSignInClient = remember {
        GoogleSignIn.getClient(context, googleSignInOptions)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    viewModel.signInWithGoogle(idToken)
                } else {
                    Toast.makeText(context, "Error: Token de Google nulo", Toast.LENGTH_SHORT).show()
                }
            } catch (e: ApiException) {
                Toast.makeText(context, "Error en Google Sign-In: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Navega a Home si el usuario ya está logueado
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.LoggedIn) {
            onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F3E10), // Verde ultra oscuro de fondo
                        Color(0xFF121212)  // Transición a negro material
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 1. Logo Vectorial de Balón de Fútbol Estilizado
            SoccerBallLogo()

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Título de la aplicación en grande
            Text(
                text = "QuinielaBetPlay",
                color = MaterialTheme.colorScheme.secondary, // Amarillo fútbol
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Subtítulo con propuesta de valor de la app
            Text(
                text = "Predice. Compite. Gana puntos.",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 4. Indicador de carga o botón de Google
            when (uiState) {
                is AuthUiState.Loading -> {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(48.dp)
                    )
                }
                is AuthUiState.Error -> {
                    Text(
                        text = (uiState as AuthUiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    GoogleSignInButton(
                        onClick = { launcher.launch(googleSignInClient.signInIntent) }
                    )
                }
                else -> {
                    GoogleSignInButton(
                        onClick = { launcher.launch(googleSignInClient.signInIntent) }
                    )
                }
            }
        }
    }
}

/**
 * Representación vectorial nativa de un Balón de Fútbol con Canvas.
 * Evita el uso de archivos PNG o vectoriales externos y garantiza excelente rendimiento y look premium.
 */
@Composable
fun SoccerBallLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFFCCCCCC))))
            .border(4.dp, MaterialTheme.colorScheme.secondary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2

            // Pentágono central negro
            val pentagonPath = Path().apply {
                val side = radius * 0.35f
                moveTo(center.x, center.y - side)
                for (i in 1..4) {
                    val angle = Math.toRadians(90.0 + i * 72.0)
                    lineTo(
                        (center.x + side * Math.cos(angle)).toFloat(),
                        (center.y - side * Math.sin(angle)).toFloat()
                    )
                }
                close()
            }
            drawPath(pentagonPath, color = Color(0xFF1E1E1E))

            // Líneas que conectan el centro con la circunferencia (Costuras del balón)
            for (i in 0..4) {
                val angle = Math.toRadians(90.0 + i * 72.0)
                val startX = (center.x + (radius * 0.35f) * Math.cos(angle)).toFloat()
                val startY = (center.y - (radius * 0.35f) * Math.sin(angle)).toFloat()
                
                val endX = (center.x + radius * Math.cos(angle)).toFloat()
                val endY = (center.y - radius * Math.sin(angle)).toFloat()

                drawLine(
                    color = Color(0xFF1E1E1E),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 4f
                )
            }
        }
    }
}

/**
 * Botón oficial de inicio de sesión con Google.
 * Diseñado según los lineamientos oficiales de marca de Google.
 */
@Composable
fun GoogleSignInButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF1F1F1F)
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Icono "G" de Google dibujado de manera compacta con Canvas para alineación impecable
            Canvas(modifier = Modifier.size(18.dp)) {
                val w = size.width
                val h = size.height
                
                // Color azul (G superior derecha)
                drawArc(
                    color = Color(0xFF4285F4),
                    startAngle = -45f,
                    sweepAngle = 180f,
                    useCenter = true
                )
                // Color verde (G inferior)
                drawArc(
                    color = Color(0xFF34A853),
                    startAngle = 45f,
                    sweepAngle = 90f,
                    useCenter = true
                )
                // Color amarillo (G izquierda)
                drawArc(
                    color = Color(0xFFFBBC05),
                    startAngle = 135f,
                    sweepAngle = 90f,
                    useCenter = true
                )
                // Color rojo (G superior)
                drawArc(
                    color = Color(0xFFEA4335),
                    startAngle = 225f,
                    sweepAngle = 90f,
                    useCenter = true
                )
                // Círculo interno blanco para el recorte de la G
                drawCircle(
                    color = Color.White,
                    radius = w * 0.35f,
                    center = Offset(w / 2, h / 2)
                )
                // Barra horizontal de la "G"
                drawRect(
                    color = Color(0xFF4285F4),
                    topLeft = Offset(w * 0.5f, h * 0.42f),
                    size = androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.16f)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Continuar con Google",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.25.sp,
                color = Color(0xFF1F1F1F)
            )
        }
    }
}
