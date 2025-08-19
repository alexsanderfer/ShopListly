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
import io.alexsander.shoplistly.data.repository.EmojiRepository
import io.alexsander.shoplistly.data.repository.EmojiRepositoryImpl
import io.alexsander.shoplistly.ui.screens.*
import io.alexsander.shoplistly.viewmodel.PremiumViewModel

@ExperimentalMaterial3Api
@ExperimentalLayoutApi
@ExperimentalFoundationApi
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination = Destination.Home,
    isAdLoaded: Boolean = false,
    isPremium: Boolean = false,
    premiumViewModel: PremiumViewModel,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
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



    }
}