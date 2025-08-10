package com.example.businify

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.businify.ui.theme.BusinifyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Pass the application instance to the main App composable.
            // This is needed for the ViewModel factories that require a context.
            BusinifyApp(application)
        }
    }
}
