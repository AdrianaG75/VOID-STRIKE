package com.voidstrike.game.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.progressStore by preferencesDataStore(name = "void_strike_progress")

class ProgressStore(private val context: Context) {
    private val unlockedKey = intPreferencesKey("unlocked_level")

    val unlockedLevel: Flow<Int> = context.progressStore.data.map { prefs ->
        (prefs[unlockedKey] ?: 1).coerceIn(1, 50)
    }

    suspend fun completeLevel(level: Int) {
        val nextUnlocked = (level + 1).coerceIn(1, 50)
        context.progressStore.edit { prefs ->
            val current = prefs[unlockedKey] ?: 1
            prefs[unlockedKey] = maxOf(current, nextUnlocked)
        }
    }
}
