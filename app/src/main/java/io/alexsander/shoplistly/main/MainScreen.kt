/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.alexsander.shoplistly.main.categories.CategoriesFloatingActionButton
import io.alexsander.shoplistly.main.categories.CategoriesScreen
import io.alexsander.shoplistly.main.categories.CategoriesTopBar
import io.alexsander.shoplistly.main.lists.HomeFloatingActionButton
import io.alexsander.shoplistly.main.lists.HomeScreen
import io.alexsander.shoplistly.main.lists.HomeTopBar
import io.alexsander.shoplistly.main.settings.SettingsScreen
import io.alexsander.shoplistly.main.settings.SettingsTopBar
import io.alexsander.shoplistly.navigation.AddCategoryRoute
import io.alexsander.shoplistly.navigation.CategoriesRoute
import io.alexsander.shoplistly.navigation.HomeRoute
import io.alexsander.shoplistly.navigation.ListDetailsRoute
import io.alexsander.shoplistly.navigation.NewListRoute
import io.alexsander.shoplistly.navigation.SettingsRoute
import io.alexsander.shoplistly.navigation.item.BottomNavItem
import io.alexsander.shoplistly.navigation.item.NavigationBarItem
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

    // Estados observáveis da MESMA instância que o MainActivity usa
    val isPremium by premiumViewModel.isPremium.collectAsState()
    val isAdLoaded by adViewModel.isAdLoaded.collectAsState()
    val showBannerAd by adViewModel.showBannerAd.collectAsState()

    var isSortedAlphabetically by remember { mutableStateOf(true) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.hierarchy?.firstOrNull()

    var selectedItem by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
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
                        onSortToggle = { isSortedAlphabetically = !isSortedAlphabetically },
                        modifier = modifier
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
            NavigationBar(
                modifier = Modifier,
                containerColor = NavigationBarDefaults.containerColor,
                windowInsets = NavigationBarDefaults.windowInsets,
                content = {
                    BottomNavItem.items.forEachIndexed { index, item ->
                        if (index == 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        NavigationBarItem(
                            item = item,
                            selected = selectedItem == index,
                            onClick = {
                                selectedItem = index
                                navController.navigate(item.route)
                            },
                            label = {
                                if (selectedItem == index) {
                                    Text(
                                        text = stringResource(item.titleRes),
                                        style = TextStyle(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 14.sp
                                        )
                                    )
                                }

                            },
                        )

                        if (index == BottomNavItem.items.size - 1) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                    }

                }
            )
        },
        floatingActionButton = {
            when {
                currentRoute?.hasRoute(HomeRoute::class) == true -> {
                    HomeFloatingActionButton(
                        isPremium = isPremium,
                        isAdLoaded = isAdLoaded,
                        onNavigateToNewList = {
                            rootNavController.navigate(NewListRoute)
                        }
                    )
                }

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
