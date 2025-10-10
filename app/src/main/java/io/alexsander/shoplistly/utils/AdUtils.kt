/*
 * Copyright (c) 2025. Created by Alexsander at 10/10. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdUtils {
    private var interstitialAd: InterstitialAd? = null
    private const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TAG = "AdUtils"

    fun preload(
        context: Context,
        onAdLoaded: ((InterstitialAd) -> Unit)? = null,
        onAdFailedToLoad: ((String) -> Unit)? = null
    ) {
        Log.d(TAG, "Starting interstitial preload...")
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            context,
            TEST_INTERSTITIAL_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    Log.d(TAG, "Interstitial loaded successfully.")
                    onAdLoaded?.invoke(ad)
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    interstitialAd = null
                    val errorMessage = "Code: ${loadAdError.code}, Message: ${loadAdError.message}"
                    Log.e(TAG, "Failed to load interstitial: $errorMessage")
                    onAdFailedToLoad?.invoke(errorMessage)
                }
            }
        )
    }

    fun showIfAvailable(activity: Activity, onDismiss: () -> Unit = {}) {
        val ad = interstitialAd

        if (ad == null) {
            Log.d(TAG, "No interstitial available to show.")
            onDismiss()
            // Tenta recarregar se não há anúncio disponível
            preload(activity.applicationContext)
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Interstitial dismissed.")
                interstitialAd = null
                onDismiss()
                preload(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                Log.e(TAG, "Failed to show interstitial: ${adError.message}")
                interstitialAd = null
                onDismiss()
                preload(activity.applicationContext)
            }

            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Interstitial showed successfully.")
                interstitialAd = null
            }
        }

        ad.show(activity)
    }

    // Método para verificar status
    fun isInterstitialLoaded(): Boolean {
        return interstitialAd != null
    }
}