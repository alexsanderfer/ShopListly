/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.alexsander.shoplistly.data.DeepSeekRepository
import io.alexsander.shoplistly.data.local.ShoppingItemWithCategory
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import io.alexsander.shoplistly.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    private val chatGptRepository: DeepSeekRepository,
) : ViewModel() {

    private val _suggestions = mutableStateOf<List<String>>(emptyList())

    val suggestions: State<List<String>> = _suggestions

    private var fetchedOnce = false

    fun loadNameSuggestions(existingNames: List<String>) {
        if (fetchedOnce) return
        fetchedOnce = true
        viewModelScope.launch {
            val newSuggestions = chatGptRepository.fetchListNameSuggestions(existingNames)
            android.util.Log.d("ShoppingListVM", "fetched suggestions: $newSuggestions")
            if (newSuggestions.isNotEmpty()) {
                _suggestions.value = newSuggestions
            }
        }
    }

    // Adicione este StateFlow para as categorias
    val categories: StateFlow<List<Category>> = repository.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var itemImageBitmap by mutableStateOf<Bitmap?>(null)
        private set

    var itemImageUri by mutableStateOf<Uri?>(null)
        private set

    fun setImageBitmap(bitmap: Bitmap) {
        itemImageBitmap = bitmap
    }

    fun setImageUri(uri: Uri) {
        itemImageUri = uri
    }

    fun clearImage() {
        itemImageBitmap = null
        itemImageUri = null
    }

    val listsWithItems: StateFlow<List<ShoppingListWithItems>> =
        repository.getAllLists()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLists = repository.getAllLists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getItemsForList(listId: Int): Flow<List<ShoppingItemWithCategory>> {
        return repository.getItemsForList(listId)
    }


    fun addList(shoppingList: String) {
        viewModelScope.launch {
            val currentLists = repository.getAllLists().first()
            val newPosition = currentLists.size // Posição = último índice

            repository.insertList(
                ShoppingList(
                    name = shoppingList,
                    position = newPosition,
                    completedItems = 0,
                    totalItems = 0,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun duplicateList(original: ShoppingListWithItems) {
        viewModelScope.launch {
            try {
                val newName = "${original.list.name} (copy)"
                val newList = original.list.copy(
                    id = 0, // 0 para inserir como novo registro
                    name = newName,
                    completedItems = 0,
                    totalItems = original.items.size,
                    position = allLists.value.size // Posição no final
                )

                val newListId = repository.insertList(newList).toInt()

                original.items.forEach { item ->
                    repository.insertItem(
                        item.copy(
                            id = 0,
                            listId = newListId,
                            createdAt = System.currentTimeMillis(),
                            isChecked = false
                        )
                    )
                }
            } catch (e: Exception) {
                // Tratar erro adequadamente (log, mostrar para usuário, etc.)
            }
        }
    }

    fun updateList(list: ShoppingList) {
        viewModelScope.launch {
            repository.updateList(list)
        }
    }

    // Get item by ID
    suspend fun getItemById(itemId: Int): ShoppingItem? {
        return repository.getItemById(itemId)
    }

    // get items marked as checked
    suspend fun getCheckedItemsForList(listId: Int): Flow<List<ShoppingItemWithCategory>> {
        return repository.getItemsForList(listId)
    }

    fun toggleItemChecked(item: ShoppingItem) {
        viewModelScope.launch {
            repository.updateItemCompletion(item.id, !item.isChecked)
        }
    }

    fun addItemToList(listId: Int, itemName: String) {
        viewModelScope.launch {
            repository.insertItem(
                ShoppingItem(
                    name = itemName,
                    listId = listId
                )
            )
        }
    }

    fun deleteItem(item: ShoppingItem) = viewModelScope.launch {
        repository.deleteItem(item)
    }

    fun updateItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.updateItem(item)
        }
    }

    val shoppingLists = repository.getAllLists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun reorderLists(updatedLists: List<ShoppingList>) {
        viewModelScope.launch {
            // Atualiza todas as posições sequencialmente
            val updates = updatedLists.mapIndexed { index, list ->
                list.copy(position = index)
            }
            repository.updateListsOrder(updates)
        }
    }

    fun deleteList(list: ShoppingList) = viewModelScope.launch {
        repository.deleteList(list)
    }

    fun getListById(listId: Int): Flow<ShoppingList?> {
        return repository.getListById(listId)
    }

    fun getAllCategories(): Flow<List<Category>> {
        return repository.getAllCategories()
    }

}

