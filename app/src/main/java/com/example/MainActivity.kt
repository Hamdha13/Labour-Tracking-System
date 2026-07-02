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
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    
    private val viewModel: LabourViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
                    val loginError by viewModel.loginError.collectAsState()

                    if (isLoggedIn) {
                        DashboardScreen(
                            viewModel = viewModel,
                            onLogout = { viewModel.logout() }
                        )
                    } else {
                        LoginScreen(
                            onLoginSuccess = { username, password ->
                                viewModel.login(username, password)
                            },
                            errorMessage = loginError
                        )
                    }
                }
            }
        }
    }
}
