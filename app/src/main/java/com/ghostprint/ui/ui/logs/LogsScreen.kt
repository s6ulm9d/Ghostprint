package com.ghostprint.ui.ui.logs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import com.ghostprint.ui.data.LogEvent
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LogsScreen(viewModel: LogsViewModel) {
    // Attach bridge so live events can be emitted from LogPipeline
    LaunchedEffect(viewModel) {
        LogsViewModelBridge.attach(viewModel)
    }

    val totalCount by viewModel.totalCount.collectAsState()
    val pagingItems = viewModel.pagingFlow.collectAsLazyPagingItems()

    // Snapshot live events (recent, transient)
    val liveList = mutableListOf<LogEvent>()
    LaunchedEffect(Unit) {
        viewModel.liveEvents.collectLatest { ev ->
            // Keep a short in-memory window
            if (liveList.size > 30) liveList.removeAt(0)
            liveList.add(ev)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "Logs (${totalCount})",
            style = MaterialTheme.typography.titleMedium
        )
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Live section
        Text(
            text = "Live",
            style = MaterialTheme.typography.labelLarge
        )
        LazyColumn {
            if (liveList.isEmpty()) {
                item { Text("No live events yet") }
            } else {
                items(liveList.reversed()) { ev ->
                    LogRow(ev)
                }
            }
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // History section (paged)
        Text(
            text = "History",
            style = MaterialTheme.typography.labelLarge
        )
        LazyColumn {
            if (pagingItems.itemCount == 0) {
                item { Text("No history yet") }
            } else {
                items(pagingItems.itemCount) { index ->
                    pagingItems[index]?.let { ev ->
                        LogRow(ev)
                    }
                }
            }
        }
    }
}