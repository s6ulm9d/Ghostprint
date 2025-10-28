package com.ghostprint.ui.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import com.ghostprint.ui.data.LogEvent
import com.ghostprint.ui.data.LogEventDao
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Exposes both paged history and a live events stream.
 * LogPipeline should call LogsViewModelBridge.emitLive(event) to surface live items.
 */
class LogsViewModel(
    private val dao: LogEventDao
) : ViewModel() {

    // Paging: most recent first
    val pagingFlow = Pager(
        config = PagingConfig(pageSize = 50, enablePlaceholders = false),
        pagingSourceFactory = { dao.pagedRecent() }
    ).flow.cachedIn(viewModelScope)

    // Live events
    private val _liveEvents = MutableSharedFlow<LogEvent>(replay = 20, extraBufferCapacity = 100)
    val liveEvents = _liveEvents.asSharedFlow()

    // Count for header/status
    val totalCount: StateFlow<Long> =
        dao.countFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    internal suspend fun emitLive(event: LogEvent) {
        _liveEvents.emit(event)
    }
}

/**
 * Bridge object so non-UI layers (LogPipeline) can push live events
 * without holding a reference to the ViewModel instance directly.
 */
object LogsViewModelBridge {
    private var currentEmitter: (suspend (LogEvent) -> Unit)? = null

    suspend fun emitLive(event: LogEvent) {
        currentEmitter?.invoke(event)
    }

    fun attach(vm: LogsViewModel) {
        currentEmitter = { vm.emitLive(it) }
    }

    fun detach() {
        currentEmitter = null
    }
}