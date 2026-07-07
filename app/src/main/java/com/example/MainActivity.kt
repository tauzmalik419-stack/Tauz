package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.db.AppDatabase
import com.example.data.repository.DocumentRepository
import com.example.ui.screens.DocProcessorApp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DocumentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Database and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = DocumentRepository(database.documentDao())

        // Initialize ViewModel with custom Factory
        val viewModel = ViewModelProvider(
            this,
            DocumentViewModel.Factory(application, repository)
        )[DocumentViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DocProcessorApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
