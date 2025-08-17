package io.alexsander.shoplistly.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import androidx.core.content.edit

@HiltViewModel
class PremiumViewModel @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    companion object {
        private const val PREMIUM_KEY = "is_premium_user"
    }

    private val _isPremium = MutableStateFlow(checkPremiumStatus())
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private fun checkPremiumStatus(): Boolean {
        return sharedPreferences.getBoolean(PREMIUM_KEY, false)
    }

    fun setPremiumStatus(isPremium: Boolean) {
        sharedPreferences.edit {
            putBoolean(PREMIUM_KEY, isPremium)
        }
        _isPremium.value = isPremium
    }

    fun purchasePremium() {
        // Aqui você implementaria a lógica de compra
        // Por enquanto, vamos apenas simular a compra
        setPremiumStatus(true)
    }

    fun removePremium() {
        // Para fins de teste - remover premium
        setPremiumStatus(false)
    }
}