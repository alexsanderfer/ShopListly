/*
 * Copyright (c) 2025. Created by Alexsander at 8/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.alexsander.shoplistly.data.model.MeasurementUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    // Keys for preferences
    private companion object {
        private val MEASUREMENT_UNIT_KEY = stringPreferencesKey("measurement_unit")
        private val LANGUAGE_KEY = stringPreferencesKey("app_language")
        private val THEME_KEY = stringPreferencesKey("theme_preference")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val CURRENCY_KEY = stringPreferencesKey("currency_preference")
        private val DEFAULT_CATEGORY_ID_KEY = intPreferencesKey("default_category_id")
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

    // --- Methods for MeasurementUnit ---
    suspend fun saveMeasurementUnit(unit: MeasurementUnit) {
        context.dataStore.edit { preferences ->
            preferences[MEASUREMENT_UNIT_KEY] = unit.name
        }
    }

    fun getMeasurementUnit(): Flow<MeasurementUnit> {
        return context.dataStore.data.map { preferences ->
            val unitName = preferences[MEASUREMENT_UNIT_KEY]
            try {
                if (unitName != null) {
                    MeasurementUnit.valueOf(unitName)
                } else {
                    MeasurementUnit.UNIT // Default
                }
            } catch (e: IllegalArgumentException) {
                MeasurementUnit.UNIT // Fallback to default if invalid value
            }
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

    // Default Category Preference
    fun getDefaultCategoryId(): Flow<Int?> = context.dataStore.data
        .map { preferences ->
            preferences[DEFAULT_CATEGORY_ID_KEY]
        }

    suspend fun saveDefaultCategoryId(categoryId: Int?) {
        context.dataStore.edit { preferences ->
            if (categoryId == null) {
                preferences.remove(DEFAULT_CATEGORY_ID_KEY)
            } else {
                preferences[DEFAULT_CATEGORY_ID_KEY] = categoryId
            }
        }
    }
}