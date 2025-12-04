package com.example.lostandfoundboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lostandfoundboard.presentation.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = ColorPrimario, secondary = ColorSecundario, tertiary = ColorSecundario)) {
                AppNavegacion()
            }
        }
    }
}

@Composable
fun AppNavegacion() {
    val navController = rememberNavController()
    val viewModel: LostFoundViewModel = viewModel(factory = LostFoundViewModelFactory())

    val startDestination = if (viewModel.currentUser != null) "feed" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") { LoginScreen(navController, viewModel) }
        composable("feed") { FeedScreen(navController, viewModel) }
        composable("publicar") { PublicarScreen(navController, viewModel) }
        composable("chat/{itemId}", arguments = listOf(navArgument("itemId") { type = NavType.StringType })) {
            ChatScreen(navController, viewModel, it.arguments?.getString("itemId") ?: "")
        }
    }
}