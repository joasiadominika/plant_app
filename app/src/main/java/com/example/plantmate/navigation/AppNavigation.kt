package com.example.plantmate.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.plantmate.screens.HomeScreen
import com.example.plantmate.screens.PlantInfoScreen
import com.example.plantmate.viewmodel.PlantViewModel
import com.example.plantmate.screens.AddPlantScreen
import com.example.plantmate.screens.StoreAssistantScreen
import com.example.plantmate.screens.SettingsScreen
import com.example.plantmate.screens.SearchScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.plantmate.screens.HealthAssistantScreen

@Composable
fun AppNavigation(plantViewModel: PlantViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(navController, plantViewModel)
        }

        composable("settings") {
            SettingsScreen(navController, plantViewModel)
        }

        composable("plant/{plantId}/{tab}") { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId")?.toIntOrNull() ?: 0
            val tab = backStackEntry.arguments?.getString("tab") ?: "care"

            PlantInfoScreen(
                navController = navController,
                plantViewModel = plantViewModel,
                plantId = plantId,
                selectedTab = tab
            )
        }

        composable("add_plant") {
            AddPlantScreen(navController, plantViewModel)
        }

        composable(
            route = "store_assistant?returnPlantId={returnPlantId}",
            arguments = listOf(
                navArgument("returnPlantId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val returnPlantId = backStackEntry.arguments?.getInt("returnPlantId")

            StoreAssistantScreen(
                navController = navController,
                plantViewModel = plantViewModel,
                returnPlantId = returnPlantId?.takeIf { it != -1 }
            )
        }

        composable(
            route = "health_assistant?returnPlantId={returnPlantId}",
            arguments = listOf(
                navArgument("returnPlantId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val returnPlantId = backStackEntry.arguments
                ?.getInt("returnPlantId")
                ?.takeIf { it != -1 }

            HealthAssistantScreen(
                navController = navController,
                returnPlantId = returnPlantId
            )
        }

        composable("search") {
            SearchScreen(navController = navController, plantViewModel = plantViewModel)
        }
    }
}