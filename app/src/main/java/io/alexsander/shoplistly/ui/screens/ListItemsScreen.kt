package io.alexsander.shoplistly.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import io.alexsander.shoplistly.data.local.ShoppingItemWithCategory
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListItemsScreen(
    listId: Int,
    navController: NavController,
    viewModel: ShoppingListViewModel = hiltViewModel()
) {
    val list by viewModel.getListById(listId).collectAsState(initial = null)
    val categories by viewModel.getAllCategories().collectAsState(initial = emptyList())

    val items by viewModel.getItemsForList(listId).collectAsState(initial = emptyList())

    var newItemName by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(list?.name ?: "Carregando...") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        if (newItemName.isNotBlank()) {
                            viewModel.addItemToList(
                                listId = listId,
                                itemName = newItemName
                            )
                            newItemName = ""
                        }
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar item")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Barra de progresso
            LinearProgressIndicator(
                progress = { calculateListProgress(items) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo para novo item
            OutlinedTextField(
                value = newItemName,
                onValueChange = { newItemName = it },
                label = { Text("Novo item") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (newItemName.isNotBlank()) {
                        IconButton(onClick = { newItemName = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpar")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (newItemName.isNotBlank()) {
                            scope.launch {
                                viewModel.addItemToList(listId, newItemName)
                                newItemName = ""
                            }
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de itens
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
//                items(items) { item ->
//                    val category = categories.find { it.id == item.categoryId }
//                    ItemCard(
//                        item = item,
//                        category = category,
//                        onCheckedChange = { checked ->
//                            viewModel.updateItemCompletion(
//                                itemId = item.id,
//                                completed = checked
//                            )
//                        },
//                        onDelete = {
//                            viewModel.deleteItemFromList(item.id)
//                        },
//                        onEdit = {
//                            // Navegar para tela de edição ou abrir modal
//                        }
//                    )
//                }
            }
        }
    }
}

private fun calculateListProgress(items: List<ShoppingItemWithCategory>): Float {
    if (items.isEmpty()) return 0f
    val completed = items.count { it.item.isChecked }
    return completed.toFloat() / items.size.toFloat()
}
