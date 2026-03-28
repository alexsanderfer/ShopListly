/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import android.app.Activity
import android.content.Context

object AdUtils {
    fun preload(
        context: Context,
        onAdLoaded: ((Any?) -> Unit)? = null,
        onAdFailedToLoad: ((String) -> Unit)? = null
    ) {
        // Ads are disabled
    }

    fun showIfAvailable(activity: Activity, onDismiss: () -> Unit = {}) {
        // Ads are disabled, just call onDismiss
        onDismiss()
    }

    fun isInterstitialLoaded(): Boolean {
        return false
    }
}