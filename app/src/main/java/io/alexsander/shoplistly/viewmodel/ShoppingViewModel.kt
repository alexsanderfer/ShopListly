package io.alexsander.shoplistly.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.repository.ShoppingRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ShoppingViewModel @Inject constructor(
    private val repository: ShoppingRepository
) : ViewModel() {

    val categories = repository.categories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val shoppingItems = repository.items.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val itemsWithCategories = shoppingItems.combine(categories) { items, categories ->
        items.map { item ->
            item to categories.find { category -> category.id == item.categoryId }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    val filteredItems = _searchQuery.combine(itemsWithCategories) { query, itemsWithCategories ->
        if (query.isBlank()) itemsWithCategories
        else itemsWithCategories.filter { (item, _) ->
            item.name.contains(query, ignoreCase = true)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun groupItemsByCategory(items: List<Pair<ShoppingItem, Category?>>): List<Pair<String?, List<Pair<ShoppingItem, Category?>>>> {
        return items
            .groupBy { (_, category) -> category?.name }
            .toList()
            .sortedWith(compareBy(nullsLast()) { (categoryName, _) ->
                if (categoryName == null) Int.MAX_VALUE else 0
            })
    }
    // Métodos para itens
    fun addItem(item: ShoppingItem) = viewModelScope.launch {
        repository.addItem(item)
    }

    fun updateItem(item: ShoppingItem) = viewModelScope.launch {
        repository.updateItem(item)
    }

    fun deleteItem(item: ShoppingItem) = viewModelScope.launch {
        repository.deleteItem(item)
    }

    fun toggleItem(item: ShoppingItem) = viewModelScope.launch {
        repository.updateItem(item.copy(isChecked = !item.isChecked))
    }

    // Métodos para categorias
    fun addCategory(name: String, colorHex: String) = viewModelScope.launch {
        repository.addCategory(Category(name = name, colorHex = colorHex))
    }

    fun updateCategory(category: Category) = viewModelScope.launch {
        repository.updateCategory(category)
    }

    fun deleteCategory(category: Category) = viewModelScope.launch {
        repository.deleteCategory(category)
    }

    suspend fun getCategoryById(id: Int): Category? {
        return repository.getCategoryById(id)
    }

    suspend fun getCategoryByName(name: String): Category? {
        return repository.getCategoryByName(name)
    }

    suspend fun getOrCreateCategory(name: String, colorHex: String): Category {
        val existing = categories.value.find { it.name.equals(name, ignoreCase = true) }
        return if (existing != null) {
            // Se a cor for diferente, atualiza a categoria existente
            if (existing.colorHex != colorHex) {
                val updatedCategory = existing.copy(colorHex = colorHex)
                repository.updateCategory(updatedCategory)
                updatedCategory
            } else {
                existing
            }
        } else {
            val newCategory = Category(name = name, colorHex = colorHex)
            repository.addCategory(newCategory)
            // Assumindo que o repository retorna o objeto com ID gerado
            newCategory
        }
    }

    fun addOrUpdateItemWithCategory(
        item: ShoppingItem,
        categoryName: String?,
        categoryColor: String?
    ) = viewModelScope.launch {
        val categoryId = if (!categoryName.isNullOrBlank() && !categoryColor.isNullOrBlank()) {
            val category = getOrCreateCategory(categoryName, categoryColor)
            category.id
        } else {
            null
        }

        val itemWithCategory = item.copy(categoryId = categoryId)

        if (item.id == 0) {
            repository.addItem(itemWithCategory)
        } else {
            repository.updateItem(itemWithCategory)
        }
    }

    fun addItemWithCategory(
        itemName: String,
        quantity: Int,
        categoryName: String?,
        categoryColor: String?,
        price: Double?,
        notes: String?,
        storeName: String?,
        imageUri: String?
    ) = viewModelScope.launch {
        val categoryId = if (!categoryName.isNullOrBlank() && !categoryColor.isNullOrBlank()) {
            // Busca ou cria a categoria
            val category = repository.getCategoryByName(categoryName) ?: run {
                val newCategory = Category(name = categoryName, colorHex = categoryColor)
                repository.addCategory(newCategory)
                newCategory
            }
            category.id
        } else {
            null
        }

        // Cria e salva o item
        val item = ShoppingItem(
            name = itemName,
            quantity = quantity,
            categoryId = categoryId,
            estimatedPrice = price,
            notes = notes ?: "",
            storeName = storeName ?: "",
            imageUri = imageUri,
            createdAt = System.currentTimeMillis(),
            listId = 0
        )

        repository.addItem(item)
    }

    val itemsGroupedByCategory = itemsWithCategories.map { itemsWithCategories ->
        itemsWithCategories
            .groupBy { (_, category) -> category?.name ?: "Sem Categoria" }
            .toList()
            .sortedBy { (categoryName, _) -> categoryName }
    }

}