package io.alexsander.shoplistly.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation.NavHostController
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.ui.screens.HomeScreen
import io.alexsander.shoplistly.ui.screens.NewListScreen
import io.alexsander.shoplistly.viewmodel.PremiumViewModel

@ExperimentalLayoutApi
@ExperimentalFoundationApi
@Composable
fun RootGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination = Destination.Settings,
    isAdLoaded: Boolean = false,
    isPremium: Boolean = false,
    premiumViewModel: PremiumViewModel,
) {
    val backStack = rememberNavBackStack<Destination>(Destination.Home)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSavedStateNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Destination.Home> {
                HomeScreen(
                    modifier = modifier,
                    viewModel = hiltViewModel(),
                    navController = navController,
                    shoppingListViewModel = hiltViewModel(),
                    isAdLoaded = isAdLoaded,
                    isPremium = isPremium,
                    premiumViewModel = premiumViewModel,
                    navigateToNewList = { backStack.add(Destination.NewList) }
                )
            }
            entry<Destination.Settings> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(onClick = { backStack.removeLastOrNull() }) {
                        Text(text = "Navigate Back")
                    }
                }
            }
            entry<Destination.NewList> {
                NewListScreen(
                    navController = navController,
                    onBack = { backStack.removeLastOrNull() },
                )
            }

        }
    )
}