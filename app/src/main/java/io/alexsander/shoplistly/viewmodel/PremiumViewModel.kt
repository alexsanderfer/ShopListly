/*
 * Copyright (c) 2025. Created by Alexsander at 10/10. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.viewmodel

import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class PremiumViewModel @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    companion object {
        private const val PREMIUM_KEY = "is_premium_user"
        private const val TAG = "PremiumViewModel"
    }

    private val _isPremium = MutableStateFlow(checkPremiumStatus())
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    init {
        Log.d(TAG, "PremiumViewModel initialized - isPremium: ${_isPremium.value}")
    }

    private fun checkPremiumStatus(): Boolean {
        val status = sharedPreferences.getBoolean(PREMIUM_KEY, false)
        Log.d(TAG, "Checking premium status from SharedPreferences: $status")
        return status
    }

    fun setPremiumStatus(isPremium: Boolean) {
        Log.d(TAG, "Setting premium status to: $isPremium")
        sharedPreferences.edit {
            putBoolean(PREMIUM_KEY, isPremium)
            apply()
        }
        _isPremium.value = isPremium
        Log.d(TAG, "Premium status updated - new value: ${_isPremium.value}")
    }

    fun purchasePremium() {
        Log.d(TAG, "Purchase premium called")
        // Aqui você implementaria a lógica de compra real
        // Por enquanto, vamos apenas simular a compra
        setPremiumStatus(true)
    }

    fun removePremium() {
        Log.d(TAG, "Remove premium called")
        // Para fins de teste - remover premium
        setPremiumStatus(false)
    }

    fun isPremiumUser(): Boolean {
        return _isPremium.value
    }
}