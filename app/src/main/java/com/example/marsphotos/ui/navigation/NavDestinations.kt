package com.example.marsphotos.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavDestination(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : NavDestination("dashboard", "Home", Icons.Default.Home)
    object FoodLog : NavDestination("food_log", "Daily Log", Icons.Default.DateRange)
    object Pantry : NavDestination("pantry", "Pantry", Icons.Default.List)
    object Profile : NavDestination("profile", "Profile", Icons.Default.Person)
}

val bottomNavDestinations = listOf(
    NavDestination.Dashboard,
    NavDestination.FoodLog,
    NavDestination.Pantry,
    NavDestination.Profile
)