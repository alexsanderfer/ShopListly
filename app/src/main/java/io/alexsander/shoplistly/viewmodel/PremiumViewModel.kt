/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.viewmodel

import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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

    /**
     * Atualiza o status premium e persiste no SharedPreferences
     * Esta função garante que o estado seja atualizado IMEDIATAMENTE
     */
    fun setPremiumStatus(isPremium: Boolean) {
        viewModelScope.launch {
            Log.d(TAG, "setPremiumStatus called - Setting to: $isPremium")

            // Salva no SharedPreferences com commit() para ser síncrono
            sharedPreferences.edit(commit = true) {
                putBoolean(PREMIUM_KEY, isPremium)
            }

            // Atualiza o StateFlow IMEDIATAMENTE
            _isPremium.value = isPremium

            Log.d(TAG, "Premium status updated successfully - Current value: ${_isPremium.value}")
        }
    }

    /**
     * Simula a compra do premium
     */
    fun purchasePremium() {
        Log.d(TAG, "purchasePremium called - Ativando premium")
        setPremiumStatus(true)
    }

    /**
     * Remove o status premium (para testes)
     */
    fun removePremium() {
        Log.d(TAG, "removePremium called - Desativando premium")
        setPremiumStatus(false)
    }

    /**
     * Verifica se o usuário é premium
     */
    fun isPremiumUser(): Boolean {
        val result = _isPremium.value
        Log.d(TAG, "isPremiumUser checked - Result: $result")
        return result
    }
}