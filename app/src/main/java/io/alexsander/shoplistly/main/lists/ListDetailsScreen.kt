/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.navigation.AddItemRoute
import io.alexsander.shoplistly.ui.components.EditItemModal
import io.alexsander.shoplistly.ui.components.EditListModal
import io.alexsander.shoplistly.ui.components.ItemCard
import io.alexsander.shoplistly.ui.components.OptionsBottomSheet
import io.alexsander.shoplistly.ui.components.SortCategoriesBottomSheet
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailsScreen(
    listId: Int,
    navController: NavController,
    isPremium: Boolean = false,
    isAdLoaded: Boolean = false,
    viewModel: ShoppingListViewModel = hiltViewModel(),
    onBack: () -> Unit = { navController.navigateUp() }
) {

    // Estados existentes
    val list by viewModel.getListById(listId).collectAsState(initial = null)
    val allItems by viewModel.getItemsForList(listId).collectAsState(initial = emptyList())
    val categories by viewModel.categories.collectAsState()

    val progress = calculateListProgress(allItems)
    val completedCount = allItems.count { it.isChecked }
    var showCompletedItems by remember { mutableStateOf(true) }

    // Novos estados para os modais e opções
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showSortOptions by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showPrices by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ShoppingItem?>(null) }
    var currentSortOption by remember { mutableStateOf("Categories") }
    var showEditListModal by remember { mutableStateOf(false) }
    var showEditItemModal by remember { mutableStateOf(false) }

    val filteredItems = remember(allItems, searchQuery) {
        if (searchQuery.isBlank()) {
            allItems
        } else {
            allItems.filter { item ->
                item.name.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val completedItems = remember(allItems) {
        allItems.filter { it.isChecked }
    }

    // Calcula o padding do FAB baseado no estado dos ads
    val fabBottomPadding = when {
        isPremium -> 0.dp // Sem ads, sem padding extra
        isAdLoaded -> 60.dp // Com ads carregados, precisa de espaço para o banner
        else -> 0.dp // Sem ads carregados ainda, sem padding extra
    }

    Scaffold(
        topBar = {
            if (showSearchBar) {
                SearchAppBar(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onCloseSearch = { showSearchBar = false }
                )
            } else {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            list?.name ?: "List Details",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                showEditListModal = true
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_edit_2),
                                contentDescription = "More options",
                            )
                        }

                        IconButton(
                            onClick = { showOptionsMenu = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_more_2),
                                contentDescription = "More options",
                                modifier = Modifier.rotate(90f)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(AddItemRoute(listId)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp
                ),
                modifier = Modifier.padding(bottom = fabBottomPadding)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_item),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // Progress Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Progress Indicator
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )

                Spacer(modifier = Modifier.padding(4.dp))

                // Progress Text
                Text(
                    text = stringResource(R.string.items_completed, completedCount, allItems.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Progress Percentage
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Items List
            if (filteredItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = { navController.navigate(AddItemRoute(listId)) },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Empty list",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.list_items_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.add_new_item_in_list),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    contentPadding = PaddingValues(
                        top = 8.dp,
                        bottom = if (!isPremium && isAdLoaded) 68.dp else 8.dp
                    )
                ) {
                    // Itens não completos
                    items(filteredItems.filter { !it.isChecked }) { item ->
                        val itemCategory = categories.firstOrNull { it.id == item.categoryId }

                        ItemCard(
                            item = item,
                            category = itemCategory,
                            onCheckedChange = { checked ->
                                viewModel.toggleItemChecked(item)
                            },
                            onDelete = {
                                viewModel.deleteItem(item)
                            },
                            onEdit = {
                                showEditItemModal = true
                                itemToEdit = item
                            },
                            showPrice = showPrices
                        )
                    }

                    // Seção de itens completos
                    if (completedItems.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showCompletedItems = !showCompletedItems }
                                    .padding(vertical = 8.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "(${completedItems.size}) ${if (showCompletedItems) "Hide" else "Show"} marked items",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Icon(
                                    imageVector = if (showCompletedItems) Icons.Default.Close else Icons.Default.Add,
                                    contentDescription = if (showCompletedItems) "Hide" else "Show",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(start = 4.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (showCompletedItems) {
                            items(completedItems) { item ->
                                val itemCategory =
                                    categories.firstOrNull { it.id == item.categoryId }

                                ItemCard(
                                    item = item,
                                    category = itemCategory,
                                    onCheckedChange = { checked ->
                                        viewModel.toggleItemChecked(item)
                                    },
                                    onDelete = {
                                        viewModel.deleteItem(item)
                                    },
                                    onEdit = {
                                        showEditItemModal = true
                                        itemToEdit = item
                                    },
                                    showPrice = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ModalBottomSheet para opções principais
    if (showOptionsMenu) {
        OptionsBottomSheet(
            showPrices = showPrices,
            currentSortOption = currentSortOption,
            onShowPricesChange = { showPrices = it },
            onSortOptionSelected = { showSortOptions = true },
            onSearchClick = {
                showOptionsMenu = false
                showSearchBar = true
            },
            onMarkAllClick = {
                showOptionsMenu = false
            },
            onUnmarkAllClick = {
                showOptionsMenu = false
            },
            onDeleteCheckedClick = {
                showOptionsMenu = false
            },
            onDismissRequest = { showOptionsMenu = false }
        )
    }

    // ModalBottomSheet para opções de ordenação
    if (showSortOptions) {
        SortCategoriesBottomSheet(
            currentSortOption = currentSortOption,
            onSortOptionSelected = { newOption ->
                currentSortOption = newOption
            },
            onDismissRequest = { showSortOptions = false }
        )
    }

    if (showEditListModal) {
        var editedName by remember { mutableStateOf(list?.name ?: "") }
        EditListModal(
            currentName = editedName,
            onSave = { newName ->
                viewModel.updateList((list?.copy(name = newName) ?: "") as ShoppingList)
                showEditListModal = false
            },
            onDismissRequest = {
                showEditListModal = false
            }
        )
    }

    if (showEditItemModal && itemToEdit != null) {
        EditItemModal(
            item = itemToEdit!!,
            onRemoveImage = { viewModel.clearImage() },
            onSave = { updatedItem ->
                viewModel.updateItem(updatedItem)
                showEditItemModal = false
            },
            onDismissRequest = {
                showEditItemModal = false
            }
        )
    }
}

private fun calculateListProgress(items: List<ShoppingItem>): Float {
    if (items.isEmpty()) return 0f
    val completed = items.count { it.isChecked }
    return completed.toFloat() / items.size.toFloat()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchAppBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Pesquisar na lista...")
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                }
            )
        },
        navigationIcon = {
            IconButton(onClick = onCloseSearch) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}