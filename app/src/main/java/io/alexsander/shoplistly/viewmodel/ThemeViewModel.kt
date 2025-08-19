package io.alexsander.shoplistly.viewmodel

import android.app.Application
import android.content.res.Configuration
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.alexsander.shoplistly.utils.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferences = UserPreferences(application)

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private var lastKnownThemePreference: String = "system"

    init {
        viewModelScope.launch {
            // Mude de getDarkModePreference() para getThemePreference()
            userPreferences.getThemePreference().collect { preference ->
                lastKnownThemePreference = preference
                _isDarkTheme.value = when (preference) {
                    "dark" -> true // Use "dark" em vez de "dark_mode"
                    "light" -> false // Use "light" em vez de "light_mode"
                    "system" -> isSystemInDarkTheme()
                    else -> isSystemInDarkTheme() // Fallback
                }
            }
        }
    }

    private fun isSystemInDarkTheme(): Boolean {
        return getApplication<Application>().resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    }

    // Mude de saveDarkModePreference para saveThemePreference
    fun toggleTheme(themeOption: String) {
        viewModelScope.launch {
            userPreferences.saveThemePreference(themeOption)
        }
    }

    fun onSystemThemeChanged() {
        if (lastKnownThemePreference == "system") {
            _isDarkTheme.value = isSystemInDarkTheme()
        }
    }
}