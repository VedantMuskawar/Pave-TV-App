package com.pave.tvdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class SimpleMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    SimpleNavigationGraph(navController = navController)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleNavigationGraph(navController: NavHostController) {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }
    
    // Check if user is already logged in
    val isLoggedIn by remember { derivedStateOf { authManager.isUserLoggedIn() } }
    
    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) "org_select" else "login"
    ) {
        composable("login") {
            LoginScreen(
                onNavigateToOrgSelect = {
                    navController.navigate("org_select") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        
        composable("org_select") {
            OrgSelectScreen(
                onNavigateToDashboard = {
                    navController.navigate("dashboard") {
                        popUpTo("org_select") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("org_select") { inclusive = true }
                    }
                }
            )
        }
        
            composable("dashboard") {
                OptimizedDashboardScreen(
                    authManager = authManager,
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("dashboard") { inclusive = true }
                        }
                    }
                )
            }
    }
}


