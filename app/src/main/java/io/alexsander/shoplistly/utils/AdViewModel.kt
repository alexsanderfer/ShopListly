/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import android.util.Log
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AdViewModel @Inject constructor() : ViewModel() {

    companion object {
        private const val TAG = "AdViewModel"
    }

    private val _showBannerAd = MutableStateFlow(true)
    val showBannerAd: StateFlow<Boolean> = _showBannerAd.asStateFlow()

    private val _isAdLoaded = MutableStateFlow(false)
    val isAdLoaded: StateFlow<Boolean> = _isAdLoaded.asStateFlow()

    private val _bannerError = MutableStateFlow<String?>(null)
    val bannerError: StateFlow<String?> = _bannerError.asStateFlow()

    /**
     * Atualiza o status premium e automaticamente controla a exibição dos ads
     * Esta é a função principal que sincroniza o estado dos ads com o status premium
     */
    fun updatePremiumStatus(isPremium: Boolean) {
        Log.d(TAG, "updatePremiumStatus called - isPremium: $isPremium")

        if (isPremium) {
            // Se é premium, esconde os ads imediatamente
            _showBannerAd.value = false
            _isAdLoaded.value = false
            Log.d(TAG, "Premium ativado - ads desativados")
        } else {
            // Se não é premium, mostra os ads
            _showBannerAd.value = true
            Log.d(TAG, "Premium desativado - ads ativados")
        }
    }

    fun setShowBannerAd(show: Boolean) {
        if (_showBannerAd.value != show) {
            _showBannerAd.value = show
            Log.d(TAG, "setShowBannerAd: $show")
        }
    }

    fun setAdLoaded(loaded: Boolean) {
        _isAdLoaded.value = loaded
        if (loaded) {
            _bannerError.value = null
        }
        Log.d(TAG, "setAdLoaded: $loaded")
    }

    fun setBannerError(error: String?) {
        _bannerError.value = error
        _isAdLoaded.value = false
        Log.e(TAG, "Banner error: $error")
    }
}