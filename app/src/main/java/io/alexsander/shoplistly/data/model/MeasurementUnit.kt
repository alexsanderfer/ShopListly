/*
 * Copyright (c) 2025. Created by Alexsander at 8/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.data.model

// Extensões para o enum MeasurementUnit
fun MeasurementUnit.getDisplayName(): String {
    return when (this) {
        MeasurementUnit.UNIT -> "Unidades"
        MeasurementUnit.KILOGRAM -> "Quilogramas (kg)"
        MeasurementUnit.GRAM -> "Gramas (g)"
        MeasurementUnit.LITER -> "Litros (L)"
        MeasurementUnit.MILLILITER -> "Mililitros (ml)"
        MeasurementUnit.OUNCE -> "Onças (oz)"
        MeasurementUnit.POUND -> "Libras (lb)"
    }
}

fun MeasurementUnit.getAbbreviation(): String {
    return when (this) {
        MeasurementUnit.UNIT -> "un"
        MeasurementUnit.KILOGRAM -> "kg"
        MeasurementUnit.GRAM -> "g"
        MeasurementUnit.LITER -> "L"
        MeasurementUnit.MILLILITER -> "ml"
        MeasurementUnit.OUNCE -> "oz"
        MeasurementUnit.POUND -> "lb"
    }
}