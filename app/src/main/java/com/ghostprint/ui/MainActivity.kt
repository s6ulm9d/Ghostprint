package com.ghostprint.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ghostprint.ui.controls.GhostPrintControls
import com.ghostprint.ui.domain.SettingsStore
import com.ghostprint.ui.navigation.NavRoutes
import com.ghostprint.ui.service.LoggerForegroundService
import com.ghostprint.ui.ui.ConsentScreen
import com.ghostprint.ui.ui.logs.LogsScreen
import com.ghostprint.ui.ui.logs.LogsViewModel
import com.ghostprint.ui.ui.logs.LogsViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            Log.d("MainActivity", "POST_NOTIFICATIONS granted=$granted")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val settingsStore = SettingsStore(this)
        val dao = (application as GhostPrintApp).db.logEventDao()

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val startDestination =
                    if (settingsStore.isConsentEnabled()) NavRoutes.Controls.route else "consent"

                Scaffold(
                    bottomBar = {
                        if (settingsStore.isConsentEnabled()) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = false,
                                    onClick = { navController.navigate(NavRoutes.Controls.route) },
                                    label = { Text("Controls") },
                                    icon = {}
                                )
                                NavigationBarItem(
                                    selected = false,
                                    onClick = { navController.navigate(NavRoutes.Logs.route) },
                                    label = { Text("Logs") },
                                    icon = {}
                                )
                            }
                        }
                    }
                ) { paddingValues ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(paddingValues)
                    ) {
                        composable("consent") {
                            ConsentScreen(
                                isServiceEnabled = true,
                                onOpenAccessibility = {
                                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                },
                                onConsentGranted = {
                                    // Persist consent in coroutine
                                    lifecycleScope.launch {
                                        settingsStore.setConsentEnabled(true)
                                    }
                                    navController.navigate(NavRoutes.Controls.route) {
                                        popUpTo("consent") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(NavRoutes.Controls.route) {
                            GhostPrintControls(
                                settingsStore = settingsStore,
                                onStartService = { startLoggerService() },
                                onStopService = { stopLoggerService() },
                                onOpenAccessibility = {
                                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                }
                            )
                        }
                        composable(NavRoutes.Logs.route) {
                            val factory = LogsViewModelFactory(dao)
                            val vm: LogsViewModel = viewModel(factory = factory)
                            LogsScreen(vm)
                        }
                    }
                }
            }
        }
    }

    private fun startLoggerService() {
        val intent = Intent(this, LoggerForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Log.d("MainActivity", "LoggerForegroundService started")
    }

    private fun stopLoggerService() {
        val intent = Intent(this, LoggerForegroundService::class.java)
        stopService(intent)
        Log.d("MainActivity", "LoggerForegroundService stopped")
    }
}