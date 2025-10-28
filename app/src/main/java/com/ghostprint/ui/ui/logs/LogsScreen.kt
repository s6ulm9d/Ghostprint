// ui/logs/LogsScreen.kt
package com.ghostprint.ui.ui.logs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ghostprint.ui.data.AppDatabase
import com.ghostprint.ui.data.InputLog
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun LogsScreen(vm: LogsViewModel) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).inputLogDao() }
    val scope = rememberCoroutineScope()
    var logs by remember { mutableStateOf<List<InputLog>>(emptyList()) }

    LaunchedEffect(Unit) {
        dao.observeAll().collectLatest { logs = it }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("GhostPrint Logs", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { scope.launch { dao.clearAll() } }) {
                Text("Clear")
            }
        }
        Spacer(Modifier.height(8.dp))

        if (logs.isEmpty()) {
            Text("No logs yet. Interact with your device to see events here.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(logs) { log ->
                    LogRow(log)
                }
            }
        }
    }
}

@Composable
private fun LogRow(log: InputLog) {
    Surface(
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = log.type,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = log.message,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatTimestamp(log.timestamp),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}