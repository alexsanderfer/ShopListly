package io.alexsander.shoplistly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.navigation.NewList
import io.alexsander.shoplistly.ui.components.AddCategoryChip
import io.alexsander.shoplistly.ui.components.AddItemBottomSheetModal
import io.alexsander.shoplistly.ui.components.ItemCard
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel
import kotlinx.coroutines.launch

@ExperimentalFoundationApi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: ShoppingViewModel,
    shoppingListViewModel: ShoppingListViewModel,
    navController: NavController
) {
    val items by viewModel.filteredItems.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()

    val categoriesFromDb by viewModel.categories.collectAsState(initial = emptyList())

    var isItemModalOpen by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ShoppingItem?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var isSearchItemOpen by remember { mutableStateOf(false) }
    var isEditItemOpen by remember { mutableStateOf(false) }
    var isAddItemOpen by remember { mutableStateOf(false) }

    var isCategoryModalOpen by remember { mutableStateOf(false) }

    // --- NOVO: Estado para categoria selecionada (filtro) ---
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    // --- Extrai categorias únicas, tratando vazios ---
    val categories = categoriesFromDb.map { it.name }

    // --- Filtra os itens pela categoria selecionada (se alguma) ---
    val filteredItemsByCategory = if (selectedCategory == null) {
        items
    } else {
        items.filter { (item, category) ->
            val categoryName = category?.name ?: "Sem categoria"
            categoryName == selectedCategory
        }
    }

    // --- Lista de itens filtrados pela categoria ---
    val groupedItems = remember(filteredItemsByCategory) {
        viewModel.groupItemsByCategory(filteredItemsByCategory)
    }


    Scaffold(
        modifier = Modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(NewList)
            }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add item",
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "New List",
                    )
                }
            }


        },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Shopping List") },
                actions = {
                    IconButton(onClick = {
                        isSearchItemOpen = true
                        coroutineScope.launch {
                            sheetState.show()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                        )
                    }
                    IconButton(onClick = { /* TODO: Info action */ }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { /* TODO: Menu action */ }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                        )
                    }
                },

            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            // --- Chips para filtrar categorias ---
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // Chip "Todas"
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All categories") },
                        shape = MaterialTheme.shapes.extraLarge,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.combinedClickable(
                            onClick = { selectedCategory = null },
                            onLongClick = { isCategoryModalOpen = true },
                            onLongClickLabel = "Long click to add a new category"
                        )
                    )
                }


                items(categories) { category ->
                    var showDropdown by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .wrapContentSize(Alignment.TopStart)
                    ) {
                        FilterChip(
                            selected = selectedCategory == category,
                            shape = MaterialTheme.shapes.extraLarge,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            onClick = {
                                selectedCategory =
                                    if (selectedCategory == category) null else category
                            },
                            label = { Text(category) },
                            modifier = Modifier
                                .combinedClickable(
                                    onClick = {
                                        selectedCategory =
                                            if (selectedCategory == category) null else category
                                    },
                                    onLongClick = {
                                        showDropdown = true
                                    },
                                    onLongClickLabel = "Long click to edit/delete"
                                )
                        )

                        // Menu de contexto para editar/apagar
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Editar") },
                                onClick = {
                                    showDropdown = false
                                    // Chame sua função para editar a categoria aqui
                                    // Exemplo: onEditCategory(category)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Apagar") },
                                onClick = {
                                    showDropdown = false
                                    // Chame sua função para apagar a categoria aqui
                                    // Exemplo: onDeleteCategory(category)
                                }
                            )
                        }
                    }
                }

                // Chip para adicionar nova categoria
                item {
                    AddCategoryChip { name, color ->
                        viewModel.addCategory(name, color)
                    }
                }
            }


            Spacer(modifier = Modifier.height(8.dp))

            ShoppingListScreen(
                viewModel = shoppingListViewModel,
                navController = navController
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                groupedItems.forEach { (categoryName, itemsInCategory) ->
                    // Adiciona o cabeçalho da categoria
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            // Mostra um círculo com a cor da categoria
                            categories.let { colorHex ->
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        //.background(Color(colorHex.toColorInt()))
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline,
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            Text(
                                text = categoryName ?: "No categories",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        HorizontalDivider(
                            Modifier,
                            DividerDefaults.Thickness,
                            DividerDefaults.color
                        )
                    }


                    // Adiciona os itens desta categoria
                    items(itemsInCategory, key = { (item, _) -> item.id }) { (item, category) ->
                        Spacer(modifier = Modifier.height(8.dp))
                        ItemCard(
                            item = item,
                            onCheckedChange = { viewModel.toggleItem(item) },
                            onDelete = { viewModel.deleteItem(item) },
                            category = category,
                            onEdit = {
                                itemToEdit = item
                                isItemModalOpen = true
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }


        if (isItemModalOpen) {
            AddItemBottomSheetModal(
                initialItem = itemToEdit,
                onSaveItem = { name, quantity, categoryId, categoryColor, price, notes, storeName, imageUri ->
                    val updatedItem = itemToEdit?.copy(
                        name = name,
                        quantity = quantity,
                        categoryId = categoryId,
                        estimatedPrice = price,
                        notes = notes.toString(),
                        storeName = storeName.toString(),
                        imageUri = imageUri
                    ) ?: ShoppingItem(
                        name = name,
                        quantity = quantity,
                        categoryId = categoryId,
                        estimatedPrice = price,
                        notes = notes.toString(),
                        storeName = storeName.toString(),
                        imageUri = imageUri,
                        listId = 0,
                    )

                    if (itemToEdit != null) {
                        viewModel.updateItem(updatedItem)
                    } else {
                        viewModel.addItem(updatedItem)
                    }

                    isItemModalOpen = false
                    itemToEdit = null
                },

                categories = categoriesFromDb,

                onDismiss = {
                    isItemModalOpen = false
                    itemToEdit = null
                }
            )
        }

        if (isSearchItemOpen) {
            ModalBottomSheet(
                onDismissRequest = {
                    coroutineScope.launch { sheetState.hide() }.invokeOnCompletion {
                        isSearchItemOpen = false
                    }
                },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Search", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Type to search...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        if (isCategoryModalOpen) {
            ModalBottomSheet(
                onDismissRequest = {
                    coroutineScope.launch { sheetState.hide() }.invokeOnCompletion {
                        isCategoryModalOpen = false
                    }
                },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Add a new Category", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                }


            }
        }
    }
}
