package com.quinielabetplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.quinielabetplay.data.model.RankingItem
import com.quinielabetplay.data.repository.GruposRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Responsabilidad: Pantalla de ranking interno de un grupo privado específico.

private val GreenDark   = Color(0xFF1B5E20)
private val GreenMedium = Color(0xFF2E7D32)
private val SurfaceDark = Color(0xFF1A1A2E)
private val CardBg      = Color(0xFF16213E)
private val TextGray    = Color(0xFFB0BEC5)
private val GoldColor   = Color(0xFFFFD700)
private val SilverColor = Color(0xFFC0C0C0)
private val BronzeColor = Color(0xFFCD7F32)

// ── ViewModel específico para ranking de grupo ───────────────────────────────
class RankingGrupoViewModel(private val grupoId: String) : ViewModel() {

    private val repo = GruposRepository()

    private val _ranking = MutableStateFlow<List<RankingItem>>(emptyList())
    val ranking: StateFlow<List<RankingItem>> = _ranking.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        cargarRanking()
    }

    private fun cargarRanking() {
        viewModelScope.launch {
            repo.getRankingGrupo(grupoId).collect { lista ->
                _ranking.value = lista
                _isLoading.value = false
            }
        }
    }

    class Factory(private val grupoId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            RankingGrupoViewModel(grupoId) as T
    }
}

// ── Pantalla principal ────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingGrupoScreen(
    grupoId: String,
    nombreGrupo: String,
    onBack: () -> Unit
) {
    val viewModel: RankingGrupoViewModel = viewModel(
        factory = RankingGrupoViewModel.Factory(grupoId)
    )
    val ranking by viewModel.ranking.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurfaceDark, Color(0xFF0F3460))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── TopBar ─────────────────────────────────────────────
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "🏆 $nombreGrupo",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Ranking interno del grupo",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenDark
                )
            )

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GoldColor)
                }
            } else if (ranking.isEmpty()) {
                // Estado vacío
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text("🏅", fontSize = 56.sp)
                        Text(
                            text = "El ranking del grupo está vacío",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Los miembros del grupo aparecerán aquí cuando voten en la quiniela.",
                            fontSize = 13.sp,
                            color = TextGray,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Podio top 3
                    if (ranking.size >= 3) {
                        item {
                            PodioGrupo(
                                primero = ranking[0],
                                segundo = ranking[1],
                                tercero = ranking[2]
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // Resto del ranking (desde posición 4)
                    val resto = if (ranking.size > 3) ranking.drop(3) else emptyList()
                    itemsIndexed(resto) { index, item ->
                        RankingGrupoRow(
                            position = index + 4,
                            item = item
                        )
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// ── Podio visual ─────────────────────────────────────────────────────────────
@Composable
private fun PodioGrupo(
    primero: RankingItem,
    segundo: RankingItem,
    tercero: RankingItem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🏆 Podio del Grupo", fontSize = 16.sp,
                fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // 2° lugar
                PodioEntry(segundo, 2, SilverColor, 80.dp)
                // 1° lugar (más alto)
                PodioEntry(primero, 1, GoldColor, 110.dp)
                // 3° lugar
                PodioEntry(tercero, 3, BronzeColor, 60.dp)
            }
        }
    }
}

@Composable
private fun PodioEntry(
    item: RankingItem,
    position: Int,
    color: Color,
    height: androidx.compose.ui.unit.Dp
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.width(90.dp)
    ) {
        if (item.fotoUrl.isNotEmpty()) {
            AsyncImage(
                model = item.fotoUrl,
                contentDescription = item.nombre,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.nombre.take(1).uppercase(),
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.nombre.split(" ").first(),
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${item.puntosTotal} pts",
            fontSize = 12.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(color.copy(alpha = 0.25f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$position",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}

// ── Fila de ranking (posición 4 en adelante) ─────────────────────────────────
@Composable
private fun RankingGrupoRow(position: Int, item: RankingItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$position",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextGray,
                modifier = Modifier.width(28.dp)
            )
            if (item.fotoUrl.isNotEmpty()) {
                AsyncImage(
                    model = item.fotoUrl,
                    contentDescription = item.nombre,
                    modifier = Modifier.size(36.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GreenMedium.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.nombre.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.nombre, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Medium)
                Text("${item.aciertosTotal} aciertos", fontSize = 11.sp, color = TextGray)
            }
            Text(
                text = "${item.puntosTotal} pts",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = GreenLight
            )
        }
    }
}

private val GreenLight = Color(0xFF43A047)
