/*
 * Copyright (c) 2025. Created by Alexsander at 10/10. All rights reserved.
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.AndroidEntryPoint
import io.alexsander.shoplistly.navigation.AppNavigation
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

            val themeViewModel: ThemeViewModel = hiltViewModel()
            val premiumViewModel: PremiumViewModel = hiltViewModel()
            val adViewModel: AdViewModel = hiltViewModel()

            val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()
            val isPremium by premiumViewModel.isPremium.collectAsState()
            val showBannerAd by adViewModel.showBannerAd.collectAsState()
            val isAdLoaded by adViewModel.isAdLoaded.collectAsState()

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
                MobileAds.initialize(context) { initStatus ->
                    Log.d(TAG, "Mobile Ads initialized: ${initStatus.adapterStatusMap}")
                    AdUtils.preload(context) {
                        Log.d(TAG, "Interstitial preloaded successfully")
                    }
                }
            }

            ShopListlyTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentIsPremium by rememberUpdatedState(isPremium)

                // Controla quando mostrar o banner ad baseado na rota E status premium
                LaunchedEffect(navBackStackEntry, isPremium) {
                    val currentDestination = navBackStackEntry?.destination
                    val shouldShowBanner = !isPremium

                    Log.d(
                        TAG,
                        "State changed - isPremium: $isPremium, shouldShowBanner: $shouldShowBanner"
                    )
                    adViewModel.setShowBannerAd(shouldShowBanner)

                    // Se virou premium, garante que o ad está escondido
                    if (isPremium) {
                        adViewModel.setAdLoaded(false)
                        Log.d(TAG, "Premium ativado - banner ad removido")
                    }

                    // Mostra interstitial ao voltar para Home (apenas se não for premium)
                    if (!currentIsPremium && currentDestination?.hasRoute(HomeRoute::class) == true) {
                        AdUtils.showIfAvailable(this@MainActivity) {
                            Log.d(TAG, "Interstitial exibido ao retornar ao Home")
                        }
                    }
                }

                val bannerHeight = 60.dp
                val bottomNavHeight = 85.dp
                val shouldShowBanner = showBannerAd && !isPremium

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavigation(
                            modifier = Modifier
                                .padding(innerPadding)
                                .padding(
                                    bottom = if (shouldShowBanner && isAdLoaded)
                                        bannerHeight + bottomNavHeight
                                    else
                                        0.dp
                                )
                        )

                        // Banner Ad sempre presente quando não é premium
                        if (shouldShowBanner) {
                            BannerAdView(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = bottomNavHeight)
                                    .fillMaxWidth()
                                    .height(bannerHeight),
                                onAdLoaded = {
                                    adViewModel.setAdLoaded(true)
                                    Log.d(TAG, "Banner ad loaded successfully")
                                },
                                onAdFailedToLoad = { error ->
                                    adViewModel.setAdLoaded(false)
                                    Log.e(TAG, "Banner ad failed to load: ${error.message}")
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
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: (LoadAdError) -> Unit = {}
) {
    val context = LocalContext.current
    val currentOnAdLoaded by rememberUpdatedState(onAdLoaded)
    val currentOnAdFailedToLoad by rememberUpdatedState(onAdFailedToLoad)

    var adView by remember { mutableStateOf<AdView?>(null) }

    DisposableEffect(Unit) {
        Log.d(TAG, "BannerAdView created")
        onDispose {
            Log.d(TAG, "BannerAdView disposed, destroying AdView")
            adView?.destroy()
        }
    }

    AndroidView(
        modifier = modifier.background(Color.Transparent),
        factory = { ctx ->
            Log.d(TAG, "Creating new AdView instance")
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = BANNER_ID

                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d(TAG, "✓ Banner ad loaded successfully")
                        currentOnAdLoaded()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.e(
                            TAG, """
                            ✗ Banner failed to load:
                            - Message: ${error.message}
                            - Code: ${error.code}
                            - Domain: ${error.domain}
                            - Cause: ${error.cause}
                            - Response Info: ${error.responseInfo}
                        """.trimIndent()
                        )
                        currentOnAdFailedToLoad(error)
                    }

                    override fun onAdOpened() {
                        Log.d(TAG, "Banner ad opened")
                    }

                    override fun onAdClicked() {
                        Log.d(TAG, "Banner ad clicked")
                    }

                    override fun onAdImpression() {
                        Log.d(TAG, "Banner ad impression recorded")
                    }
                }

                adView = this

                val adRequest = AdRequest.Builder().build()
                loadAd(adRequest)
                Log.d(TAG, "Banner ad request sent with ID: $BANNER_ID")
            }
        },
        update = { view ->
            if (view.adListener == null) {
                Log.w(TAG, "AdView perdeu o listener, reconfigurando...")
            }
        }
    )
}