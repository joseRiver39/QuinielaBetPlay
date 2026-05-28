package com.quinielabetplay.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quinielabetplay.data.model.Grupo
import com.quinielabetplay.viewmodel.GruposViewModel

// Responsabilidad: Pantalla de grupos privados — crear, unirse, compartir y ver ranking.

private val GreenDark    = Color(0xFF1B5E20)
private val GreenMedium  = Color(0xFF2E7D32)
private val GreenLight   = Color(0xFF43A047)
private val GoldColor    = Color(0xFFFFD700)
private val SurfaceDark  = Color(0xFF1A1A2E)
private val CardBg       = Color(0xFF16213E)
private val TextGray     = Color(0xFFB0BEC5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GruposScreen(
    onVerRankingGrupo: (grupoId: String, nombreGrupo: String) -> Unit,
    gruposViewModel: GruposViewModel = viewModel()
) {
    val context = LocalContext.current
    val misGrupos by gruposViewModel.misGrupos.collectAsState()
    val isLoading by gruposViewModel.isLoading.collectAsState()
    val error by gruposViewModel.error.collectAsState()
    val mensajeExito by gruposViewModel.mensajeExito.collectAsState()
    val codigoCreado by gruposViewModel.codigoCreado.collectAsState()

    var mostrarDialogoCrear by remember { mutableStateOf(false) }
    var mostrarDialogoUnirse by remember { mutableStateOf(false) }
    var mostrarDialogoCodigo by remember { mutableStateOf(false) }

    // Mostrar error como Toast
    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            gruposViewModel.limpiarMensaje()
        }
    }

    // Mostrar código creado en diálogo especial
    LaunchedEffect(codigoCreado) {
        if (codigoCreado != null) mostrarDialogoCodigo = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(SurfaceDark, Color(0xFF0F3460)))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Header ──────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(GreenDark, GreenMedium))
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Text(
                        text = "👥 Mis Grupos",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Compite con amigos en tu quiniela privada",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            // ── Botones de acción ────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { mostrarDialogoCrear = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenMedium),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Crear grupo", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { mostrarDialogoUnirse = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Unirse", fontWeight = FontWeight.Bold)
                }
            }

            // ── Lista de grupos ──────────────────────────────────────
            if (isLoading && misGrupos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenLight)
                }
            } else if (misGrupos.isEmpty()) {
                EmptyGruposState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(misGrupos, key = { it.id }) { grupo ->
                        GrupoCard(
                            grupo = grupo,
                            context = context,
                            onVerRanking = { onVerRankingGrupo(grupo.id, grupo.nombre) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }

        // ── Diálogo Crear Grupo ──────────────────────────────────────
        if (mostrarDialogoCrear) {
            DialogoCrearGrupo(
                isLoading = isLoading,
                onCrear = { nombre ->
                    gruposViewModel.crearGrupo(nombre)
                    mostrarDialogoCrear = false
                },
                onDismiss = { mostrarDialogoCrear = false }
            )
        }

        // ── Diálogo Unirse con código ────────────────────────────────
        if (mostrarDialogoUnirse) {
            DialogoUnirseGrupo(
                isLoading = isLoading,
                onUnirse = { codigo ->
                    gruposViewModel.unirseAGrupo(codigo)
                    mostrarDialogoUnirse = false
                },
                onDismiss = { mostrarDialogoUnirse = false }
            )
        }

        // ── Diálogo: código del grupo recién creado ──────────────────
        if (mostrarDialogoCodigo && codigoCreado != null) {
            DialogoCodigoCreado(
                codigo = codigoCreado!!,
                context = context,
                onDismiss = {
                    mostrarDialogoCodigo = false
                    gruposViewModel.limpiarMensaje()
                }
            )
        }
    }
}

// ── GrupoCard ───────────────────────────────────────────────────────────────
@Composable
private fun GrupoCard(
    grupo: Grupo,
    context: Context,
    onVerRanking: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ícono
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(GreenMedium.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Group, contentDescription = null,
                        tint = GreenLight, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = grupo.nombre,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${grupo.totalMiembros} miembro${if (grupo.totalMiembros != 1) "s" else ""}",
                        fontSize = 13.sp,
                        color = TextGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(12.dp))

            // Código del grupo
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Código de invitación", fontSize = 11.sp, color = TextGray)
                    Text(
                        text = grupo.codigo,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldColor,
                        letterSpacing = 4.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Copiar código
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("codigo_grupo", grupo.codigo))
                            Toast.makeText(context, "¡Código copiado!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar",
                            tint = Color.White.copy(alpha = 0.7f))
                    }
                    // Compartir por WhatsApp
                    IconButton(
                        onClick = {
                            val mensaje = "¡Únete a mi quiniela '${grupo.nombre}'! " +
                                    "Usa el código *${grupo.codigo}* en QuinielaBetPlay 🏆⚽\n" +
                                    "Descárgala en: https://play.google.com/store/apps"
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://wa.me/?text=${Uri.encode(mensaje)}")
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir",
                            tint = Color(0xFF25D366))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón Ver ranking del grupo
            Button(
                onClick = onVerRanking,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GreenDark),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null,
                    modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ver ranking del grupo", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ── Estado vacío ─────────────────────────────────────────────────────────────
@Composable
private fun EmptyGruposState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text("👥", fontSize = 64.sp)
            Text(
                text = "¡Aún no tienes grupos!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Crea tu quiniela privada e invita a tus amigos con un código de 6 letras.",
                fontSize = 14.sp,
                color = TextGray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

// ── Diálogo: Crear grupo ─────────────────────────────────────────────────────
@Composable
private fun DialogoCrearGrupo(
    isLoading: Boolean,
    onCrear: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = {
            Text("Crear nuevo grupo", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("El nombre de tu quiniela privada:", color = TextGray, fontSize = 13.sp)
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { if (it.length <= 30) nombre = it },
                    placeholder = { Text("Ej: Los del trabajo 🏆") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenLight,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = GreenLight
                    ),
                    supportingText = { Text("${nombre.length}/30", color = TextGray, fontSize = 11.sp) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (nombre.isNotBlank()) onCrear(nombre) },
                enabled = nombre.isNotBlank() && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = GreenMedium)
            ) {
                if (isLoading) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Crear grupo", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextGray)
            }
        }
    )
}

// ── Diálogo: Unirse con código ───────────────────────────────────────────────
@Composable
private fun DialogoUnirseGrupo(
    isLoading: Boolean,
    onUnirse: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var codigo by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = {
            Text("Unirse con código", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ingresa el código de 6 caracteres:", color = TextGray, fontSize = 13.sp)
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { if (it.length <= 6) codigo = it.uppercase() },
                    placeholder = { Text("Ej: XK94BN", color = TextGray) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Ascii
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldColor,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedTextColor = GoldColor,
                        unfocusedTextColor = Color.White,
                        cursorColor = GoldColor
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (codigo.length == 6) onUnirse(codigo) },
                enabled = codigo.length == 6 && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = GoldColor)
            ) {
                if (isLoading) CircularProgressIndicator(Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                else Text("Unirme", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextGray) }
        }
    )
}

// ── Diálogo: código recién creado ───────────────────────────────────────────
@Composable
private fun DialogoCodigoCreado(
    codigo: String,
    context: Context,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = {
            Text("¡Grupo creado! 🎉", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Comparte este código con tus amigos:", color = TextGray, fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .background(GreenDark.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = codigo,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldColor,
                        letterSpacing = 6.sp
                    )
                }
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("codigo_grupo", codigo))
                        Toast.makeText(context, "¡Código copiado!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenMedium),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copiar código", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = GreenLight, fontWeight = FontWeight.Bold)
            }
        }
    )
}
