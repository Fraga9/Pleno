package com.example.pleno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pleno.core.navigation.PlenaNavGraph
import com.example.pleno.core.navigation.bottomNavItems
import com.example.pleno.core.theme.PlenaTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Actividad principal de Pleno
 *
 * @AndroidEntryPoint habilita inyección de dependencias con Hilt
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PlenaTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            bottomNavItems.forEach { item ->
                                NavigationBarItem(
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    selected = currentRoute == item.screen.route,
                                    onClick = {
                                        if (currentRoute != item.screen.route) {
                                            navController.navigate(item.screen.route) {
                                                // Pop up to the start destination to avoid building a large stack
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                // Avoid multiple copies of the same destination
                                                launchSingleTop = true
                                                // Restore state when reselecting a previously selected item
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { paddingValues ->
                    PlenaNavGraph(
                        navController = navController,
                        modifier = Modifier.padding(paddingValues),
                        startDestination = com.example.pleno.core.navigation.Screen.Dashboard.route
                    )
                }
            }
        }
    }
}

