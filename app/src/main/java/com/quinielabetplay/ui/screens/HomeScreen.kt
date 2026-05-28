package com.quinielabetplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quinielabetplay.ui.components.MatchCardSkeletonList
import com.quinielabetplay.ui.components.PartidoCard
import com.quinielabetplay.ui.components.ResultadoCard
import com.quinielabetplay.viewmodel.HomeViewModel
import android.app.Activity
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.quinielabetplay.ui.components.BannerAdView
import com.quinielabetplay.ui.components.RewardedAdManager
import com.quinielabetplay.ui.components.InterstitialAdManager

private val PrimaryGreen = Color(0xFF1B5E20)
private val DarkGreen = Color(0xFF0A1F0A)
private val AccentYellow = Color(0xFFFDD835)
private val SurfaceChip = Color(0xFF1E2A1E)
private val TextSecondary = Color(0xFF9AA3A8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val proximosPartidos by viewModel.proximosPartidos.collectAsState()
    val ultimosResultados by viewModel.ultimosResultados.collectAsState()
    val misVotos by viewModel.misVotos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val mostrarResultados by viewModel.mostrarResultados.collectAsState()

    val context = LocalContext.current
    val activity = remember(context) {
        var ctx = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is Activity) break
            ctx = ctx.baseContext
        }
        ctx as? Activity
    }

    val rewardedAdManager = remember { RewardedAdManager(context) }
    val interstitialAdManager = remember { InterstitialAdManager(context) }

    val pullRefreshState = rememberPullToRefreshState()
    if (pullRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.refresh()
            pullRefreshState.endRefresh()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Liga BetPlay 🇨🇴",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = AccentYellow
                        )
                    }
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
                .nestedScroll(pullRefreshState.nestedScrollConnection)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Toggle Próximos / Resultados
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ToggleChip(
                        label = "Próximos",
                        selected = !mostrarResultados,
                        onClick = {
                            if (mostrarResultados) {
                                viewModel.toggleVista()
                                activity?.let { interstitialAdManager.onCambioDeVista(it) }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ToggleChip(
                        label = "Resultados",
                        selected = mostrarResultados,
                        onClick = {
                            if (!mostrarResultados) {
                                viewModel.toggleVista()
                                activity?.let { interstitialAdManager.onCambioDeVista(it) }
                            }
                        }
                    )
                }

                when {
                    isLoading -> {
                        LazyColumn { item { MatchCardSkeletonList(5) } }
                    }

                    error != null && proximosPartidos.isEmpty() -> {
                        ErrorState(
                            mensaje = error ?: "Error desconocido",
                            onReintentar = { viewModel.refresh() }
                        )
                    }

                    !mostrarResultados -> {
                        if (proximosPartidos.isEmpty()) {
                            EmptyState("No hay partidos disponibles esta semana")
                        } else {
                            if (error != null) OfflineBanner()
                            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                                items(proximosPartidos, key = { it.idEvent }) { partido ->
                                    PartidoCard(
                                        partido = partido,
                                        prediccion = misVotos[partido.idEvent],
                                        onVotar = { prediccion ->
                                            viewModel.votar(
                                                idEvent = partido.idEvent,
                                                prediccion = prediccion,
                                                equipoLocal = partido.equipoLocal,
                                                equipoVisitante = partido.equipoVisitante
                                            )
                                        },
                                        onVerEstadisticas = { onReward ->
                                            activity?.let { act ->
                                                if (rewardedAdManager.isReady()) {
                                                    rewardedAdManager.showAd(
                                                        activity = act,
                                                        onReward = { onReward() },
                                                        onDismiss = {
                                                            Toast.makeText(context, "Anuncio cancelado sin recompensa", Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                } else {
                                                    Toast.makeText(context, "Cargando estadísticas...", Toast.LENGTH_SHORT).show()
                                                    rewardedAdManager.loadAd()
                                                    onReward() // Fallback
                                                }
                                            } ?: onReward()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        if (ultimosResultados.isEmpty()) {
                            EmptyState("No hay resultados recientes disponibles")
                        } else {
                            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                                items(ultimosResultados, key = { it.idEvent }) { partido ->
                                    ResultadoCard(
                                        partido = partido,
                                        prediccion = misVotos[partido.idEvent]
                                    )
                                }
                            }
                        }
                    }
                }
            }

            PullToRefreshContainer(
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = PrimaryGreen,
                contentColor = AccentYellow
            )

            BannerAdView(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun ToggleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) PrimaryGreen else SurfaceChip,
        modifier = Modifier.height(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = label,
                color = if (selected) Color.White else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun OfflineBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF37474F))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.SignalWifiOff,
            contentDescription = null,
            tint = AccentYellow,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Sin conexión — mostrando datos guardados",
            color = Color.White,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun EmptyState(mensaje: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.SportsScore,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = mensaje, color = TextSecondary, fontSize = 16.sp)
        }
    }
}

@Composable
private fun ErrorState(mensaje: String, onReintentar: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SignalWifiOff,
                contentDescription = null,
                tint = Color(0xFFEF5350),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = mensaje,
                color = TextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onReintentar,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(text = "Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
