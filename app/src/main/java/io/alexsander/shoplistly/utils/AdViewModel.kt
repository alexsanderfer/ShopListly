/*
 * Copyright (c) 2025. Created by Alexsander at 10/9. All rights reserved.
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

    fun setShowBannerAd(show: Boolean) {
        _showBannerAd.value = show
    }

    fun setAdLoaded(loaded: Boolean) {
        _isAdLoaded.value = loaded
    }
}