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
import io.alexsander.shoplistly.ui.screens.*

@ExperimentalMaterial3Api
@ExperimentalLayoutApi
@ExperimentalFoundationApi
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination = Destination.Home,
    bottomBarDisabled: Boolean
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
                bottomBarDisabled = bottomBarDisabled
            )
        }

        composable<Destination.Categories> {
            CategoriesScreen(navController = navController)
        }

        composable<Destination.Settings> {
            SettingsScreen(navController = navController)
        }

        composable<Destination.NewList> {
            NewListScreen(navController = navController)
        }

        composable<Destination.ListDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Destination.ListDetails>()
            ListDetailsScreen(
                listId = args.listId,
                navController = navController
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
            // Se você precisar de argumentos, pode acessá-los assim:
            // val args = backStackEntry.toRoute<Destination.SelectCategory>()

            SelectCategoryScreen(
                navController = navController,
                onCategorySelected = { selectedCategory ->
                    // Lógica quando uma categoria é selecionada
                    // Por exemplo, você pode querer navegar de volta com o resultado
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

        composable<Destination.AddCategory> { backStackEntry ->
            AddCategoryScreen(
                navController = navController,
                onCategoryAdded = { categoryName ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        "selected_category",
                        categoryName
                    )
                }
            )
        }

    }
}