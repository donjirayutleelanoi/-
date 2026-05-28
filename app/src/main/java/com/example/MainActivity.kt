package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.MainViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthMainScreen
import com.example.ui.screens.InstructorDashboardScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    val currentUser by viewModel.currentUser.collectAsState()

                    if (currentUser == null) {
                        AuthMainScreen(
                            viewModel = viewModel,
                            onLoginSuccess = { _ ->
                                // Role routing is reactively triggered via viewModel session below
                            }
                        )
                    } else {
                        when (currentUser?.role) {
                            "student" -> StudentDashboardScreen(viewModel = viewModel)
                            "instructor" -> InstructorDashboardScreen(viewModel = viewModel)
                            "admin" -> AdminDashboardScreen(viewModel = viewModel)
                            else -> AuthMainScreen(viewModel = viewModel, onLoginSuccess = {})
                        }
                    }
                }
            }
        }
    }
}
