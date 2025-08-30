package io.alexsander.shoplistly.navigation

import androidx.compose.runtime.saveable.Saver
import androidx.navigation3.runtime.NavKey
import io.alexsander.shoplistly.R
import kotlinx.serialization.Serializable

val bottomBarItems = listOf(
    BottomBarScreen.Home,
    BottomBarScreen.Categories,
    BottomBarScreen.Settings
)

@Serializable
sealed class BottomBarScreen(
    val title: Int,
    val icon: Int
) : NavKey {
    @Serializable
    data object Home: BottomBarScreen(
        title = R.string.home,
        icon = R.drawable.ic_home
    )

    @Serializable
    data object Categories: BottomBarScreen(
        title = R.string.categories,
        icon = R.drawable.ic_category)

    @Serializable
    data object Settings: BottomBarScreen(
        title = R.string.settings,
        icon = R.drawable.ic_settings,
    )
}

val BottomBarScreenSaver = Saver<BottomBarScreen, String>(
    save = { it::class.simpleName ?: "Unknown" },
    restore = {
        when (it) {
            BottomBarScreen.Home::class.simpleName -> BottomBarScreen.Home
            BottomBarScreen.Categories::class.simpleName -> BottomBarScreen.Categories
            BottomBarScreen.Settings::class.simpleName -> BottomBarScreen.Settings
            else -> BottomBarScreen.Home
        }
    }
)