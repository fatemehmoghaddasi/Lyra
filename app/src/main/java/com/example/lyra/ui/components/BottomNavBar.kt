package com.example.lyra.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.lyra.navigation.ArtistDetailRoute
import com.example.lyra.navigation.FavoritesRoute
import com.example.lyra.navigation.HomeRoute
import com.example.lyra.navigation.LibraryRoute
import com.example.lyra.navigation.PlaylistRoute

@Composable
fun BottomNavBar(
    navController: NavController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = Color.Black,
        contentColor = Color.White
    ) {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected = when (item.route) {
                    HomeRoute ->
                        currentDestination?.hasRoute<HomeRoute>() == true

                    ArtistDetailRoute ->
                        currentDestination?.hasRoute<ArtistDetailRoute>() == true

                    FavoritesRoute ->
                        currentDestination?.hasRoute<FavoritesRoute>() == true

                    LibraryRoute ->
                        currentDestination?.hasRoute<LibraryRoute>() == true

                    PlaylistRoute ->
                        currentDestination?.hasRoute<PlaylistRoute>() == true

                    else -> false
                },
                onClick = {
                    navController.navigate(item.route) {
                        launchSingleTop = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
