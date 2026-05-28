package com.quinielabetplay.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.ui.platform.LocalContext
import com.quinielabetplay.ui.screens.OnboardingScreen
import com.quinielabetplay.utils.PreferencesManager
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quinielabetplay.ui.screens.AdminScreen
import com.quinielabetplay.ui.screens.GruposScreen
import com.quinielabetplay.ui.screens.HomeScreen
import com.quinielabetplay.ui.screens.LoginScreen
import com.quinielabetplay.ui.screens.ProfileScreen
import com.quinielabetplay.ui.screens.RankingGrupoScreen
import com.quinielabetplay.ui.screens.RankingScreen
import com.quinielabetplay.ui.screens.SplashScreen
import com.quinielabetplay.viewmodel.AuthUiState
import com.quinielabetplay.viewmodel.AuthViewModel

// Responsabilidad: Orquestar el flujo de navegación principal — Fase 3 final.

@Composable
fun AppNavigation(
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    var startDestination by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(uiState) {
        if (startDestination == null) {
            when (uiState) {
                is AuthUiState.LoggedIn -> {
                    startDestination = if (PreferencesManager.isOnboardingComplete(context)) "home" else "onboarding"
                }
                is AuthUiState.LoggedOut -> startDestination = "login"
                is AuthUiState.Error     -> startDestination = "login"
                is AuthUiState.Loading   -> { }
            }
        }
    }

    // Mostrar splash mientras se determina el estado
    if (startDestination == null) {
        SplashScreen()
        return
    }

    val bottomNavRoutes = listOf("home", "ranking", "grupos", "profile")

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavRoutes) {
                Column {
                    NavigationBar(
                        containerColor = Color(0xFF1A1A2E),
                        contentColor = Color.White,
                        tonalElevation = 0.dp
                    ) {
                        // Home
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                            label = { Text("Inicio", fontSize = 11.sp) },
                            selected = currentRoute == "home",
                            onClick = {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF43A047),
                                selectedTextColor = Color(0xFF43A047),
                                unselectedIconColor = Color(0xFF78909C),
                                unselectedTextColor = Color(0xFF78909C),
                                indicatorColor = Color(0xFF1B5E20).copy(alpha = 0.4f)
                            )
                        )
                        // Ranking
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Ranking") },
                            label = { Text("Ranking", fontSize = 11.sp) },
                            selected = currentRoute == "ranking",
                            onClick = {
                                navController.navigate("ranking") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFFFFD700),
                                selectedTextColor = Color(0xFFFFD700),
                                unselectedIconColor = Color(0xFF78909C),
                                unselectedTextColor = Color(0xFF78909C),
                                indicatorColor = Color(0xFFFFD700).copy(alpha = 0.15f)
                            )
                        )
                        // Grupos
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Group, contentDescription = "Grupos") },
                            label = { Text("Grupos", fontSize = 11.sp) },
                            selected = currentRoute == "grupos",
                            onClick = {
                                navController.navigate("grupos") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF29B6F6),
                                selectedTextColor = Color(0xFF29B6F6),
                                unselectedIconColor = Color(0xFF78909C),
                                unselectedTextColor = Color(0xFF78909C),
                                indicatorColor = Color(0xFF29B6F6).copy(alpha = 0.15f)
                            )
                        )
                        // Perfil
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                            label = { Text("Perfil", fontSize = 11.sp) },
                            selected = currentRoute == "profile",
                            onClick = {
                                navController.navigate("profile") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFFEF5350),
                                selectedTextColor = Color(0xFFEF5350),
                                unselectedIconColor = Color(0xFF78909C),
                                unselectedTextColor = Color(0xFF78909C),
                                indicatorColor = Color(0xFFEF5350).copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        },
        containerColor = Color.Transparent,
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Onboarding (primera vez)
            composable("onboarding") {
                OnboardingScreen(
                    onComplete = {
                        PreferencesManager.setOnboardingComplete(context)
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                )
            }

            // Login
            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToHome = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            // Home
            composable("home") {
                HomeScreen()
            }

            // Ranking global
            composable("ranking") {
                RankingScreen()
            }

            // Grupos de amigos
            composable("grupos") {
                GruposScreen(
                    onVerRankingGrupo = { grupoId, nombreGrupo ->
                        navController.navigate(
                            "ranking_grupo/${grupoId}/${nombreGrupo.replace("/", "-")}"
                        )
                    }
                )
            }

            // Ranking interno de grupo
            composable(
                route = "ranking_grupo/{grupoId}/{nombreGrupo}",
                arguments = listOf(
                    navArgument("grupoId") { type = NavType.StringType },
                    navArgument("nombreGrupo") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val grupoId = backStackEntry.arguments?.getString("grupoId") ?: ""
                val nombreGrupo = backStackEntry.arguments?.getString("nombreGrupo") ?: ""
                RankingGrupoScreen(
                    grupoId = grupoId,
                    nombreGrupo = nombreGrupo,
                    onBack = { navController.popBackStack() }
                )
            }

            // Perfil
            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToHome = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToAdmin = { navController.navigate("admin") }
                )
            }

            // Panel Admin (solo para admins)
            composable("admin") {
                AdminScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
