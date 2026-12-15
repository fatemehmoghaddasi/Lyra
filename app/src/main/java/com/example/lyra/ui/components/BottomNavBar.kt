package com.example.lyra.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.lyra.navigation.ArtistDetailRoute
import com.example.lyra.navigation.FavoritesRoute
import com.example.lyra.navigation.HomeRoute
import com.example.lyra.navigation.LibraryRoute

@Composable
fun BottomNavBar(
    navController: NavController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar (
        containerColor = Color.Black,
        contentColor = Color.White
    ){
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected = when (item.route) {
                    HomeRoute ->
                        currentDestination?.hasRoute<HomeRoute>() == true

                    ArtistDetailRoute ->
                        currentDestination?.hasRoute<ArtistDetailRoute>() == true

                   // PlayerRoute ->
                     //   currentDestination?.hasRoute<PlayerRoute>() == true

                    FavoritesRoute ->
                        currentDestination?.hasRoute<FavoritesRoute>() == true

                    LibraryRoute ->
                        currentDestination?.hasRoute<LibraryRoute>() == true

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
                    Text(item.title, fontSize = 16.sp)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFF5E2B75)
                )
            )
        }
    }
}
