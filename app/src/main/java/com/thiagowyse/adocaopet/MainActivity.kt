package com.thiagowyse.adocaopet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.thiagowyse.adocaopet.ui.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "main") {
                        composable("main") { MainScreen(navController) }
                        composable("animal_list") { AnimalListScreen(navController) }
                        composable("animal_detail/{animalId}") { backStackEntry ->
                            val animalId = backStackEntry.arguments?.getString("animalId") ?: ""
                            AnimalDetailScreen(navController, animalId)
                        }
                        composable("add_animal") { AddAnimalScreen(navController) }
                        composable("donation_list") { DonationListScreen(navController) }
                        composable("add_donation") { AddDonationScreen(navController) }
                        composable("about") { AboutScreen(navController) }
                    }
                }
            }
        }
    }
}
