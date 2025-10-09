/*
 * Copyright (c) 2025. Created by Alexsander at 10/9. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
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
import io.alexsander.shoplistly.navigation.AppNavigation
import io.alexsander.shoplistly.navigation.CategoriesRoute
import io.alexsander.shoplistly.navigation.HomeRoute
import io.alexsander.shoplistly.ui.theme.ShopListlyTheme
import io.alexsander.shoplistly.utils.AdUtils
import io.alexsander.shoplistly.utils.AdViewModel
import io.alexsander.shoplistly.utils.LocaleContextWrapper
import io.alexsander.shoplistly.utils.UserPreferences
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ThemeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

private const val TAG = "MainActivity"
private const val BANNER_ID = "ca-app-pub-3940256099942544/6300978111"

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
            val context = LocalContext.current
            val view = LocalView.current
            val configuration = LocalConfiguration.current
            val lifecycleOwner = LocalLifecycleOwner.current

            val themeViewModel: ThemeViewModel = hiltViewModel()
            val premiumViewModel: PremiumViewModel = hiltViewModel()
            val adViewModel: AdViewModel = hiltViewModel()

            val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()
            val isPremium by premiumViewModel.isPremium.collectAsState()
            val showBannerAd by adViewModel.showBannerAd.collectAsState()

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

            // Inicializa Mobile Ads
            LaunchedEffect(Unit) {
                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    MobileAds.initialize(context) {
                        Log.d(TAG, "Mobile Ads initialized")
                        AdUtils.preload(context)
                    }
                }
            }

            ShopListlyTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentIsPremium by rememberUpdatedState(isPremium)

                // Controla quando mostrar o banner ad baseado na rota
                LaunchedEffect(navBackStackEntry, isPremium) {
                    val currentDestination = navBackStackEntry?.destination

                    val shouldShowBanner =
                        !isPremium && currentDestination?.hierarchy?.any { destination ->
                            destination.hasRoute(HomeRoute::class) ||
                                    destination.hasRoute(CategoriesRoute::class)
                        } == true

                    adViewModel.setShowBannerAd(shouldShowBanner)

                    // Mostra interstitial ao voltar para Home
                    if (!currentIsPremium && currentDestination?.hasRoute(HomeRoute::class) == true) {
                        AdUtils.showIfAvailable(this@MainActivity) {
                            Log.d(TAG, "Interstitial exibido ao retornar ao Home")
                        }
                    }
                }

                val bannerHeight = 75.dp
                val bottomNavHeight = 80.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavigation(modifier = Modifier.padding(innerPadding))

                        if (showBannerAd) {
                            BannerAdView(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = bottomNavHeight)
                                    .fillMaxWidth()
                                    .height(bannerHeight),
                                onAdLoaded = {
                                    adViewModel.setAdLoaded(true)
                                    Log.d(TAG, "Banner ad loaded")
                                }
                            )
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

@Composable
private fun BannerAdView(
    modifier: Modifier = Modifier,
    onAdLoaded: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnAdLoaded by rememberUpdatedState(onAdLoaded)

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) {
                Log.d(TAG, "BannerAdView destroyed safely")
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier.background(Color.Transparent),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = BANNER_ID
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d(TAG, "Banner AdListener.onAdLoaded() called")
                        currentOnAdLoaded()
                    }

                    override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                        Log.e(TAG, "Banner failed to load: ${error.message}")
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        },
        onRelease = { adView ->
            adView.adListener = object : AdListener() {}
            adView.destroy()
        }
    )
}