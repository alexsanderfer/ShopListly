/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.alexsander.shoplistly.ui.main.MainScreen
import io.alexsander.shoplistly.ui.screens.AddCategoryScreen
import io.alexsander.shoplistly.ui.screens.CurrencySelectionScreen
import io.alexsander.shoplistly.ui.screens.ItemEditorScreen
import io.alexsander.shoplistly.ui.screens.LanguageSelectionScreen
import io.alexsander.shoplistly.ui.screens.ListDetailsScreen
import io.alexsander.shoplistly.ui.screens.NewListScreen
import io.alexsander.shoplistly.ui.screens.SelectCategoryScreen
import io.alexsander.shoplistly.ui.screens.ThemeScreen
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
    }
}