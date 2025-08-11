package io.alexsander.shoplistly.navigation

import io.alexsander.shoplistly.R

sealed interface BottomNavDestination {
    val destination: Destination
    val nameResId: Int
    val icon: Int
}

object HomeDestination : BottomNavDestination {
    override val destination: Destination = Destination.Home
    override val nameResId = R.string.home
    override val icon = R.drawable.ic_home
}

object CategoriesDestination : BottomNavDestination {
    override val destination: Destination = Destination.Categories
    override val nameResId = R.string.categories
    override val icon = R.drawable.ic_category
}

object SettingsDestination : BottomNavDestination {
    override val destination: Destination = Destination.Settings
    override val nameResId = R.string.settings
    override val icon = R.drawable.ic_settings
}

val bottomNavItems = listOf(
    HomeDestination,
    CategoriesDestination,
    //SettingsDestination
)