/*
 * Copyright (c) 2025. Created by Alexsander at 10/1. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation.NavHostController
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.alexsander.shoplistly.navigation.BottomBarScreen
import io.alexsander.shoplistly.navigation.BottomBarScreenSaver
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.navigation.bottomBarItems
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
import io.alexsander.shoplistly.utils.AdViewModel
import io.alexsander.shoplistly.viewmodel.PremiumViewModel

@ExperimentalLayoutApi
@ExperimentalFoundationApi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NestedGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: BottomBarScreen = BottomBarScreen.Home,
    isAdLoaded: Boolean = false,
    isPremium: Boolean = false,
    premiumViewModel: PremiumViewModel = hiltViewModel(),
    adViewModel: AdViewModel = hiltViewModel()
) {
    val backStack = rememberNavBackStack<Destination>(Destination.Home)

    var currentBottomBarScreen: BottomBarScreen by rememberSaveable(
        stateSaver = BottomBarScreenSaver
    ) { mutableStateOf(BottomBarScreen.Home) }

    var showBottomBar by rememberSaveable { mutableStateOf(true) }

    // Efeito para sincronizar a bottom bar com o backstack
    LaunchedEffect(backStack.lastOrNull()) {
        val currentDestination = backStack.lastOrNull()

        // Atualizar a bottom bar selecionada
        when (currentDestination) {
            is Destination.Home -> currentBottomBarScreen = BottomBarScreen.Home
            is Destination.Categories -> currentBottomBarScreen = BottomBarScreen.Categories
            is Destination.Settings -> currentBottomBarScreen = BottomBarScreen.Settings
            else -> { /* Manter o atual */
            }
        }

        // Controlar visibilidade da bottom bar
        showBottomBar = when (currentDestination) {
            is Destination.Home,
            is Destination.Categories,
            is Destination.Settings -> true

            else -> false // Esconder para outras telas
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomBarItems.forEach { destination ->
                        NavigationBarItem(
                            selected = currentBottomBarScreen == destination,
                            icon = {
                                Icon(
                                    painter = painterResource(destination.icon),
                                    contentDescription = "${destination.title} icon"
                                )
                            },
                            onClick = {
                                currentBottomBarScreen = destination
                                val targetDestination = when (destination) {
                                    BottomBarScreen.Home -> Destination.Home
                                    BottomBarScreen.Categories -> Destination.Categories
                                    BottomBarScreen.Settings -> Destination.Settings
                                }

                                // Limpar backstack se já houver items da bottom bar
                                if (backStack.lastOrNull() in listOf(
                                        Destination.Home,
                                        Destination.Categories,
                                        Destination.Settings
                                    )
                                ) {
                                    backStack.removeAt(backStack.lastIndex)
                                }
                                backStack.add(targetDestination)
                            },
                            label = { Text(stringResource(destination.title)) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (currentBottomBarScreen == BottomBarScreen.Home && showBottomBar) {
                FloatingActionButton(
                    onClick = { backStack.add(Destination.NewList) },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New List")
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            entryDecorators = listOf(
                rememberSavedStateNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                // Telas principais com bottom bar
                entry<Destination.Home> {
                    HomeScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = hiltViewModel(),
                        navController = navController,
                        shoppingListViewModel = hiltViewModel(),
                        isAdLoaded = isAdLoaded,
                        isPremium = isPremium,
                        premiumViewModel = premiumViewModel,
                        navigateToNewList = { backStack.add(Destination.NewList) },
                        onNavigateToListDetails = { listId ->
                            backStack.add(Destination.ListDetails(listId))
                        }
                    )
                }
                entry<Destination.Categories> {
                    CategoriesScreen(
                        modifier = Modifier.padding(innerPadding),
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
                entry<Destination.Settings> {
                    SettingsScreen(
                        modifier = Modifier.padding(innerPadding),
                        navController = navController,
                    )
                }

                // Telas SEM bottom bar
                entry<Destination.NewList> {
                    NewListScreen(
                        navController = navController,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<Destination.ListDetails> {
                    val args = it as Destination.ListDetails
                    ListDetailsScreen(
                        listId = args.listId,
                        navController = navController,
                        isAdLoaded = isAdLoaded,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.AddItem> {
                    val args = it as Destination.AddItem
                    ItemEditorScreen(
                        listId = args.listId,
                        navController = navController,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.SelectCategory> {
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
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.AddCategory> {
                    AddCategoryScreen(
                        navController = navController,
                        onCategoryAdded = { categoryName ->
                            navController.previousBackStackEntry?.savedStateHandle?.set(
                                "selected_category",
                                categoryName
                            )
                            backStack.removeLastOrNull() // Usar backStack em vez de popBackStack
                        },
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.EditCategory> {
                    val args = it as Destination.EditCategory
                    AddCategoryScreen(
                        navController = navController,
                        categoryId = args.categoryId,
                        onCategoryAdded = { categoryName ->
                            navController.previousBackStackEntry?.savedStateHandle?.set(
                                "selected_category",
                                categoryName
                            )
                            backStack.removeLastOrNull()
                        },
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.ThemeSelectionScreen> {
                    ThemeScreen(
                        navController = navController,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.LanguageSelectionScreen> {
                    LanguageSelectionScreen(
                        navController = navController,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.CurrencySelectionScreen> {
                    CurrencySelectionScreen(
                        navController = navController,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                entry<Destination.UnitSelectionScreen> {
                    UnitSelectionScreen(
                        navController = navController,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
            }
        )
    }
}