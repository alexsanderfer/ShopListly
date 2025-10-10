/*
 * Copyright (c) 2025. Created by Alexsander at 10/10. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.ui.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.navigation.AddCategoryRoute
import io.alexsander.shoplistly.navigation.CategoriesRoute
import io.alexsander.shoplistly.navigation.HomeRoute
import io.alexsander.shoplistly.navigation.ListDetailsRoute
import io.alexsander.shoplistly.navigation.NewListRoute
import io.alexsander.shoplistly.navigation.SettingsRoute
import io.alexsander.shoplistly.ui.screens.CategoriesFloatingActionButton
import io.alexsander.shoplistly.ui.screens.CategoriesScreen
import io.alexsander.shoplistly.ui.screens.CategoriesTopBar
import io.alexsander.shoplistly.ui.screens.HomeFloatingActionButton
import io.alexsander.shoplistly.ui.screens.HomeScreen
import io.alexsander.shoplistly.ui.screens.HomeTopBar
import io.alexsander.shoplistly.ui.screens.SettingsScreen
import io.alexsander.shoplistly.ui.screens.SettingsTopBar
import io.alexsander.shoplistly.utils.AdViewModel
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel

sealed class BottomNavItem(
    val route: Any,
    val titleRes: Int,
    val iconRes: Int
) {
    data object Home : BottomNavItem(
        route = HomeRoute,
        titleRes = R.string.home,
        iconRes = R.drawable.ic_home
    )

    data object Categories : BottomNavItem(
        route = CategoriesRoute,
        titleRes = R.string.categories,
        iconRes = R.drawable.ic_category
    )

    data object Settings : BottomNavItem(
        route = SettingsRoute,
        titleRes = R.string.settings,
        iconRes = R.drawable.ic_settings
    )
}

@ExperimentalMaterial3Api
@ExperimentalFoundationApi
@Composable
fun MainScreen(
    rootNavController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    // ViewModels compartilhados entre todas as telas do MainScreen
    val premiumViewModel: PremiumViewModel = hiltViewModel()
    val adViewModel: AdViewModel = hiltViewModel()

    // Estados observáveis
    val isPremium by premiumViewModel.isPremium.collectAsState()
    val isAdLoaded by adViewModel.isAdLoaded.collectAsState()
    val showBannerAd by adViewModel.showBannerAd.collectAsState()

    var isSortedAlphabetically by remember { mutableStateOf(true) }


    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Categories,
        BottomNavItem.Settings
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.hierarchy?.firstOrNull()

    Scaffold(
        topBar = {
            // Mostra TopBar apenas na Home (adicione outras condições se necessário)
            when {
                currentRoute?.hasRoute(HomeRoute::class) == true -> {
                    HomeTopBar(
                        isPremium = isPremium,
                        premiumViewModel = premiumViewModel,
                    )
                }

                currentRoute?.hasRoute(CategoriesRoute::class) == true -> {
                    CategoriesTopBar(
                        isPremium = isPremium,
                        premiumViewModel = premiumViewModel,
                        isSortedAlphabetically = isSortedAlphabetically,
                        onSortToggle = { isSortedAlphabetically = !isSortedAlphabetically }
                    )
                }

                currentRoute?.hasRoute(SettingsRoute::class) == true -> {
                    SettingsTopBar(
                        isPremium = isPremium,
                        premiumViewModel = premiumViewModel
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar {
                items.forEach { item ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = stringResource(id = item.titleRes)
                            )
                        },
                        label = { Text(stringResource(id = item.titleRes)) },
                        selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(item.route::class)
                        } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            when {
                // Show floating action button only on Home
                currentRoute?.hasRoute(HomeRoute::class) == true -> {
                    HomeFloatingActionButton(
                        isPremium = isPremium,
                        isAdLoaded = isAdLoaded,
                        onNavigateToNewList = {
                            rootNavController.navigate(NewListRoute)
                        }
                    )
                }
                // Show floating action button only on Categories
                currentRoute?.hasRoute(CategoriesRoute::class) == true -> {
                    CategoriesFloatingActionButton(
                        isPremium = isPremium,
                        isAdLoaded = isAdLoaded,
                        onNavigateToNewList = {
                            rootNavController.navigate(AddCategoryRoute)
                        }
                    )
                }


            }
        },
        modifier = modifier
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<HomeRoute> {
                // ViewModels específicos da tela
                val shoppingViewModel: ShoppingViewModel = hiltViewModel()
                val shoppingListViewModel: ShoppingListViewModel = hiltViewModel()

                HomeScreen(
                    viewModel = shoppingViewModel,
                    shoppingListViewModel = shoppingListViewModel,
                    isAdLoaded = isAdLoaded,
                    isPremium = isPremium,
                    premiumViewModel = premiumViewModel,
                    onNavigateToNewList = {
                        rootNavController.navigate(NewListRoute)
                    },
                    onNavigateToListDetails = { listId ->
                        rootNavController.navigate(ListDetailsRoute(listId))
                    },
                    topBar = {},
                    floatingActionButton = {}
                )
            }

            composable<CategoriesRoute> {
                CategoriesScreen(
                    navController = navController,
                    onCategorySelected = { selectedCategory ->
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "selected_category",
                            selectedCategory
                        )
                        navController.navigateUp()
                    },
                    isAdLoaded = isAdLoaded,
                    selectedCategory = navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("selected_category") ?: "",
                    isPremium = isPremium,
                    premiumViewModel = premiumViewModel,
                    topBar = {},
                    floatingActionButton = {},
                    isSortedAlphabetically = isSortedAlphabetically,
                    onSortToggle = { isSortedAlphabetically = !isSortedAlphabetically }
                )
            }

            composable<SettingsRoute> {
                SettingsScreen(
                    modifier = Modifier,
                    navController = navController
                )
            }
        }
    }
}