package io.alexsander.shoplistly.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    // Keys for preferences
    private companion object {
        private val DISTANCE_UNIT_KEY = stringPreferencesKey("distance_unit")
        private val WEIGHT_UNIT_KEY = stringPreferencesKey("weight_unit")
        private val LANGUAGE_KEY = stringPreferencesKey("app_language")
        private val THEME_KEY = stringPreferencesKey("theme_preference")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val CURRENCY_KEY = stringPreferencesKey("currency_preference")
    }

    // Reads the onboarding completion status
    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] ?: false
        }

    suspend fun saveThemePreference(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = theme
        }
    }

    fun getThemePreference(): Flow<String> {
        return context.dataStore.data
            .map { preferences ->
                preferences[THEME_KEY] ?: "system" // Default value
            }
    }

    // --- Methods for Distance Unit (Keep as String) ---
    suspend fun saveDistanceUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[DISTANCE_UNIT_KEY] = unit
        }
    }

    fun getDistanceUnit(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[DISTANCE_UNIT_KEY]
        }
    }

    // --- Methods for Weight Unit (Keep as String) ---
    suspend fun saveWeightUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[WEIGHT_UNIT_KEY] = unit
        }
    }

    fun getWeightUnit(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[WEIGHT_UNIT_KEY]
        }
    }


    // Language Preference
    fun getLanguagePreference(): Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[LANGUAGE_KEY] ?: "system"
        }

    suspend fun saveLanguagePreference(languageCode: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = languageCode
        }
    }

    // Currency Preference
    fun getCurrencyPreference(): Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[CURRENCY_KEY] ?: "system"
        }

    suspend fun saveCurrencyPreference(currencyCode: String) {
        context.dataStore.edit { preferences ->
            preferences[CURRENCY_KEY] = currencyCode
        }
    }
}