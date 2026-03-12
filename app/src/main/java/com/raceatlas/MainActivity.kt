package com.raceatlas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.raceatlas.ui.screens.*
import com.raceatlas.ui.theme.RaceAtlasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RaceAtlasTheme {
                val navController = rememberNavController()
                
                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xFF000000),
                            tonalElevation = 0.dp
                        ) {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentRoute = navBackStackEntry?.destination?.route
                            
                            val items = listOf(
                                Triple("home", Icons.Default.Home, "Home"),
                                Triple("explore", Icons.Default.Explore, "Explore"),
                                Triple("standings", Icons.Default.EmojiEvents, "Standings"),
                                Triple("calendar", Icons.Default.CalendarMonth, "Calendar")
                            )

                            items.forEach { (route, icon, label) ->
                                val selected = currentRoute?.startsWith("standings") == true && route == "standings" || currentRoute == route

                                NavigationBarItem(
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    selected = selected,
                                    alwaysShowLabel = false,
                                    onClick = {
                                        navController.navigate(route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = false
                                            }
                                            launchSingleTop = true
                                            restoreState = false
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = Color(0xFF1A1A1A),
                                        selectedIconColor = Color.White,
                                        selectedTextColor = Color.White,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") { 
                            DashboardScreen(onNavigate = { route -> navController.navigate(route) }) 
                        }
                        composable("explore") { 
                            ExploreScreen(onNavigate = { route -> navController.navigate(route) }) 
                        }
                        composable("standings") { 
                            StandingsScreen(
                                onNavigate = { route -> navController.navigate(route) },
                                initialSeriesId = null
                            )
                        }
                        composable(
                            "standings/{seriesId}",
                            arguments = listOf(navArgument("seriesId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            StandingsScreen(
                                onNavigate = { route -> navController.navigate(route) },
                                initialSeriesId = backStackEntry.arguments?.getString("seriesId")
                            )
                        }
                        composable("calendar") { 
                            CalendarScreen() 
                        }
                        composable(
                            "profile/{driverId}",
                            arguments = listOf(navArgument("driverId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            ProfileScreen(backStackEntry.arguments?.getString("driverId"), onNavigate = { route -> navController.navigate(route) })
                        }
                        composable(
                            "team/{teamName}",
                            arguments = listOf(navArgument("teamName") { type = NavType.StringType })
                        ) { backStackEntry ->
                            TeamProfileScreen(
                                teamName = backStackEntry.arguments?.getString("teamName") ?: "",
                                onNavigate = { route -> navController.navigate(route) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
