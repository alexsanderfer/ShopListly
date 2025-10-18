/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.alexsander.shoplistly.data.DeepSeekRepository
import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.dao.ShoppingItemDao
import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import io.alexsander.shoplistly.data.repository.CategoryRepository
import io.alexsander.shoplistly.data.repository.ItemsRepository
import io.alexsander.shoplistly.data.repository.ShoppingListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val repository: ShoppingListRepository,
    private val categoryDao: CategoryDao,
    private val itemsRepository: ItemsRepository,
    private val categoryRepository: CategoryRepository,
    private val chatGptRepository: DeepSeekRepository,
    private val shoppingItemDao: ShoppingItemDao,
    private val shoppingListDao: ShoppingListDao,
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
    val categories: StateFlow<List<Category>> = categoryDao.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            categoryDao.ensureDefaultCategoriesExist(appContext)
        }
    }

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
        shoppingListDao.getListsWithItems()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLists = repository.getAllLists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getItemsForList(listId: Int): Flow<List<ShoppingItem>> {
        return itemsRepository.getItemsForList(listId)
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
                    itemsRepository.insertItem(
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
        return itemsRepository.getItemById(itemId)
    }

    // get items marked as checked
    suspend fun getCheckedItemsForList(listId: Int): Flow<List<ShoppingItem>> {
        return itemsRepository.getCheckedItemsForList(listId)
    }

    fun toggleItemChecked(item: ShoppingItem) {
        viewModelScope.launch {
            shoppingItemDao.updateItem(item.copy(isChecked = !item.isChecked))
        }
    }

    private suspend fun updateListCounters(listId: Int) {
        val items = itemsRepository.getItemsForList(listId).first()
        val totalItems = items.size
        val completedItems = items.count { it.isChecked }

        repository.updateList(
            ShoppingList(
                id = listId,
                name = repository.getListById(listId).first()?.name ?: "",
                totalItems = totalItems,
                completedItems = completedItems,
                createdAt = repository.getListById(listId).first()?.createdAt ?: 0
            )
        )
    }


    // Modifique estes métodos existentes:
    fun addItemToList(listId: Int, itemName: String) {
        viewModelScope.launch {
            val newItem = ShoppingItem(
                name = itemName,
                listId = listId
            )
            shoppingItemDao.insertItem(newItem)
            updateListCounters(listId)
        }
    }

    fun deleteItem(item: ShoppingItem) = viewModelScope.launch {
        val listId = item.listId
        itemsRepository.deleteItem(item.id)
        updateListCounters(listId) // Atualiza contadores após remover
    }


    fun updateItem(item: ShoppingItem) {
        viewModelScope.launch {
            itemsRepository.updateItem(item)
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
        return categoryRepository.getAllCategories()
    }

}

