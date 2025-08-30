/*
 * Copyright (c) 2025. Created by Alexsander at 8/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 *//*


package io.alexsander.shoplistly.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.alexsander.shoplistly.ui.screens.AddCategoryScreen
import io.alexsander.shoplistly.ui.screens.CategoriesScreen
import io.alexsander.shoplistly.ui.screens.CurrencySelectionScreen
import io.alexsander.shoplistly.ui.screens.HomeScreen
import io.alexsander.shoplistly.ui.screens.ItemEditorScreen
import io.alexsander.shoplistly.ui.screens.LanguageSelectionScreen
import io.alexsander.shoplistly.ui.screens.ListDetailsScreen
import io.alexsander.shoplistly.ui.screens.NewListScreen
import io.alexsander.shoplistly.ui.screens.SelectCategoryScreen
import io.alexsander.shoplistly.ui.screens.SettingsScreen
import io.alexsander.shoplistly.ui.screens.ThemeScreen
import io.alexsander.shoplistly.ui.screens.UnitSelectionScreen
import io.alexsander.shoplistly.viewmodel.PremiumViewModel

@ExperimentalMaterial3Api
@ExperimentalLayoutApi
@ExperimentalFoundationApi
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination = Destination.Settings,
    isAdLoaded: Boolean = false,
    isPremium: Boolean = false,
    premiumViewModel: PremiumViewModel,
) {
    NavHost(
        navController = navController,
        startDestination = Destination.Settings,
    ) {
        composable<Destination.Home> {
            HomeScreen(
                modifier = modifier,
                viewModel = hiltViewModel(),
                navController = navController,
                shoppingListViewModel = hiltViewModel(),
                isAdLoaded = isAdLoaded,
                isPremium = isPremium,
                premiumViewModel = premiumViewModel,
                navigateToNewList = { navController.navigate(Destination.NewList) },
            )
        }

        composable<Destination.Categories> {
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
            )
        }

        composable<Destination.Settings> {
            SettingsScreen(
                modifier = modifier,
                navController = navController,
            )
        }

        composable<Destination.NewList> {
            NewListScreen(navController = navController)
        }

        composable<Destination.ListDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Destination.ListDetails>()
            ListDetailsScreen(
                listId = args.listId,
                navController = navController,
                isAdLoaded = isAdLoaded,
            )
        }

        composable<Destination.AddItem> { backStackEntry ->
            val args = backStackEntry.toRoute<Destination.AddItem>()
            ItemEditorScreen(
                listId = args.listId,
                navController = navController,
            )
        }

        composable<Destination.SelectCategory> { backStackEntry ->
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

        composable<Destination.AddCategory> {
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

        composable<Destination.EditCategory> { backStackEntry ->
            val args = backStackEntry.toRoute<Destination.EditCategory>()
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

        composable<Destination.ThemeSelectionScreen> {
            ThemeScreen(
                navController = navController,
            )
        }

        composable<Destination.LanguageSelectionScreen> {
            LanguageSelectionScreen(
                navController = navController,
            )
        }

        composable<Destination.CurrencySelectionScreen> {
            CurrencySelectionScreen(
                navController = navController,
            )
        }

        composable<Destination.UnitSelectionScreen> {
            UnitSelectionScreen(
                navController = navController,
            )
        }


    }
}*/
