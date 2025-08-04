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
import io.alexsander.shoplistly.ui.screens.ItemEditorScreen
import io.alexsander.shoplistly.ui.screens.HomeScreen
import io.alexsander.shoplistly.ui.screens.ListDetailsScreen
import io.alexsander.shoplistly.ui.screens.NewListScreen

@ExperimentalMaterial3Api
@ExperimentalLayoutApi
@ExperimentalFoundationApi
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination = Home
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<Home> {
            HomeScreen(
                viewModel = hiltViewModel(),
                navController = navController,
                shoppingListViewModel = hiltViewModel()
            )
        }

        composable<NewList> {
            NewListScreen(navController = navController)
        }

        composable<ListDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<ListDetails>()
            ListDetailsScreen(
                listId = args.listId,
                navController = navController
            )
        }


        composable<AddItem> {
            val args = it.toRoute<AddItem>()
            ItemEditorScreen(
                listId = args.listId,
                navController = navController
            )
        }
    }
}
