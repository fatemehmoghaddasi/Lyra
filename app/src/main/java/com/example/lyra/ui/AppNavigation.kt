package com.example.lyra.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lyra.navigation.LyraNavHost
import com.example.lyra.navigation.PlayerRoute
import com.example.lyra.navigation.SplashRoute
import com.example.lyra.ui.components.BottomNavBar

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar =
        currentDestination != null &&
                !currentDestination.hasRoute<SplashRoute>() &&
                !currentDestination.hasRoute<PlayerRoute>()
    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController)
            }
        }
    ) { innerPadding ->
        LyraNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
