package io.alexsander.shoplistly

import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.AndroidEntryPoint
import io.alexsander.shoplistly.navigation.AppBottomNavigation
import io.alexsander.shoplistly.navigation.AppNavigation
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.navigation.isBottomNavVisible
import io.alexsander.shoplistly.ui.screens.HomeScreen
import io.alexsander.shoplistly.ui.theme.ShopListlyTheme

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopListlyTheme {
                MobileAds.initialize(this) {
                    Log.d(TAG, "Mobile Ads SDK initialized successfully")
                }
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomBarDisabled = false

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        Column {
                            AndroidView(
                                modifier = Modifier.fillMaxWidth(),
                                factory = { context ->
                                    AdView(context).apply {
                                        setAdSize(AdSize.BANNER)
                                        adUnitId = MainActivity.bannerID
                                        loadAd(AdRequest.Builder().build())
                                        this.adListener = object : AdListener() {

                                            override fun onAdClicked() {
                                                // Code to be executed when the user clicks on an ad.
                                            }

                                            override fun onAdClosed() {
                                                // Code to be executed when the user is about to return
                                            }

                                            override fun onAdFailedToLoad(adError: LoadAdError) {
                                               // Handle the failure by logging, altering the UI, and so on.
                                            }

                                            override fun onAdImpression() {
                                                // Code to be executed when an impression is recorded
                                            }

                                            override fun onAdLoaded() {
                                                Log.d(TAG, "onAdLoaded")
                                            }

                                            override fun onAdOpened() {
                                                // Code to be executed when an ad opens an overlay that
                                            }
                                        }

                                    }
                                }
                            )
                        }
                        if (!bottomBarDisabled && isBottomNavVisible(currentRoute)) {
                            AppBottomNavigation(navController)
                        }
                    }
                ) { innerPadding ->
                    AppNavigation(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding),
                        startDestination = Destination.Home,
                        bottomBarDisabled = bottomBarDisabled
                    )
                }
            }
        }
    }
}