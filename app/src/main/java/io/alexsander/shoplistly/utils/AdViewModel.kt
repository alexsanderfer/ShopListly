/*
 * Copyright (c) 2025. Created by Alexsander at 10/1. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AdViewModel @Inject constructor() : ViewModel() {
    private val _showBannerAd = mutableStateOf(false)
    val showBannerAd: Boolean get() = _showBannerAd.value

    private val _isAdLoaded = mutableStateOf(false)
    val isAdLoaded: Boolean get() = _isAdLoaded.value

    fun setShowBannerAd(show: Boolean) {
        _showBannerAd.value = show
    }

    fun setAdLoaded(loaded: Boolean) {
        _isAdLoaded.value = loaded
    }
}