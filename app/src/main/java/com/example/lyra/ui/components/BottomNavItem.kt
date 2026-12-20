package com.example.lyra.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.lyra.navigation.FavoritesRoute
import com.example.lyra.navigation.HomeRoute
import com.example.lyra.navigation.LibraryRoute
import com.example.lyra.navigation.PlaylistRoute

data class BottomNavItem(
    val title: String,
    val route: Any,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        title = "Home",
        route = HomeRoute,
        icon = Icons.Default.Home
    ),
    BottomNavItem(
        title = "Library",
        route = LibraryRoute,
        icon = Icons.Default.LibraryMusic
    ),
    BottomNavItem(
        title = "Favorite",
        route = FavoritesRoute,
        icon = Icons.Default.Favorite
    ),
    BottomNavItem(
        title = "Playlist",
        route = PlaylistRoute,
        icon = Icons.Default.QueueMusic
    )
)
