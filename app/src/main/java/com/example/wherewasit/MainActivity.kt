package com.example.wherewasit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.wherewasit.ui.navigation.AppNavigation
import com.example.wherewasit.ui.theme.WhereWasItTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhereWasItTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Apply innerPadding inside AppNavigation or let AppNavigation handle it
                    // NavHost automatically manages its own sizing but we can wrap it
                    // Actually it's better to pass innerPadding or let individual screens handle Scaffold
                    // Since each screen has its own Scaffold, we just provide the NavHost here.
                }
                
                // Let each screen manage its own Scaffold for TopAppBars
                AppNavigation(navController = navController)
            }
        }
    }
}