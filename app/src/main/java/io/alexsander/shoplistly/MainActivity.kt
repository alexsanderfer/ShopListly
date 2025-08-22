/*
 * Copyright (c) 2025. Created by Alexsander at 8/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly

import android.content.ContentValues.TAG
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.AndroidEntryPoint
import io.alexsander.shoplistly.navigation.AppBottomNavigation
import io.alexsander.shoplistly.navigation.AppNavigation
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.navigation.isBottomNavVisible
import io.alexsander.shoplistly.ui.theme.ShopListlyTheme
import io.alexsander.shoplistly.utils.LocaleContextWrapper
import io.alexsander.shoplistly.utils.UserPreferences
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ThemeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

@ExperimentalMaterial3Api
@ExperimentalLayoutApi
@ExperimentalFoundationApi
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    object MainActivity {
        val bannerID = "ca-app-pub-3940256099942544/6300978111"
        val interstitialID = "ca-app-pub-3940256099942544/1033173712"
        val nativeID = "ca-app-pub-3940256099942544/2247696110"
        val rewardedID = "ca-app-pub-3940256099942544/5224354917"
        val TAG = "MainActivity"
    }

    private lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        userPreferences = UserPreferences(this)

        setContent {
            LocalContext.current
            val configuration = LocalConfiguration.current
            val view = LocalView.current

            val themeViewModel: ThemeViewModel = viewModel()
            val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()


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
                val premiumViewModel: PremiumViewModel = hiltViewModel()
                val isPremium by premiumViewModel.isPremium.collectAsState()

                MobileAds.initialize(this) {
                    Log.d(TAG, "Mobile Ads SDK initialized successfully")
                }
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val currentDestination = navBackStackEntry?.destination

                val showBannerAd = !isPremium && currentDestination?.hierarchy?.any {
                    it.hasRoute(Destination.Home::class) || it.hasRoute(Destination.ListDetails::class) || it.hasRoute(
                        Destination.Categories::class
                    )
                } == true

                var isAdLoaded by remember { mutableStateOf(false) }
                val bannerHeight = 75.dp
                val bottomNavHeight = 80.dp

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize(),
                    bottomBar = {
                        AppBottomNavigation(navController)
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavigation(
                            navController = navController,
                            modifier = Modifier.padding(innerPadding),
                            startDestination = Destination.Home,
                            isAdLoaded = isAdLoaded,
                            isPremium = isPremium,
                            premiumViewModel = premiumViewModel,
                        )

                        if (showBannerAd && !isPremium) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = if (isBottomNavVisible(currentRoute)) bottomNavHeight else 16.dp)
                                    .fillMaxWidth()
                                    .height(bannerHeight),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AndroidView(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .background(Color.Transparent),
                                    factory = { context ->
                                        AdView(context).apply {
                                            setAdSize(AdSize.BANNER)
                                            adUnitId = MainActivity.bannerID
                                            loadAd(AdRequest.Builder().build())
                                            this.adListener = object : AdListener() {
                                                override fun onAdLoaded() {
                                                    Log.d(TAG, "onAdLoaded")
                                                    isAdLoaded = true
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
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