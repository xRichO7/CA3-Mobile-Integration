package com.example.marsphotos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.marsphotos.ui.navigation.NavDestination
import com.example.marsphotos.ui.navigation.bottomNavDestinations
import com.example.marsphotos.ui.screens.DashboardScreen
import com.example.marsphotos.ui.screens.FoodLogScreen
import com.example.marsphotos.ui.screens.PantryScreen
import com.example.marsphotos.ui.screens.ProfileScreen
import com.example.marsphotos.ui.theme.LightSageAccent
import com.example.marsphotos.ui.theme.MacroProteinTeal
import com.example.marsphotos.ui.theme.MarsPhotosTheme
import com.example.marsphotos.ui.theme.SageBackground
import com.example.marsphotos.ui.theme.TextPrimaryDark
import com.example.marsphotos.ui.theme.TextSecondaryGray
import com.example.marsphotos.ui.viewmodel.NutriPantryViewModel

@Composable
fun MarsPhotosApp() {
    MarsPhotosTheme {
        val navController = rememberNavController()
        val viewModel: NutriPantryViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsState()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: NavDestination.Dashboard.route

        Scaffold(
            containerColor = SageBackground,
            bottomBar = {
                NavigationBar(
                    containerColor = SageBackground
                ) {
                    bottomNavDestinations.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != destination.route) {
                                    navController.navigate(destination.route) {
                                        popUpTo(NavDestination.Dashboard.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.title) },
                            label = { Text(destination.title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MacroProteinTeal,
                                selectedTextColor = TextPrimaryDark,
                                indicatorColor = LightSageAccent,
                                unselectedIconColor = TextSecondaryGray,
                                unselectedTextColor = TextSecondaryGray
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavDestination.Dashboard.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(NavDestination.Dashboard.route) {
                    DashboardScreen(
                        uiState = uiState,
                        onNavigateToLog = { navController.navigate(NavDestination.FoodLog.route) }
                    )
                }
                composable(NavDestination.FoodLog.route) {
                    FoodLogScreen(
                        uiState = uiState,
                        onOpenAddMealDialog = { mealType -> viewModel.openAddMealDialog(mealType) },
                        onCloseAddMealDialog = { viewModel.closeAddMealDialog() },
                        onAddMeal = { food, qty -> viewModel.addMealEntry(food, qty) },
                        onDeleteMeal = { entryId -> viewModel.deleteMealEntry(entryId) }
                    )
                }
                composable(NavDestination.Pantry.route) {
                    PantryScreen(
                        uiState = uiState,
                        onToggleGrocery = { groceryId -> viewModel.toggleGroceryItem(groceryId) }
                    )
                }
                composable(NavDestination.Profile.route) {
                    ProfileScreen(uiState = uiState)
                }
            }
        }
    }
}