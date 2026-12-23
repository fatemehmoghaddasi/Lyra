package com.example.lyra.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lyra.navigation.AuthChoiceRoute
import com.example.lyra.navigation.LoginRoute
import com.example.lyra.navigation.LyraNavHost
import com.example.lyra.navigation.PlayerRoute
import com.example.lyra.navigation.SplashRoute
import com.example.lyra.navigation.WelcomeRoute
import com.example.lyra.ui.components.BottomNavBar
import com.example.lyra.ui.screens.MiniPlayer
import com.example.lyra.ui.screens.player.PlayerViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val playerViewModel: PlayerViewModel = hiltViewModel()
    val playerUiState by playerViewModel.uiState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar =
        currentDestination != null &&
                !currentDestination.hasRoute<SplashRoute>() &&
                !currentDestination.hasRoute<WelcomeRoute>() &&
                !currentDestination.hasRoute<LoginRoute>() &&
                !currentDestination.hasRoute<AuthChoiceRoute>() &&
                !currentDestination.hasRoute<PlayerRoute>()
    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            Column {
                if (showBottomBar && playerUiState.playbackState.currentMusic != null) {
                    MiniPlayer(
                        playbackState = playerUiState.playbackState,
                        onPlayPauseClick = {
                            playerViewModel.onPlayPauseClick()
                        },
                        onClick = {
                            playerUiState.playbackState.currentMusic?.let { music ->
                                navController.navigate(PlayerRoute(music.id))
                            }
                        }
                    )
                }

                if (showBottomBar) {
                    BottomNavBar(navController)
                }
            }
        }
    ) { innerPadding ->
        LyraNavHost(
            navController = navController,
            playerViewModel = playerViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}