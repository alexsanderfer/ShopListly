/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import io.alexsander.shoplistly.main.categories.CategoriesFloatingActionButton
import io.alexsander.shoplistly.main.categories.CategoriesScreen
import io.alexsander.shoplistly.main.categories.CategoriesTopBar
import io.alexsander.shoplistly.main.lists.HomeFloatingActionButton
import io.alexsander.shoplistly.main.lists.HomeScreen
import io.alexsander.shoplistly.main.settings.SettingsScreen
import io.alexsander.shoplistly.main.settings.SettingsTopBar
import io.alexsander.shoplistly.navigation.AddCategoryRoute
import io.alexsander.shoplistly.navigation.CategoriesRoute
import io.alexsander.shoplistly.navigation.HomeRoute
import io.alexsander.shoplistly.navigation.ListDetailsRoute
import io.alexsander.shoplistly.navigation.NewListRoute
import io.alexsander.shoplistly.navigation.SettingsRoute
import io.alexsander.shoplistly.navigation.item.AppNavigationBarItem
import io.alexsander.shoplistly.navigation.item.BottomNavItem
import io.alexsander.shoplistly.utils.AdViewModel
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel

@ExperimentalMaterial3Api
@ExperimentalFoundationApi
@Composable
fun MainScreen(
    rootNavController: NavHostController,
    premiumViewModel: PremiumViewModel,
    adViewModel: AdViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    // Observables
    val isPremium by premiumViewModel.isPremium.collectAsState()
    val isAdLoaded by adViewModel.isAdLoaded.collectAsState()
    
    var isSortedAlphabetically by remember { mutableStateOf(true) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Handle Back Press: If not on Home, go back to Home first.
    val isNotOnHome = currentDestination?.hasRoute(HomeRoute::class) == false
    BackHandler(enabled = isNotOnHome) {
        navController.navigate(HomeRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            when {
                currentDestination?.hierarchy?.any { it.hasRoute(HomeRoute::class) } == true -> {
                    HomeTopBar()
                }
                currentDestination?.hierarchy?.any { it.hasRoute(CategoriesRoute::class) } == true -> {
                    CategoriesTopBar(
                        isPremium = isPremium,
                        premiumViewModel = premiumViewModel,
                        isSortedAlphabetically = isSortedAlphabetically,
                        onSortToggle = { isSortedAlphabetically = !isSortedAlphabetically },
                        modifier = modifier
                    )
                }
                currentDestination?.hierarchy?.any { it.hasRoute(SettingsRoute::class) } == true -> {
                    SettingsTopBar(
                        isPremium = isPremium,
                        premiumViewModel = premiumViewModel
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                BottomNavItem.items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
                    
                    AppNavigationBarItem(
                        item = item,
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            when {
                currentDestination?.hierarchy?.any { it.hasRoute(HomeRoute::class) } == true -> {
                    HomeFloatingActionButton(
                        isPremium = isPremium,
                        isAdLoaded = isAdLoaded,
                        onNavigateToNewList = {
                            rootNavController.navigate(NewListRoute)
                        }
                    )
                }
                currentDestination?.hierarchy?.any { it.hasRoute(CategoriesRoute::class) } == true -> {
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
                val shoppingViewModel: ShoppingViewModel = hiltViewModel()
                val shoppingListViewModel: ShoppingListViewModel = hiltViewModel()

                HomeScreen(
                    viewModel = shoppingViewModel,
                    shoppingListViewModel = shoppingListViewModel,
                    isAdLoaded = isAdLoaded,
                    isPremium = isPremium,
                    premiumViewModel = premiumViewModel,
                    onNavigateToNewList = { rootNavController.navigate(NewListRoute) },
                    onNavigateToListDetails = { listId -> rootNavController.navigate(ListDetailsRoute(listId)) },
                    topBar = {},
                    floatingActionButton = {}
                )
            }

            composable<CategoriesRoute> {
                CategoriesScreen(
                    navController = rootNavController,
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
                    navController = rootNavController
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    modifier: Modifier = Modifier
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                stringResource(R.string.my_lists),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = modifier
    )
}
