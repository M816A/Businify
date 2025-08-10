package com.example.businify.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

// Extension property to delegate DataStore creation to the context.
// This ensures a single instance of DataStore is used.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * A repository for managing user-specific settings, like the app theme.
 */
interface SettingsRepository {
    /**
     * A flow that emits the current theme preference.
     */
    val themeMode: Flow<ThemeMode>

    /**
     * Saves the user's theme preference.
     */
    suspend fun setThemeMode(mode: ThemeMode)

    /**
     * A flow that emits the current AI model preference.
     */
    val aiModel: Flow<String>

    /**
     * Saves the user's AI model preference.
     */
    suspend fun setAiModel(model: String)
}

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    private val THEME_KEY = stringPreferencesKey("theme_mode")
    private val AI_MODEL_KEY = stringPreferencesKey("ai_model_preference")
    private val defaultModel = "openrouter/meta-llama-3-8b-instruct"

    override val themeMode: Flow<ThemeMode> = context.dataStore.data
        .map { preferences ->
            // Read the string from DataStore and convert it to a ThemeMode enum.
            // Default to SYSTEM if no preference is found.
            ThemeMode.valueOf(preferences[THEME_KEY] ?: ThemeMode.SYSTEM.name)
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { settings ->
            settings[THEME_KEY] = mode.name
        }
    }

    override val aiModel: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[AI_MODEL_KEY] ?: defaultModel
    }

    override suspend fun setAiModel(model: String) {
        context.dataStore.edit { settings ->
            settings[AI_MODEL_KEY] = model
        }
    }
}
