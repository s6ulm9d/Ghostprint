package com.ghostprint.ui.domain

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

val Context.dataStore by preferencesDataStore(name = "ghostprint_settings")

class SettingsStore(private val context: Context) {

    private val keyThreshold = floatPreferencesKey("threshold")
    private val keyConsent = booleanPreferencesKey("consent_enabled")
    private val keyPaused = booleanPreferencesKey("logging_paused")

    private val defaultThreshold = 1.5f

    /** ---- Threshold ---- **/
    fun getThreshold(): Float = runBlocking {
        context.dataStore.data.map { it[keyThreshold] ?: defaultThreshold }.first()
    }

    suspend fun setThreshold(value: Float) {
        context.dataStore.edit { it[keyThreshold] = value }
    }

    /** ---- Consent ---- **/
    fun isConsentEnabled(): Boolean = runBlocking {
        context.dataStore.data.map { it[keyConsent] ?: false }.first()
    }

    suspend fun setConsentEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keyConsent] = enabled }
    }

    /** ---- Logging Paused ---- **/
    fun isLoggingPaused(): Boolean = runBlocking {
        context.dataStore.data.map { it[keyPaused] ?: false }.first()
    }

    suspend fun setLoggingPaused(paused: Boolean) {
        context.dataStore.edit { it[keyPaused] = paused }
    }

    /** ---- Reactive Flows ---- **/
    val thresholdFlow: Flow<Float> = context.dataStore.data.map { it[keyThreshold] ?: defaultThreshold }
    val consentFlow: Flow<Boolean> = context.dataStore.data.map { it[keyConsent] ?: false }
    val pausedFlow: Flow<Boolean> = context.dataStore.data.map { it[keyPaused] ?: false }
}