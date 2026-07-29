package com.ssg9099.sadhanamanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ssg9099.sadhanamanager.database.SadhanaDatabase
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import com.ssg9099.sadhanamanager.ui.screens.HomeScreen
import com.ssg9099.sadhanamanager.ui.theme.SadhanaManagerTheme
import com.ssg9099.sadhanamanager.viewmodel.SadhanaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI for simplicity
        val database = SadhanaDatabase.getDatabase(this)
        val repository = SadhanaRepository(database.sadhanaDao())
        
        enableEdgeToEdge()
        setContent {
            SadhanaManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: SadhanaViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return SadhanaViewModel(repository) as T
                            }
                        }
                    )
                    HomeScreen(viewModel = viewModel)
                }
            }
        }
    }
}
