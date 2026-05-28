package com.quinielabetplay.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

private val PrimaryGreen = Color(0xFF1B5E20)
private val AccentYellow = Color(0xFFFDD835)
private val SurfaceResult = Color(0xFF162516)
private val TextSecondary = Color(0xFF9AA3A8)
private val OutlineGray = Color(0xFF4A5568)

@Composable
fun ResultadoCard(
    partido: PartidoDTO,
    prediccion: String?,
    modifier: Modifier = Modifier
) {
    val golesL = partido.golesLocal?.toIntOrNull() ?: 0
    val golesV = partido.golesVisitante?.toIntOrNull() ?: 0
    val resultadoReal = when {
        golesL > golesV -> "local"
        golesL == golesV -> "empate"
        else -> "visitante"
    }
    val acerto = prediccion != null && prediccion == resultadoReal

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceResult),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Badge "Finalizado"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (partido.jornada.isNotEmpty()) {
                    Text(
                        text = "Jornada ${partido.jornada}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "FIN",
                    color = Color(0xFFEF5350),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color(0xFFEF5350).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Equipos y marcador final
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
                    ResultTeamLogo(url = partido.logoLocal)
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

                // Marcador grande
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(0.9f)
                ) {
                    Text(
                        text = "${partido.golesLocal ?: "-"} - ${partido.golesVisitante ?: "-"}",
                        color = AccentYellow,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = DateUtils.formatFechaPartido(partido.fecha, partido.hora),
                        color = TextSecondary,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Equipo visitante
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    ResultTeamLogo(url = partido.logoVisitante)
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

            // Badge de resultado del usuario
            if (prediccion != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = OutlineGray.copy(alpha = 0.3f), thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .background(
                            if (acerto) Color(0xFF1B5E20).copy(alpha = 0.3f)
                            else Color(0xFFB71C1C).copy(alpha = 0.2f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (acerto) "✅  ¡Acertaste! +3 pts" else "❌  Sin puntos esta vez",
                        color = if (acerto) Color(0xFF66BB6A) else Color(0xFFEF5350),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No participaste en este partido",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun ResultTeamLogo(url: String?) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFF243224)),
        contentAlignment = Alignment.Center
    ) {
        if (!url.isNullOrEmpty()) {
            AsyncImage(
                model = url,
                contentDescription = "Logo equipo",
                modifier = Modifier.size(42.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Icon(
                imageVector = Icons.Default.SportsSoccer,
                contentDescription = "Sin logo",
                tint = TextSecondary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
