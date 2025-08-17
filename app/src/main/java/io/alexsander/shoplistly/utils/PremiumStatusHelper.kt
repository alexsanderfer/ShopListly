package io.alexsander.shoplistly.utils


import android.content.Context
import android.widget.Toast

object PremiumStatusHelper {

    fun showPremiumPurchaseToast(context: Context) {
        Toast.makeText(
            context,
            "🎉 Premium ativado! Anúncios removidos.",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun showPremiumRemovedToast(context: Context) {
        Toast.makeText(
            context,
            "Premium removido. Anúncios voltaram.",
            Toast.LENGTH_SHORT
        ).show()
    }
}