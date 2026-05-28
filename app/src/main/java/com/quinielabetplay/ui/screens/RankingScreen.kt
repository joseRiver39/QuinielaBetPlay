package com.quinielabetplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.quinielabetplay.data.model.RankingItem
import com.quinielabetplay.viewmodel.RankingViewModel

private val DarkGreen = Color(0xFF0A1F0A)
private val PrimaryGreen = Color(0xFF1B5E20)
private val AccentYellow = Color(0xFFFDD835)
private val TextSecondary = Color(0xFF9AA3A8)

private val GoldColor = Color(0xFFFFD700)
private val SilverColor = Color(0xFFC0C0C0)
private val BronzeColor = Color(0xFFCD7F32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(rankingViewModel: RankingViewModel = viewModel()) {
    val ranking by rankingViewModel.ranking.collectAsState()
    val isLoading by rankingViewModel.isLoading.collectAsState()
    val currentUserId = rankingViewModel.userId

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ranking Global 🏆",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkGreen)
            )
        },
        containerColor = DarkGreen
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AccentYellow)
                    }
                }

                ranking.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Aún no hay jugadores en el ranking",
                                color = TextSecondary,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
                    ) {
                        itemsIndexed(ranking) { index, item ->
                            RankingRow(
                                position = index + 1,
                                item = item,
                                isCurrentUser = item.userId == currentUserId
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RankingRow(position: Int, item: RankingItem, isCurrentUser: Boolean) {
    val medalEmoji = when (position) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> null
    }

    val bgGradient = when (position) {
        1 -> Brush.horizontalGradient(listOf(Color(0xFF3D2B00), Color(0xFF1E2A1E)))
        2 -> Brush.horizontalGradient(listOf(Color(0xFF1C2424), Color(0xFF1E2A1E)))
        3 -> Brush.horizontalGradient(listOf(Color(0xFF2A1C0A), Color(0xFF1E2A1E)))
        else -> Brush.horizontalGradient(
            listOf(
                if (isCurrentUser) Color(0xFF1B3020) else Color(0xFF141E14),
                if (isCurrentUser) Color(0xFF1B3020) else Color(0xFF141E14)
            )
        )
    }

    val positionColor = when (position) {
        1 -> GoldColor
        2 -> SilverColor
        3 -> BronzeColor
        else -> TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgGradient)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Posición / Medalla
        Box(
            modifier = Modifier.width(36.dp),
            contentAlignment = Alignment.Center
        ) {
            if (medalEmoji != null) {
                Text(text = medalEmoji, fontSize = 22.sp)
            } else {
                Text(
                    text = "#$position",
                    color = positionColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Foto de perfil circular
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color(0xFF2D3B2D)),
            contentAlignment = Alignment.Center
        ) {
            if (item.fotoUrl.isNotEmpty()) {
                AsyncImage(
                    model = item.fotoUrl,
                    contentDescription = "Foto de ${item.nombre}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = item.nombre.take(1).uppercase(),
                    color = AccentYellow,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Nombre y aciertos
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.nombre,
                color = if (isCurrentUser) AccentYellow else Color.White,
                fontSize = 15.sp,
                fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Medium
            )
            Text(
                text = "${item.aciertosTotal} aciertos",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        // Puntos
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${item.puntosTotal}",
                color = if (position <= 3) positionColor else AccentYellow,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(text = "pts", color = TextSecondary, fontSize = 11.sp)
        }
    }
}
