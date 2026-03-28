/*
 * Copyright (c) 2025. Created by Alexsander at 10/9. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object CategoriesRoute

@Serializable
object SettingsRoute

@Serializable
object NewListRoute

@Serializable
object SelectCategoryRoute

@Serializable
object AddCategoryRoute

@Serializable
data class EditCategoryRoute(val categoryId: Int)

@Serializable
object ThemeSelectionScreenRoute

@Serializable
object LanguageSelectionScreenRoute

@Serializable
object CurrencySelectionScreenRoute

@Serializable
object UnitSelectionScreenRoute

@Serializable
object DefaultCategorySelectionRoute

@Serializable
object PriceSettingsRoute

@Serializable
object SortingSettingsRoute

@Serializable
object NotificationsSettingsRoute

@Serializable
object SecuritySettingsRoute

@Serializable
object AboutRoute

@Serializable
data class ListDetailsRoute(val listId: Int, val itemId: List<Int>? = null)

@Serializable
data class AddItemRoute(val listId: Int)