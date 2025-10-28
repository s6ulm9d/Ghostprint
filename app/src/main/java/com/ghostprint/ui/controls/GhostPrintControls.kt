package com.ghostprint.ui.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ghostprint.ui.domain.SettingsStore

@Composable
fun GhostPrintControls(
    settingsStore: SettingsStore,
    onStartService: () -> Unit,
    onStopService: () -> Unit,
    onOpenAccessibility: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("GhostPrint Controls", style = MaterialTheme.typography.headlineSmall)

        Button(onClick = onStartService) { Text("Start Logger Service") }
        Button(onClick = onStopService) { Text("Stop Logger Service") }
        Button(onClick = onOpenAccessibility) { Text("Open Accessibility Settings") }

        Text("Consent: ${if (settingsStore.isConsentEnabled()) "Granted" else "Not Granted"}")
        Text("Logging: ${if (settingsStore.isLoggingPaused()) "Paused" else "Active"}")
    }
}