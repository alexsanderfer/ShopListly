/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.navigation.navhost

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.alexsander.shoplistly.main.MainScreen
import io.alexsander.shoplistly.main.categories.AddCategoryScreen
import io.alexsander.shoplistly.main.categories.SelectCategoryScreen
import io.alexsander.shoplistly.main.lists.ListDetailsScreen
import io.alexsander.shoplistly.main.lists.NewListScreen
import io.alexsander.shoplistly.main.settings.AboutScreen
import io.alexsander.shoplistly.main.settings.CurrencySelectionScreen
import io.alexsander.shoplistly.main.settings.LanguageSelectionScreen
import io.alexsander.shoplistly.main.settings.ThemeScreen
import io.alexsander.shoplistly.navigation.AboutRoute
import io.alexsander.shoplistly.navigation.AddCategoryRoute
import io.alexsander.shoplistly.navigation.AddItemRoute
import io.alexsander.shoplistly.navigation.CurrencySelectionScreenRoute
import io.alexsander.shoplistly.navigation.DefaultCategorySelectionRoute
import io.alexsander.shoplistly.navigation.EditCategoryRoute
import io.alexsander.shoplistly.navigation.HomeRoute
import io.alexsander.shoplistly.navigation.LanguageSelectionScreenRoute
import io.alexsander.shoplistly.navigation.ListDetailsRoute
import io.alexsander.shoplistly.navigation.NewListRoute
import io.alexsander.shoplistly.navigation.NotificationsSettingsRoute
import io.alexsander.shoplistly.navigation.PriceSettingsRoute
import io.alexsander.shoplistly.navigation.SecuritySettingsRoute
import io.alexsander.shoplistly.navigation.SelectCategoryRoute
import io.alexsander.shoplistly.navigation.SortingSettingsRoute
import io.alexsander.shoplistly.navigation.ThemeSelectionScreenRoute
import io.alexsander.shoplistly.navigation.UnitSelectionScreenRoute
import io.alexsander.shoplistly.ui.screens.DefaultCategoryScreen
import io.alexsander.shoplistly.ui.screens.ItemEditorScreen
import io.alexsander.shoplistly.ui.screens.UnitSelectionScreen
import io.alexsander.shoplistly.utils.AdViewModel
import io.alexsander.shoplistly.viewmodel.PremiumViewModel

@ExperimentalMaterial3Api
@ExperimentalLayoutApi
@ExperimentalFoundationApi
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    premiumViewModel: PremiumViewModel,
    adViewModel: AdViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
    ) {

        // MainRoute with screens with navigation bottom bar (wrapped with MainScreen)
        composable<HomeRoute> {
            MainScreen(
                rootNavController = navController,
                premiumViewModel = premiumViewModel,
                adViewModel = adViewModel
            )
        }

        composable<NewListRoute> {
            NewListScreen(navController = navController)
        }

        composable<AddCategoryRoute> {
            AddCategoryScreen(
                navController = navController,
                onCategoryAdded = { categoryName ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "selected_category",
                        categoryName
                    )
                    navController.popBackStack()
                },
            )
        }

        composable<ListDetailsRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<ListDetailsRoute>()
            val isPremium by premiumViewModel.isPremium.collectAsState()
            val isAdLoaded by adViewModel.isAdLoaded.collectAsState()

            ListDetailsScreen(
                listId = args.listId,
                navController = navController,
                isPremium = isPremium,
                isAdLoaded = isAdLoaded
            )
        }

        composable<AddItemRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<AddItemRoute>()
            ItemEditorScreen(
                listId = args.listId,
                navController = navController,
            )
        }

        composable<SelectCategoryRoute> { backStackEntry ->
            SelectCategoryScreen(
                navController = navController,
                onCategorySelected = { selectedCategory ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "selected_category",
                        selectedCategory
                    )
                    navController.navigateUp()
                },
                selectedCategory = navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.get<String>("selected_category") ?: "",
            )
        }

        composable<EditCategoryRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<EditCategoryRoute>()
            AddCategoryScreen(
                navController = navController,
                categoryId = args.categoryId,
                onCategoryAdded = { categoryName ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "selected_category",
                        categoryName
                    )
                    navController.popBackStack()
                },
            )
        }

        composable<ThemeSelectionScreenRoute> {
            ThemeScreen(
                navController = navController,
            )
        }

        composable<LanguageSelectionScreenRoute> {
            LanguageSelectionScreen(
                navController = navController,
            )
        }

        composable<CurrencySelectionScreenRoute> {
            CurrencySelectionScreen(
                navController = navController,
            )
        }

        composable<UnitSelectionScreenRoute> {
            UnitSelectionScreen(
                navController = navController,
            )
        }

        composable<AboutRoute> {
            AboutScreen(navController = navController)
        }

        // Placeholders for missing settings screens
        composable<DefaultCategorySelectionRoute> {
            DefaultCategoryScreen(navController)
        }
        composable<PriceSettingsRoute> {
            PlaceholderSettingsScreen("Price Settings", navController)
        }
        composable<SortingSettingsRoute> {
            PlaceholderSettingsScreen("Sorting Settings", navController)
        }
        composable<NotificationsSettingsRoute> {
            PlaceholderSettingsScreen("Notifications Settings", navController)
        }
        composable<SecuritySettingsRoute> {
            PlaceholderSettingsScreen("Security Settings", navController)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceholderSettingsScreen(title: String, navController: androidx.navigation.NavController) {
    androidx.compose.material3.Scaffold(
        topBar = {
            androidx.compose.material3.CenterAlignedTopAppBar(
                title = { androidx.compose.material3.Text(title) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { navController.popBackStack() }) {
                        androidx.compose.material3.Icon(
                            androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        androidx.compose.foundation.layout.Box(
            modifier = androidx.compose.ui.Modifier.padding(padding).fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            androidx.compose.material3.Text("This feature is coming soon!")
        }
    }
}
