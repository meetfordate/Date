package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.AppViewModel
import com.example.ui.AppViewModelFactory
import com.example.ui.LiveCompanionApp
import com.example.ui.PrdAndSandboxScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Room persistence and repository pattern
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AppRepository(database.appDao())

        // 2. Instantiate custom ViewModel provider factory
        val viewModel: AppViewModel by viewModels {
            AppViewModelFactory(application, repository)
        }

        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf("STUDIO") } // "STUDIO" | "APP"

                val navBarItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF1D192B),
                    selectedTextColor = Color(0xFF1D192B),
                    indicatorColor = Color(0xFFE8DEF8),
                    unselectedIconColor = Color(0xFF1D192B).copy(alpha = 0.6f),
                    unselectedTextColor = Color(0xFF1D192B).copy(alpha = 0.6f)
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("main_tab_navigation"),
                            containerColor = Color(0xFFF3EDF7)
                        ) {
                            NavigationBarItem(
                                selected = currentTab == "STUDIO",
                                onClick = { currentTab = "STUDIO" },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Assignment,
                                        contentDescription = "Product Studio"
                                    )
                                },
                                label = { Text("Studio & PRD") },
                                colors = navBarItemColors,
                                modifier = Modifier.testTag("menu_tab_studio")
                            )

                            NavigationBarItem(
                                selected = currentTab == "APP",
                                onClick = { currentTab = "APP" },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.PhoneAndroid,
                                        contentDescription = "Companion App"
                                    )
                                },
                                label = { Text("Chat For Date") },
                                colors = navBarItemColors,
                                modifier = Modifier.testTag("menu_tab_app")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                bottom = innerPadding.calculateBottomPadding()
                            )
                    ) {
                        if (currentTab == "STUDIO") {
                            PrdAndSandboxScreen(viewModel = viewModel)
                        } else {
                            LiveCompanionApp(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
