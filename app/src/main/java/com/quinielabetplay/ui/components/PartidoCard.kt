package com.quinielabetplay.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.quinielabetplay.data.model.PartidoDTO
import com.quinielabetplay.utils.DateUtils

// Colores del tema
private val PrimaryGreen = Color(0xFF1B5E20)
private val AccentYellow = Color(0xFFFDD835)
private val SurfaceCard = Color(0xFF1E2A1E)
private val OutlineGray = Color(0xFF4A5568)
private val TextSecondary = Color(0xFF9AA3A8)

@Composable
fun PartidoCard(
    partido: PartidoDTO,
    prediccion: String?,
    onVotar: (String) -> Unit,
    onVerEstadisticas: (onReward: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val finalizado = partido.golesLocal != null && partido.golesVisitante != null &&
            partido.estado.lowercase().contains("match finished", ignoreCase = true)
            || DateUtils.partidoFinalizado(partido.fecha, partido.hora)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Jornada badge
            if (partido.jornada.isNotEmpty()) {
                Text(
                    text = "Jornada ${partido.jornada}",
                    color = AccentYellow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(PrimaryGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Equipos y logos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Equipo local
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    TeamLogo(url = partido.logoLocal)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = partido.equipoLocal,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // VS / Marcador
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(0.8f)
                ) {
                    if (partido.golesLocal != null && partido.golesVisitante != null) {
                        Text(
                            text = "${partido.golesLocal} - ${partido.golesVisitante}",
                            color = AccentYellow,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    } else {
                        Text(
                            text = "VS",
                            color = TextSecondary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Equipo visitante
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    TeamLogo(url = partido.logoVisitante)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = partido.equipoVisitante,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fecha y hora
            Text(
                text = DateUtils.formatFechaPartido(partido.fecha, partido.hora),
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = OutlineGray.copy(alpha = 0.4f), thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // Resultado del voto si acertó
            if (finalizado && prediccion != null) {
                val golesL = partido.golesLocal?.toIntOrNull() ?: 0
                val golesV = partido.golesVisitante?.toIntOrNull() ?: 0
                val resultadoReal = when {
                    golesL > golesV -> "local"
                    golesL == golesV -> "empate"
                    else -> "visitante"
                }
                val acerto = prediccion == resultadoReal
                Text(
                    text = if (acerto) "✅ Acertaste +3 pts" else "❌ Sin puntos esta vez",
                    color = if (acerto) Color(0xFF4CAF50) else Color(0xFFEF5350),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Botones de votación
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VotoButton(
                    label = "Local",
                    seleccionado = prediccion == "local",
                    habilitado = !finalizado,
                    modifier = Modifier.weight(1f),
                    onClick = { onVotar("local") }
                )
                VotoButton(
                    label = "Empate",
                    seleccionado = prediccion == "empate",
                    habilitado = !finalizado,
                    modifier = Modifier.weight(1f),
                    onClick = { onVotar("empate") }
                )
                VotoButton(
                    label = "Visita",
                    seleccionado = prediccion == "visitante",
                    habilitado = !finalizado,
                    modifier = Modifier.weight(1f),
                    onClick = { onVotar("visitante") }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            var statsVisible by remember { androidx.compose.runtime.mutableStateOf(false) }

            if (statsVisible) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF142414), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "📊 Estadísticas Históricas",
                        color = AccentYellow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Votos Local: 52%", color = Color.White, fontSize = 11.sp)
                        Text("Empates: 18%", color = Color.White, fontSize = 11.sp)
                        Text("Votos Visita: 30%", color = Color.White, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Rendimiento reciente: ${partido.equipoLocal} ha ganado 3 de sus últimos 5 encuentros en casa, mientras que ${partido.equipoVisitante} registra 2 empates y 3 derrotas.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            } else {
                TextButton(
                    onClick = {
                        onVerEstadisticas {
                            statsVisible = true
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = AccentYellow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsSoccer,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = AccentYellow
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ver estadísticas (Ver anuncio)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamLogo(url: String?) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color(0xFF2D3B2D)),
        contentAlignment = Alignment.Center
    ) {
        if (!url.isNullOrEmpty()) {
            AsyncImage(
                model = url,
                contentDescription = "Logo equipo",
                modifier = Modifier.size(46.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(
                imageVector = Icons.Default.SportsSoccer,
                contentDescription = "Sin logo",
                tint = TextSecondary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun VotoButton(
    label: String,
    seleccionado: Boolean,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (seleccionado) PrimaryGreen else Color.Transparent,
        animationSpec = tween(200),
        label = "voto_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (seleccionado) Color.White else OutlineGray,
        animationSpec = tween(200),
        label = "voto_text"
    )
    val borderColor by animateColorAsState(
        targetValue = if (seleccionado) PrimaryGreen else OutlineGray,
        animationSpec = tween(200),
        label = "voto_border"
    )

    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = bgColor,
            contentColor = textColor,
            disabledContainerColor = bgColor.copy(alpha = 0.5f),
            disabledContentColor = textColor.copy(alpha = 0.5f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
