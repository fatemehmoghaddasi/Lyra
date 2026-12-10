package com.example.lyra.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.lyra.ui.screens.SplashScreen
import com.example.lyra.ui.screens.artist.ArtistDetailScreen
import com.example.lyra.ui.screens.home.HomeScreen
import com.example.lyra.ui.screens.player.PlayerScreen
import kotlinx.serialization.Serializable

@Composable
fun LyraNavHost(
    navController : NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute
    ) {
        composable<SplashRoute> {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(HomeRoute) {
                        popUpTo<SplashRoute> {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable<HomeRoute> {
             HomeScreen(
                 onMusicClick = {navController.navigate(PlayerRoute)},
                 onArtistClick = { artistId ->
                     navController.navigate(ArtistDetailRoute(artistId))
                 }
             )
        }
        composable<FavoritesRoute> {
            // FavoritesScreen()
        }
        composable<PlayerRoute> {
            PlayerScreen()
        }
        composable<ArtistDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ArtistDetailRoute>()
            ArtistDetailScreen(
                artistId = route.artistId,
                onMusicClick = {}
            )
        }
        composable<LibraryRoute>{
            //LibraryScreen()
        }

    }
}

@Serializable
data object SplashRoute

@Serializable
data object HomeRoute

@Serializable
data object FavoritesRoute

@Serializable
data object PlayerRoute

@Serializable
data object LibraryRoute

@Serializable
data class ArtistDetailRoute(
    val artistId: String
)

