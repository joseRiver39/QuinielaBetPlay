package com.quinielabetplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.quinielabetplay.utils.ConfigManager
import com.quinielabetplay.utils.Constants
import com.quinielabetplay.viewmodel.AdminViewModel

private val DarkGreen = Color(0xFF0A1F0A)
private val PrimaryGreen = Color(0xFF1B5E20)
private val AccentYellow = Color(0xFFFDD835)
private val SurfaceCard = Color(0xFF1E2A1E)
private val TextSecondary = Color(0xFF9AA3A8)
private val InputBg = Color(0xFF162016)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    val mensaje by viewModel.mensaje.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val currentEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
    var adminEmails by remember { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(Unit) {
        adminEmails = ConfigManager.getAdminEmails()
    }
    val esAdmin = currentEmail in (adminEmails ?: Constants.ADMIN_EMAILS.toSet())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = AccentYellow,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Panel Admin",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkGreen)
            )
        },
        containerColor = DarkGreen
    ) { paddingValues ->
        if (!esAdmin) {
            // Acceso denegado
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFFEF5350),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Acceso restringido",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Solo los administradores pueden ver esta sección.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
            return@Scaffold
        }

        // Panel Admin real
        var idEvent by remember { mutableStateOf("") }
        var equipoLocal by remember { mutableStateOf("") }
        var equipoVisitante by remember { mutableStateOf("") }
        var golesLocal by remember { mutableStateOf("") }
        var golesVisitante by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sección ingresar resultado
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "⚽ Ingresar Resultado",
                        color = AccentYellow,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AdminTextField(
                        value = idEvent,
                        onValueChange = { idEvent = it },
                        label = "ID del Evento (idEvent de TheSportsDB)",
                        keyboardType = KeyboardType.Number
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    AdminTextField(
                        value = equipoLocal,
                        onValueChange = { equipoLocal = it },
                        label = "Equipo Local"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    AdminTextField(
                        value = equipoVisitante,
                        onValueChange = { equipoVisitante = it },
                        label = "Equipo Visitante"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Marcador
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AdminTextField(
                            value = golesLocal,
                            onValueChange = { golesLocal = it },
                            label = "Goles Local",
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number
                        )
                        Text(
                            text = "–",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        AdminTextField(
                            value = golesVisitante,
                            onValueChange = { golesVisitante = it },
                            label = "Goles Visitante",
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val gl = golesLocal.toIntOrNull() ?: return@Button
                            val gv = golesVisitante.toIntOrNull() ?: return@Button
                            if (idEvent.isBlank() || equipoLocal.isBlank() || equipoVisitante.isBlank()) return@Button
                            viewModel.ingresarResultado(
                                idEvent = idEvent.trim(),
                                equipoLocal = equipoLocal.trim(),
                                equipoVisitante = equipoVisitante.trim(),
                                golesL = gl,
                                golesV = gv
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Calcular y distribuir puntos",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    // Mensaje de feedback
                    mensaje?.let { msg ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (msg.startsWith("✅")) Color(0xFF1B5E20).copy(alpha = 0.5f)
                                    else Color(0xFFB71C1C).copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = msg, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Sección Enviar Notificación FCM
            var tituloNotif by remember { mutableStateOf("") }
            var mensajeNotif by remember { mutableStateOf("") }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "🔔 Enviar Notificación Push",
                        color = AccentYellow,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AdminTextField(
                        value = tituloNotif,
                        onValueChange = { tituloNotif = it },
                        label = "Título (Ej: ¡Nueva Jornada!)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    AdminTextField(
                        value = mensajeNotif,
                        onValueChange = { mensajeNotif = it },
                        label = "Mensaje / Cuerpo"
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (tituloNotif.isBlank() || mensajeNotif.isBlank()) return@Button
                            viewModel.enviarNotificacion(tituloNotif.trim(), mensajeNotif.trim())
                            tituloNotif = ""
                            mensajeNotif = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Enviar Recordatorio de Votos",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            // Info admin
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "ℹ️ Información",
                        color = AccentYellow,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• El ID del evento lo obtienes desde TheSportsDB.\n" +
                               "• Al ingresar el resultado, el sistema calcula automáticamente quién acertó y asigna +${Constants.PUNTOS_POR_ACIERTO} pts por acierto.\n" +
                               "• La operación es atómica (batch) — si falla, no se aplican cambios parciales.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        modifier = modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryGreen,
            unfocusedBorderColor = Color(0xFF3A4A3A),
            focusedLabelColor = AccentYellow,
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = AccentYellow
        )
    )
}
