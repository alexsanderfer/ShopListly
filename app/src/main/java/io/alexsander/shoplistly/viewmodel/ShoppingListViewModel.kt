package io.alexsander.shoplistly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.repository.CategoryRepository
import io.alexsander.shoplistly.data.repository.ItemsRepository
import io.alexsander.shoplistly.data.repository.ShoppingListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val repository: ShoppingListRepository,
    private val itemsRepository: ItemsRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    val allLists = repository.getAllLists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getItemsForList(listId: Int): Flow<List<ShoppingItem>> {
        return itemsRepository.getItemsForList(listId)
    }


    fun addList(name: String) {
        viewModelScope.launch {
            repository.insertList(
                ShoppingList(
                    name = name,
                    completedItems = 0,
                    totalItems = 0,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun addItemToList(listId: Int, itemName: String) {
        viewModelScope.launch {
            itemsRepository.insertItem(
                ShoppingItem(
                    name = itemName,
                    listId = listId,
                    isChecked = false,
                    createdAt = System.currentTimeMillis()
                )
            )
            repository.incrementTotalItems(listId)

        }
    }

    fun updateList(list: ShoppingList) {
        viewModelScope.launch {
            repository.updateList(list)
        }
    }


    val shoppingLists = repository.getAllLists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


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

