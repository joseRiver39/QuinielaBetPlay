package com.quinielabetplay.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val DarkGreen = Color(0xFF0A1F0A)
private val PrimaryGreen = Color(0xFF1B5E20)
private val AccentYellow = Color(0xFFFDD835)

private data class OnboardingPage(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val description: String
)

private val pages = listOf(
    OnboardingPage(
        emoji = "\u26BD",
        title = "QuinielaBetPlay",
        subtitle = "Pronostic\u00e1 los partidos de la Liga BetPlay",
        description = "Cada acierto vale 3 puntos. Compet\u00ed contra todos los usuarios y contra tus amigos en grupos privados."
    ),
    OnboardingPage(
        emoji = "\uD83E\uDD14",
        title = "\u00bfC\u00f3mo jugar?",
        subtitle = "Eleg\u00ed tu predicci\u00f3n antes de cada partido",
        description = "\u26AA Local \u2192 si cre\u00e9s que gana el equipo de casa\n\u26AA Empate \u2192 si cre\u00e9s que empatan\n\u26AA Visitante \u2192 si cre\u00e9s que gana el visitante"
    ),
    OnboardingPage(
        emoji = "\uD83D\uDC65",
        title = "Grupos privados",
        subtitle = "Compet\u00ed con tus amigos",
        description = "Cre\u00e1 un grupo o unite con un c\u00f3digo. Cada grupo tiene su propio ranking. Invit\u00e1 a tus amigos compartiendo el c\u00f3digo."
    ),
    OnboardingPage(
        emoji = "\uD83C\uDFC6",
        title = "Ranking y puntos",
        subtitle = "Gan\u00e1 3 puntos por cada acierto",
        description = "El ranking global muestra a los mejores pronosticadores. Tambi\u00e9n pod\u00e9s ver el ranking interno de cada grupo para saber qui\u00e9n es el que m\u00e1s sabe."
    )
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLastPage by remember { derivedStateOf { pagerState.currentPage == pages.size - 1 } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkGreen, PrimaryGreen, DarkGreen)
                )
            )
    ) {
        // Skip button (hidden on last page)
        if (!isLastPage) {
            TextButton(
                onClick = onComplete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 16.dp)
            ) {
                Text("Omitir", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            }
        }

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Emoji icon
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = page.emoji, fontSize = 64.sp)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = page.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = page.subtitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = AccentYellow,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = page.description,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Bottom section: dots + button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Page indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val color by animateColorAsState(
                        targetValue = if (isSelected) AccentYellow else Color.White.copy(alpha = 0.3f),
                        animationSpec = tween(300),
                        label = "dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (isLastPage) {
                        onComplete()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentYellow,
                    contentColor = DarkGreen
                )
            ) {
                Text(
                    text = if (isLastPage) "Empezar" else "Siguiente",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
