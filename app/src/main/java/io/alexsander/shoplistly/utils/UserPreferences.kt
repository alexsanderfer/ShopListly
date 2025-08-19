package io.alexsander.shoplistly.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey // Importante para Set<String>
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlin.text.get

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    // Keys para as preferências
    private companion object {
        private val DISTANCE_UNIT_KEY = stringPreferencesKey("distance_unit")
        private val WEIGHT_UNIT_KEY = stringPreferencesKey("weight_unit")
        private val VEHICLE_TYPES_KEY = stringSetPreferencesKey("vehicle_types")
        private val CARGO_TYPES_KEY = stringSetPreferencesKey("cargo_types")
        private val TRAILER_TYPES_KEY = stringSetPreferencesKey("trailer_types")
        private val LANGUAGE_KEY = stringPreferencesKey("app_language")
        private val THEME_KEY = stringPreferencesKey("theme_preference")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val CURRENCY_KEY = stringPreferencesKey("currency_preference")
    }

    // Salva o estado de conclusão do onboarding
    suspend fun saveOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = completed
        }
    }

    // Lê o estado de conclusão do onboarding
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
                preferences[THEME_KEY] ?: "system" // Valor padrão
            }
    }

    // --- Métodos para Unidade de Distância (Mantém como String) ---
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

    // --- Métodos para Unidade de Peso (Mantém como String) ---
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

    // --- NOVOS MÉTODOS PARA GERENCIAR LISTAS DE STRINGS (SETS) ---

    // Métodos para Tipos de Veículo
    suspend fun addVehicleType(type: String) {
        context.dataStore.edit { preferences ->
            val currentTypes = preferences[VEHICLE_TYPES_KEY].orEmpty().toMutableSet()
            currentTypes.add(type)
            preferences[VEHICLE_TYPES_KEY] = currentTypes
        }
    }

    suspend fun removeVehicleType(type: String) {
        context.dataStore.edit { preferences ->
            val currentTypes = preferences[VEHICLE_TYPES_KEY].orEmpty().toMutableSet()
            currentTypes.remove(type)
            preferences[VEHICLE_TYPES_KEY] = currentTypes
        }
    }

    fun getVehicleTypes(): Flow<Set<String>> {
        return context.dataStore.data.map { preferences ->
            preferences[VEHICLE_TYPES_KEY].orEmpty()
        }
    }

    // Métodos para Tipos de Carga
    suspend fun addCargoType(type: String) {
        context.dataStore.edit { preferences ->
            val currentTypes = preferences[CARGO_TYPES_KEY].orEmpty().toMutableSet()
            currentTypes.add(type)
            preferences[CARGO_TYPES_KEY] = currentTypes
        }
    }

    suspend fun removeCargoType(type: String) {
        context.dataStore.edit { preferences ->
            val currentTypes = preferences[CARGO_TYPES_KEY].orEmpty().toMutableSet()
            currentTypes.remove(type)
            preferences[CARGO_TYPES_KEY] = currentTypes
        }
    }

    fun getCargoTypes(): Flow<Set<String>> {
        return context.dataStore.data.map { preferences ->
            preferences[CARGO_TYPES_KEY].orEmpty()
        }
    }

    // Métodos para Tipos de Reboque
    suspend fun addTrailerType(type: String) {
        context.dataStore.edit { preferences ->
            val currentTypes = preferences[TRAILER_TYPES_KEY].orEmpty().toMutableSet()
            currentTypes.add(type)
            preferences[TRAILER_TYPES_KEY] = currentTypes
        }
    }

    suspend fun removeTrailerType(type: String) {
        context.dataStore.edit { preferences ->
            val currentTypes = preferences[TRAILER_TYPES_KEY].orEmpty().toMutableSet()
            currentTypes.remove(type)
            preferences[TRAILER_TYPES_KEY] = currentTypes
        }
    }

    fun getTrailerTypes(): Flow<Set<String>> {
        return context.dataStore.data.map { preferences ->
            preferences[TRAILER_TYPES_KEY].orEmpty()
        }
    }

    // Preferência de Idioma
    fun getLanguagePreference(): Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[LANGUAGE_KEY] ?: "system"
        }

    suspend fun saveLanguagePreference(languageCode: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = languageCode
        }
    }

    // Preferência de Moeda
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

fun Context.isOnboardingCompletedBlocking(): Boolean {
    // CUIDADO: Usar runBlocking na Main Thread pode causar ANR.
    // Para depuração, OK, mas para produção, prefira `collectAsStateWithLifecycle` ou `first()` em coroutine.
    return runBlocking { UserPreferences(this@isOnboardingCompletedBlocking).isOnboardingCompleted.first() }
}