// ui/LogsViewModel.kt
package com.ghostprint.ui.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ghostprint.ui.data.AppDatabase
import com.ghostprint.ui.data.InputLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import android.app.Application
import androidx.lifecycle.AndroidViewModel

class LogsViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getInstance(app).inputLogDao()

    val logs: StateFlow<List<InputLog>> =
        dao.observeAll()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}