package com.example.lyra.navigation

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.lyra.ui.screens.AboutLyraScreen
import com.example.lyra.ui.screens.AccountScreen
import com.example.lyra.ui.screens.ArtistScreen
import com.example.lyra.ui.screens.FavoriteScreen
import com.example.lyra.ui.screens.ForgotPasswordScreen
import com.example.lyra.ui.screens.LoginScreen
import com.example.lyra.ui.screens.PlaylistDetailScreen
import com.example.lyra.ui.screens.ProfileScreen
import com.example.lyra.ui.screens.RecentlyPlayedScreen
import com.example.lyra.ui.screens.RegisterScreen
import com.example.lyra.ui.screens.SettingsScreen
import com.example.lyra.ui.screens.SplashScreen
import com.example.lyra.ui.screens.WelcomeScreen
import com.example.lyra.ui.screens.artist.ArtistDetailScreen
import com.example.lyra.ui.screens.auth.AuthChoiceScreen
import com.example.lyra.ui.screens.editprofile.EditProfileScreen
import com.example.lyra.ui.screens.home.HomeScreen
import com.example.lyra.ui.screens.library.LibraryScreen
import com.example.lyra.ui.screens.player.PlayerScreen
import com.example.lyra.ui.screens.player.PlayerViewModel
import com.example.lyra.ui.screens.playlist.PlaylistScreen
import com.example.lyra.ui.screens.search.SearchScreen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.Serializable

@Composable
fun LyraNavHost(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    modifier: Modifier = Modifier
) {
    val libraryListState = rememberLazyListState()

    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = modifier

    ) {
            /*  val permission = remember {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                      Manifest.permission.READ_MEDIA_AUDIO
                  } else {
                      Manifest.permission.READ_EXTERNAL_STORAGE
                  }
              }

              val permissionLauncher = rememberLauncherForActivityResult(
                  contract = ActivityResultContracts.RequestPermission()
              ) {
                  navController.navigate(HomeRoute) {
                      popUpTo<SplashRoute> {
                          inclusive = true
                      }
                  }
              }*/
        composable<SplashRoute> {
            SplashScreen(
                onSplashFinished = { isLoggedIn ->

                    if (isLoggedIn) {
                        navController.navigate(HomeRoute) {
                            popUpTo<SplashRoute> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(WelcomeRoute) {
                            popUpTo<SplashRoute> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable<WelcomeRoute> {

            WelcomeScreen(
                onGetStartedClick = {
                    navController.navigate(AuthChoiceRoute) {
                        popUpTo<WelcomeRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<AuthChoiceRoute> {
            AuthChoiceScreen(
                onSignInClick = {
                    navController.navigate(LoginRoute)
                },
                onSignUpClick = {
                    navController.navigate(RegisterRoute)
                },
                onGuestClick = {
                    navController.navigate(HomeRoute) {
                        popUpTo<AuthChoiceRoute> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<LoginRoute> {
            LoginScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                //   onSignInClick = { _, _ ->},
                // navController.navigate(LoginRoute)

                onForgotPasswordClick = {
                    navController.navigate(ForgotPasswordRoute)
                },
                onCreateAccountClick = {
                    navController.navigate(RegisterRoute)
                },
                onLoginSuccess = {
                    navController.navigate(HomeRoute) {
                        popUpTo<AuthChoiceRoute> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<RegisterRoute> {
            RegisterScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSignInClick = {
                    navController.navigate(LoginRoute) {
                        popUpTo<RegisterRoute> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegisterSuccess = {
                    navController.navigate(HomeRoute) {
                        popUpTo<AuthChoiceRoute> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<ForgotPasswordRoute> {
            ForgotPasswordScreen(
                onBackClick = {
                    navController.popBackStack()
                }

            )
        }

        composable<HomeRoute> {
            HomeScreen(
                onMusicClick = { musicId ->
                    navController.navigate(PlayerRoute(musicId = musicId))
                },
                onArtistClick = { artistId ->
                    navController.navigate(ArtistDetailRoute(artistId))
                },
                onSeeAllArtistsClick = {
                    navController.navigate(ArtistRoute)
                },
                onSeeAllRecentlyPlayedClick = {
                    navController.navigate(RecentlyPlayedRoute)
                },
                onPlaylistClick = { playlistId ->
                    navController.navigate(PlaylistDetailRoute(playlistId))
                },
                onProfileClick = {
                    navController.navigate(SettingsRoute)
                },
                onSearchClick = {
                    navController.navigate(SearchRoute)
                },
            )
        }
        composable<SearchRoute> {
            SearchScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onMusicClick = { musicId ->
                    navController.navigate(PlayerRoute(musicId = musicId))
                },
                onArtistClick = { artistId ->
                    navController.navigate(ArtistDetailRoute(artistId))
                }
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onProfileClick = {
                    navController.navigate(ProfileRoute)
                },
                onAccountClick = {
                    navController.navigate(AccountRoute)
                },
                onAboutLyraClick = {
                    navController.navigate(AboutLyraRoute)
                },
                onLogoutClick = {
                    FirebaseAuth.getInstance().signOut()

                    navController.navigate(WelcomeRoute) {
                        popUpTo<HomeRoute> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<AboutLyraRoute> {
            AboutLyraScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSettingsClick = {
                    navController.popBackStack()
                },
                onPlaylistClick = { playlistId ->
                    navController.navigate(
                        PlaylistDetailRoute(playlistId)
                    )
                }
            )
        }
        composable<AccountRoute> {
            AccountScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onEditProfileClick = {
                    navController.navigate(EditProfileRoute)
                },
                onAboutLyraClick = {},
                onLogoutClick = {}
            )
        }
        composable<EditProfileRoute> {
            EditProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveClick = {
                    navController.popBackStack()
                }
            )
        }
        composable<FavoritesRoute> {
            FavoriteScreen(
                onMusicClick = { music ->
                    navController.navigate(
                        (PlayerRoute(musicId = music.id))
                    )
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onViewArtist = { artistId ->
                    navController.navigate(ArtistDetailRoute(artistId))
                },
                onPlaylistClick = { playlistId ->
                    navController.navigate(
                        PlaylistDetailRoute(playlistId)
                    )
                }
            )
        }
        composable<PlayerRoute> { backStackEntry ->

            val route = backStackEntry.toRoute<PlayerRoute>()

            PlayerScreen(
                musicId = route.musicId,
                onBackClick = { navController.popBackStack() },
                viewModel = playerViewModel

            )
        }
        composable<ArtistDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ArtistDetailRoute>()
            ArtistDetailScreen(
                artistId = route.artistId,
                onMusicClick = { musicId ->
                    navController.navigate(PlayerRoute(musicId = musicId))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable<LibraryRoute> {
            LibraryScreen(
                onMusicClick = { musicId ->
                    navController.navigate(
                        PlayerRoute(musicId = musicId)
                    )
                },
                listState = libraryListState,

                onSearchClick = {
                    navController.navigate(SearchRoute)
                },
            )
        }
        composable<ArtistRoute> {
            ArtistScreen(
                onArtistClick = { artistId ->
                    navController.navigate(ArtistDetailRoute(artistId))
                },
                onBackClick = {
                    navController.navigate(HomeRoute) {
                        popUpTo<HomeRoute> {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<RecentlyPlayedRoute> {
            RecentlyPlayedScreen(
                onMusicClick = { musicId ->
                    navController.navigate(PlayerRoute(musicId))
                },
                onPlaylistClick = { playlistId ->
                    navController.navigate(
                        PlaylistDetailRoute(playlistId)
                    )
                },

                onBackClick = { navController.popBackStack() }
            )
        }
        composable<PlaylistRoute> {
            PlaylistScreen(
                onPlaylistClick = { playlistId ->
                    navController.navigate(
                        PlaylistDetailRoute(playlistId)
                    )
                }
            )
        }
        composable<PlaylistDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<PlaylistDetailRoute>()

            PlaylistDetailScreen(
                playlistId = route.playlistId,
                onBackClick = {
                    navController.popBackStack()
                },
                onViewArtist = { artistId ->
                    navController.navigate(ArtistDetailRoute(artistId))
                }
            )
        }
    }
}

@Serializable
data object SplashRoute

@Serializable
data object WelcomeRoute

@Serializable
data object AuthChoiceRoute

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object ForgotPasswordRoute

@Serializable
data object HomeRoute

@Serializable
data object SearchRoute

@Serializable
data object FavoritesRoute

@Serializable
data class PlayerRoute(val musicId: String)

@Serializable
data object LibraryRoute

@Serializable
data class ArtistDetailRoute(
    val artistId: String
)

@Serializable
data object ArtistRoute

@Serializable
data object RecentlyPlayedRoute

@Serializable
data object PlaylistRoute

@Serializable
data class PlaylistDetailRoute(
    val playlistId: Int
)

@Serializable
data object SettingsRoute

@Serializable
data object AccountRoute

@Serializable
data object ProfileRoute

@Serializable
data object EditProfileRoute

@Serializable
data object AboutLyraRoute

