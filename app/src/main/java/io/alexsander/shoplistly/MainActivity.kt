/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import io.alexsander.shoplistly.navigation.navhost.AppNavigation
import io.alexsander.shoplistly.ui.theme.ShopListlyTheme
import io.alexsander.shoplistly.utils.AdViewModel
import io.alexsander.shoplistly.utils.LocaleContextWrapper
import io.alexsander.shoplistly.utils.UserPreferences
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ThemeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

@ExperimentalFoundationApi
@ExperimentalLayoutApi
@ExperimentalMaterial3Api
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        userPreferences = UserPreferences(this)

        setContent {
            val view = LocalView.current
            val configuration = LocalConfiguration.current

            val themeViewModel: ThemeViewModel = hiltViewModel()
            val premiumViewModel: PremiumViewModel = hiltViewModel()
            val adViewModel: AdViewModel = hiltViewModel()

            val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()
            val isPremium by premiumViewModel.isPremium.collectAsState()

            DisposableEffect(isDarkTheme) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }
                onDispose { }
            }

            DisposableEffect(configuration) {
                themeViewModel.onSystemThemeChanged()
                onDispose {}
            }

            ShopListlyTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavigation(
                            modifier = Modifier
                                .padding(innerPadding),
                            premiumViewModel = premiumViewModel,
                            adViewModel = adViewModel
                        )
                    }
                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val prefs = UserPreferences(newBase)
        val lang = runBlocking { prefs.getLanguagePreference().first() }
        val locale = when (lang) {
            "system" -> Locale.getDefault()
            "pt-BR" -> Locale("pt", "BR")
            "es-ES" -> Locale("es", "ES")
            else -> Locale(lang)
        }
        super.attachBaseContext(LocaleContextWrapper.wrap(newBase, locale))
    }
}
