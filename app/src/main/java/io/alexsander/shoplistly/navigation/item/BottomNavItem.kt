/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.navigation.item

import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.navigation.CategoriesRoute
import io.alexsander.shoplistly.navigation.HomeRoute
import io.alexsander.shoplistly.navigation.SettingsRoute

sealed class BottomNavItem(
    val route: Any,
    val titleRes: Int,
    val selectIconRes: Int,
    val unselectIconRes: Int,
) {
    data object Home : BottomNavItem(
        route = HomeRoute,
        titleRes = R.string.home,
        selectIconRes = R.drawable.ic_home_fill,
        unselectIconRes = R.drawable.ic_home
    )

    data object Categories : BottomNavItem(
        route = CategoriesRoute,
        titleRes = R.string.categories,
        selectIconRes = R.drawable.ic_category_fill,
        unselectIconRes = R.drawable.ic_category
    )

    data object Settings : BottomNavItem(
        route = SettingsRoute,
        titleRes = R.string.settings,
        selectIconRes = R.drawable.ic_settings_fill,
        unselectIconRes = R.drawable.ic_settings
    )

    companion object {
        val items = listOf(Home, Categories, Settings)
    }

}

