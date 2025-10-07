/*
 * Copyright (c) 2025. Created by Alexsander at 10/7. All rights reserved.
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.AndroidEntryPoint
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.presentation.RootGraph
import io.alexsander.shoplistly.ui.theme.ShopListlyTheme
import io.alexsander.shoplistly.utils.AdUtils
import io.alexsander.shoplistly.utils.LocaleContextWrapper
import io.alexsander.shoplistly.utils.UserPreferences
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ThemeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

private const val TAG = "MainActivity"
private const val BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
private const val INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"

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

                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()

                var showBannerAd by remember { mutableStateOf(true) }
                var isAdLoaded by remember { mutableStateOf(false) }

                val currentIsPremium by rememberUpdatedState(isPremium)

                LaunchedEffect(Unit) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        MobileAds.initialize(context) {
                            Log.d(TAG, "Mobile Ads initialized")
                            AdUtils.preload(context)
                        }
                    }
                }

                LaunchedEffect(navBackStackEntry, isPremium) {
                    val currentDestination = navBackStackEntry?.destination

                    showBannerAd = !isPremium && currentDestination?.hierarchy?.any { destination ->
                        destination == Destination.Home ||
                                destination == Destination.Categories ||
                                destination.route?.startsWith("ListDetails") == true
                    } == true

                    if (!currentIsPremium && currentDestination == Destination.Home) {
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
                        RootGraph(
                            navController = navController,
                            modifier = Modifier,
                            startDestination = Destination.Home,
                            isAdLoaded = isAdLoaded,
                            isPremium = isPremium,
                            premiumViewModel = premiumViewModel
                        )

                        if (showBannerAd) {
                            BannerAdView(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = bottomNavHeight)
                                    .fillMaxWidth()
                                    .height(bannerHeight),
                                onAdLoaded = { isAdLoaded = true }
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
                        currentOnAdLoaded()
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
