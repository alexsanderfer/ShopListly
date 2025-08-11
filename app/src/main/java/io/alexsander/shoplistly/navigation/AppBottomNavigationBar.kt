package io.alexsander.shoplistly.navigation

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun AppBottomNavigation(navController: NavController, modifier: Modifier = Modifier) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    if (!isBottomNavVisible(currentRoute)) {
        return
    }

    NavigationBar(
        modifier = modifier.navigationBarsPadding(),
    ) {
        val currentDestination = navBackStackEntry?.destination

        bottomNavItems.forEach { screen ->
            val isSelected =
                currentDestination?.hierarchy?.any { it.route == screen.destination::class.qualifiedName } == true
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(screen.destination::class.qualifiedName!!) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = ImageVector.vectorResource(screen.icon),
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = stringResource(id = screen.nameResId),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                        fontSize = 12.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors()
            )
        }
    }
}

fun isBottomNavVisible(currentRoute: String?): Boolean {
    val bottomNavRoutes = listOf(
        Destination.Home::class.qualifiedName,
        Destination.Categories::class.qualifiedName,
        Destination.Settings::class.qualifiedName
    )
    return currentRoute in bottomNavRoutes
}