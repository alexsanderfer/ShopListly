/*
 * Copyright (c) 2025. Created by Alexsander at 8/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class Destination: NavKey {
    @Serializable
    object Home : Destination()

    @Serializable
    object Categories : Destination()

    @Serializable
    object Settings : Destination()

    @Serializable
    object NewList : Destination()

    @Serializable
    object SelectCategory : Destination()

    @Serializable
    object AddCategory : Destination()

    @Serializable
    data class EditCategory(val categoryId: Int) : Destination()

    @Serializable
    object ThemeSelectionScreen : Destination()

    @Serializable
    object LanguageSelectionScreen : Destination()

    @Serializable
    object CurrencySelectionScreen : Destination()

    @Serializable
    object UnitSelectionScreen : Destination()

    @Serializable
    data class ListDetails(val listId: Int, val itemId: List<Int>? = null) : Destination()

    @Serializable
    data class AddItem(val listId: Int) : Destination()
}