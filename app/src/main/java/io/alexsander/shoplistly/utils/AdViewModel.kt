/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AdViewModel @Inject constructor() : ViewModel() {

    private val _showBannerAd = MutableStateFlow(false)
    val showBannerAd: StateFlow<Boolean> = _showBannerAd.asStateFlow()

    private val _isAdLoaded = MutableStateFlow(false)
    val isAdLoaded: StateFlow<Boolean> = _isAdLoaded.asStateFlow()

    private val _bannerError = MutableStateFlow<String?>(null)
    val bannerError: StateFlow<String?> = _bannerError.asStateFlow()

    fun updatePremiumStatus(isPremium: Boolean) {
        // Ads are permanently disabled
        _showBannerAd.value = false
        _isAdLoaded.value = false
    }

    fun setShowBannerAd(show: Boolean) {
        _showBannerAd.value = false
    }

    fun setAdLoaded(loaded: Boolean) {
        _isAdLoaded.value = false
    }

    fun setBannerError(error: String?) {
        _bannerError.value = error
        _isAdLoaded.value = false
    }
}