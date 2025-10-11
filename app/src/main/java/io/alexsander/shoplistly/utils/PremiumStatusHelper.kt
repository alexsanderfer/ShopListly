/*
 * Copyright (c) 2025. Created by Alexsander at 10/10. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import android.content.Context
import android.widget.Toast

object PremiumStatusHelper {

    fun showPremiumPurchaseToast(context: Context) {
        Toast.makeText(
            context,
            "✅ Compra efetuada com sucesso. Anúncios desativados.",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun showPremiumRemovedToast(context: Context) {
        Toast.makeText(
            context,
            "❌ Premium removido. Anúncios ativados.",
            Toast.LENGTH_SHORT
        ).show()
    }

}