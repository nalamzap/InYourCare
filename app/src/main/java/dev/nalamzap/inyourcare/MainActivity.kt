package dev.nalamzap.inyourcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dev.nalamzap.inyourcare.ui.AppContent
import dev.nalamzap.inyourcare.ui.MainViewModel
import dev.nalamzap.inyourcare.ui.theme.InYourCareTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InYourCareTheme {
                AppContent()
            }
        }
    }
}
