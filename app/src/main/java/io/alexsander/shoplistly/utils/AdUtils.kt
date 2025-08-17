package io.alexsander.shoplistly.utils

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import io.alexsander.shoplistly.ui.screens.ShoppingListScreen

object AdUtils {
    fun loadInterstitialAd(
        context: Context,
        onAdLoaded: (InterstitialAd) -> Unit,
        onAdFailedToLoad: (LoadAdError) -> Unit = {}
    ) {
        InterstitialAd.load(
            context,
            ShoppingListScreen.interstitialID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    onAdLoaded(ad)
                    Log.d(ShoppingListScreen.TAG, "Interstitial ad was loaded.")
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    onAdFailedToLoad(adError)
                    Log.d(ShoppingListScreen.TAG, "Interstitial ad failed to load: ${adError.message}")
                }
            }
        )
    }
}
