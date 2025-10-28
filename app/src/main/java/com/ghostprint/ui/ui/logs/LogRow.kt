package com.ghostprint.ui.ui.logs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ghostprint.ui.data.LogEvent

@Composable
fun LogRow(ev: LogEvent) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text("${ev.pkg} • ${ev.cls}", style = MaterialTheme.typography.bodyMedium)
        Text(ev.text ?: "", style = MaterialTheme.typography.bodySmall)
        Text("${ev.ts}", style = MaterialTheme.typography.labelSmall)
    }
}