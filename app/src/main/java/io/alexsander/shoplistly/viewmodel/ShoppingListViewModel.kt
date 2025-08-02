package io.alexsander.shoplistly.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    // Get item by ID
    fun getItemById(itemId: Int): ShoppingItem? {
        viewModelScope.launch {
            itemsRepository.getItemById(itemId)
        }
        return null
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


    fun deleteList(list: ShoppingList) = viewModelScope.launch {
        repository.deleteList(list)
    }

    fun deleteItem(item: ShoppingItem) = viewModelScope.launch {
        itemsRepository.deleteItem(itemId = item.id)
    }

    fun getListById(listId: Int): Flow<ShoppingList?> {
        return repository.getListById(listId)
    }

    fun getAllCategories(): Flow<List<Category>> {
        return categoryRepository.getAllCategories()
    }

}

