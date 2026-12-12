package com.app.scamsenseai.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.scamsenseai.ScamShieldDashboardScreen
import com.app.scamsenseai.feature.ai_health.AIHealthDashboardScreen
import com.app.scamsenseai.feature.history.HistoryScreen
import com.app.scamsenseai.feature.jobscam.JobScamScreen
import com.app.scamsenseai.feature.message.MessageInputScreen
import com.app.scamsenseai.feature.riskreport.RiskIntelligenceScreen
import com.app.scamsenseai.feature.settings.SettingsScreen
import com.app.scamsenseai.feature.trending.TrendingScreen
import com.app.scamsenseai.feature.urlscanner.UrlScannerScreen

object ScamSenseRoutes {
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val TRENDING = "trending"
    const val SETTINGS = "settings"
    const val MESSAGE_DETECTOR = "message_detector"
    const val URL_SCANNER = "url_scanner"
    const val JOB_DETECTOR = "job_detector"
    const val RISK_INTELLIGENCE = "risk_intelligence"

    const val AI_HEALTH = "ai_health"
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun ScamSenseNavigation(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
        BottomNavItem("Home", ScamSenseRoutes.DASHBOARD, Icons.Filled.Home),
        BottomNavItem("History", ScamSenseRoutes.HISTORY, Icons.Filled.List),
        BottomNavItem("Trending", ScamSenseRoutes.TRENDING, Icons.Filled.Star),
        BottomNavItem("Settings", ScamSenseRoutes.SETTINGS, Icons.Filled.Settings)
    )

    val showBottomBar = currentRoute in items.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    items.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF14213D),
                                selectedTextColor = Color(0xFF14213D),
                                unselectedIconColor = Color(0xFF94A3B8),
                                unselectedTextColor = Color(0xFF94A3B8),
                                indicatorColor = Color(0xFFE0EAFE)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ScamSenseRoutes.DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Dashboard
            composable(ScamSenseRoutes.DASHBOARD) {
                ScamShieldDashboardScreen(
                    onHistoryClick = {
                        navController.navigate(ScamSenseRoutes.HISTORY)
                    },
                    onMessageDetectorClick = {
                        navController.navigate(ScamSenseRoutes.MESSAGE_DETECTOR)
                    },
                    onUrlScannerClick = {
                        navController.navigate(ScamSenseRoutes.URL_SCANNER)
                    },
                    onJobDetectorClick = {
                        navController.navigate(ScamSenseRoutes.JOB_DETECTOR)
                    },
                    onRiskIntelligenceClick = {
                        navController.navigate(ScamSenseRoutes.RISK_INTELLIGENCE)
                    },
                    onAIHealthClick = {
                        navController.navigate(ScamSenseRoutes.AI_HEALTH)
                    }
                )
            }

            // Scan History
            composable(ScamSenseRoutes.HISTORY) {
                HistoryScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            // Trending
            composable(ScamSenseRoutes.TRENDING) {
                TrendingScreen(
                    onOpenMessageScanner = {
                        navController.navigate(ScamSenseRoutes.MESSAGE_DETECTOR)
                    },
                    onOpenUrlScanner = {
                        navController.navigate(ScamSenseRoutes.URL_SCANNER)
                    },
                    onOpenJobDetector = {
                        navController.navigate(ScamSenseRoutes.JOB_DETECTOR)
                    }
                )
            }

            // Settings
            composable(ScamSenseRoutes.SETTINGS) {
                SettingsScreen(
                    onOpenAiHealth = {
                        navController.navigate(ScamSenseRoutes.AI_HEALTH)
                    }
                )
            }

            composable(ScamSenseRoutes.MESSAGE_DETECTOR) {
                MessageInputScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ScamSenseRoutes.URL_SCANNER) {
                UrlScannerScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ScamSenseRoutes.JOB_DETECTOR) {
                JobScamScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ScamSenseRoutes.RISK_INTELLIGENCE) {
                RiskIntelligenceScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ScamSenseRoutes.AI_HEALTH) {
                AIHealthDashboardScreen()
            }
        }
    }
}
