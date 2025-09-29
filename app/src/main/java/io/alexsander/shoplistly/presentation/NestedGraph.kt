package io.alexsander.shoplistly.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation.NavHostController
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.navigation.BottomBarScreen
import io.alexsander.shoplistly.navigation.bottomBarItems
import io.alexsander.shoplistly.navigation.BottomBarScreenSaver
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.ui.screens.CategoriesScreen
import io.alexsander.shoplistly.ui.screens.HomeScreen
import io.alexsander.shoplistly.ui.screens.NewListScreen
import io.alexsander.shoplistly.ui.screens.SettingsScreen
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import kotlinx.coroutines.delay

@ExperimentalLayoutApi
@ExperimentalFoundationApi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NestedGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: Destination = Destination.Settings,
    isAdLoaded: Boolean = false,
    isPremium: Boolean = false,
    premiumViewModel: PremiumViewModel,
    onNavigateToNewList: () -> Unit = {}
) {
    val backStack = rememberNavBackStack<BottomBarScreen>(BottomBarScreen.Home)

    var currentBottomBarScreen: BottomBarScreen by rememberSaveable(
        stateSaver = BottomBarScreenSaver
    ) { mutableStateOf(BottomBarScreen.Home) }

    val stateHolder = rememberSaveableStateHolder()

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomBarItems.forEach { destination ->
                    NavigationBarItem(
                        selected = currentBottomBarScreen == destination,
                        icon = {
                            Icon(
                                painter = painterResource(destination.icon),
                                contentDescription = "$destination icon"
                            )
                        },
                        onClick = {
                            if (backStack.lastOrNull() != destination) {
                                if (backStack.lastOrNull() in bottomBarItems) {
                                    backStack.removeAt(backStack.lastIndex)
                                }
                                backStack.add(destination)
                                currentBottomBarScreen = destination
                            }
                        },
                        label = {
                            Text(
                                stringResource(destination.title)
                            )
                        }
                    )
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSavedStateNavEntryDecorator(),
//                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<BottomBarScreen.Home> {
                    HomeScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = hiltViewModel(),
                        navController = navController,
                        shoppingListViewModel = hiltViewModel(),
                        isAdLoaded = isAdLoaded,
                        isPremium = isPremium,
                        premiumViewModel = premiumViewModel,
                        navigateToNewList = { backStack.add(Destination.NewList) },
                        onNavigateToNewList = { backStack.add(Destination.NewList) }
                    )
                }
                entry<BottomBarScreen.Categories> {
                    stateHolder.SaveableStateProvider(key = it.title) {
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
                }
                entry<BottomBarScreen.Settings> {
                    SettingsScreen(
                        modifier = modifier,
                        navController = navController,
                    )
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
}