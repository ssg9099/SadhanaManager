package com.ssg9099.sadhanamanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ssg9099.sadhanamanager.data.SettingsDataStore
import com.ssg9099.sadhanamanager.database.SadhanaDatabase
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import com.ssg9099.sadhanamanager.ui.screens.HistoryDetailScreen
import com.ssg9099.sadhanamanager.ui.screens.HistoryScreen
import com.ssg9099.sadhanamanager.ui.screens.HomeScreen
import com.ssg9099.sadhanamanager.ui.screens.SettingsScreen
import com.ssg9099.sadhanamanager.ui.screens.SummaryScreen
import com.ssg9099.sadhanamanager.ui.theme.SadhanaManagerTheme
import com.ssg9099.sadhanamanager.viewmodel.SadhanaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI for simplicity
        val database = SadhanaDatabase.getDatabase(this)
        val settingsDataStore = SettingsDataStore(this)
        val repository = SadhanaRepository(database.sadhanaDao(), settingsDataStore)
        
        enableEdgeToEdge()
        setContent {
            val viewModel: SadhanaViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return SadhanaViewModel(repository) as T
                    }
                }
            )
            val uiState by viewModel.uiState.collectAsState()

            SadhanaManagerTheme(themeMode = uiState.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onSettingsClick = { navController.navigate("settings") },
                                onHistoryClick = { navController.navigate("history") }
                            )
                        }
                        composable("history") {
                            HistoryScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onViewRecord = { date -> navController.navigate("history_detail/$date") },
                                onEditRecord = { navController.navigate("home") }
                            )
                        }
                        composable("history_detail/{date}") { backStackEntry ->
                            val date = backStackEntry.arguments?.getString("date") ?: ""
                            HistoryDetailScreen(
                                viewModel = viewModel,
                                date = date,
                                onBack = { navController.popBackStack() },
                                onEdit = { navController.navigate("home") }
                            )
                        }
                        composable("summary") {
                            SummaryScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onSummaryClick = { navController.navigate("summary") }
                            )
                        }
                    }
                }
            }
        }
    }
}
