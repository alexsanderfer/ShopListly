/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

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
import io.alexsander.shoplistly.data.repository.EmojiRepository
import io.alexsander.shoplistly.data.repository.ShoppingRepository
import io.alexsander.shoplistly.ui.AddCategoryUiState
import io.alexsander.shoplistly.utils.UserPreferences
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SaveItemUiState {
    object Idle : SaveItemUiState
    object Loading : SaveItemUiState
    data class Success(val itemId: Int?) : SaveItemUiState
    data class Error(val message: String) : SaveItemUiState
}

@HiltViewModel
class ShoppingViewModel @Inject constructor(
    private val repository: ShoppingRepository,
    private val emojiRepository: EmojiRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {


    private val _defaultEmojis = MutableStateFlow<List<String>>(emptyList())
    private val _popularEmojis = MutableStateFlow<List<String>>(emptyList())

    val defaultEmojis: StateFlow<List<String>> = _defaultEmojis.asStateFlow()
    val popularEmojis: StateFlow<List<String>> = _popularEmojis.asStateFlow()

    init {
        viewModelScope.launch {
            emojiRepository.initializeEmojis()

            combine(
                emojiRepository.getDefaultEmojis().map { it.map { e -> e.emoji } },
                emojiRepository.getPopularEmojis().map { it.map { e -> e.emoji } }
            ) { default, popular ->
                _defaultEmojis.value = default
                _popularEmojis.value = popular

                _uiState.value = _uiState.value.copy(
                    defaultEmojis = default,
                    popularEmojis = popular
                )
            }.collect()
        }
    }


    private fun loadAllEmojis() {
        viewModelScope.launch {
            // Combina os dois flows de emojis
            combine(
                emojiRepository.getDefaultEmojis(),
                emojiRepository.getPopularEmojis()
            ) { default, popular ->
                _defaultEmojis.value = default.map { it.emoji }
                _popularEmojis.value = popular.map { it.emoji }
            }.collect()
        }
    }

    // Estados da UI
    private val _saveState = MutableStateFlow<SaveItemUiState>(SaveItemUiState.Idle)
    val saveState: StateFlow<SaveItemUiState> = _saveState.asStateFlow()

    private val _uiState = MutableStateFlow(AddCategoryUiState())
    val uiState: StateFlow<AddCategoryUiState> = _uiState.asStateFlow()

    fun loadScreenData(categoryId: Int?) {
        viewModelScope.launch {
            _uiState.value = AddCategoryUiState(isLoading = true)

            try {
                val category = if (categoryId != null) getCategoryById(categoryId) else null

                _uiState.value = AddCategoryUiState(
                    isLoading = false,
                    category = category,
                    defaultEmojis = _defaultEmojis.value,
                    popularEmojis = _popularEmojis.value
                )
            } catch (e: Exception) {
                _uiState.value =
                    AddCategoryUiState(isLoading = false, error = "Falha ao carregar dados.")
            }
        }
    }

    var itemImageBitmap by mutableStateOf<Bitmap?>(null)
    var itemImageUri by mutableStateOf<Uri?>(null)

    // Dados
    val categories = repository.getAllCategories().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val shoppingItems = repository.getAllItems().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Combinações de dados
    val itemsWithCategories = combine(shoppingItems, categories) { items, cats ->
        items.map { item -> item to cats.find { it.id == item.categoryId } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Busca
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // Adicione este método
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    val filteredItems = combine(searchQuery, itemsWithCategories) { query, items ->
        if (query.isBlank()) items else {
            items.filter { (item, _) -> item.name.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Operações com imagens
    fun clearImage() {
        itemImageBitmap = null
        itemImageUri = null
    }

    fun groupItemsByCategory(items: List<Pair<ShoppingItem, Category?>>): List<Pair<String?, List<Pair<ShoppingItem, Category?>>>> {
        return items
            .groupBy { (_, category) -> category?.name }
            .toList()
            .sortedWith(compareBy(nullsLast()) { (categoryName, _) ->
                if (categoryName == null) Int.MAX_VALUE else 0
            })
    }

    // [Métodos CRUD Básicos] - Adicionados os métodos faltantes
    fun addCategory(category: Category) = viewModelScope.launch {
        repository.insertCategory(category)
    }

    suspend fun getCategoryById(id: Int): Category? {
        return repository.getCategoryById(id)
    }

    fun updateCategory(category: Category) = viewModelScope.launch {
        repository.updateCategory(category)
    }

    fun deleteCategory(category: Category) = viewModelScope.launch {
        repository.deleteCategory(category)
    }

    fun addItem(item: ShoppingItem) = viewModelScope.launch {
        repository.insertItem(item)
    }

    fun updateItem(item: ShoppingItem) = viewModelScope.launch {
        repository.updateItem(item)
    }

    fun deleteItem(item: ShoppingItem) = viewModelScope.launch {
        repository.deleteItem(item)
    }

    // [Métodos Principais]
    suspend fun getOrCreateCategory(name: String, color: String, icon: String): Category {
        return repository.getOrCreateCategory(name, color, icon)
    }

    fun saveItem(
        item: ShoppingItem,
        categoryName: String?,
        categoryColor: String,
        categoryIcon: String
    ) = viewModelScope.launch {
        _saveState.value = SaveItemUiState.Loading
        try {
            repository.saveShoppingItem(item, categoryName, categoryColor, categoryIcon)
            _saveState.value = SaveItemUiState.Success(item.id.takeIf { it != 0 })
        } catch (e: Exception) {
            _saveState.value = SaveItemUiState.Error(
                e.localizedMessage ?: "Erro ao salvar item"
            )
        }
    }

    // Métodos auxiliares (mantidos por compatibilidade)
    suspend fun getItemById(itemId: Int) = repository.getItemById(itemId)
    suspend fun getCategoryByName(name: String) = repository.getCategoryByName(name)

    val customCategories = repository.getCustomCategories()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun resetSaveState() {
        _saveState.value = SaveItemUiState.Idle
    }

    fun deleteAllCustomCategories() {
        viewModelScope.launch {
            try {
                repository.deleteAllCustomCategories()
                // Opcional: mostrar mensagem de sucesso
            } catch (e: Exception) {
                // Tratar erro
                e.printStackTrace()
            }
        }
    }

    fun deleteAllCategories() {
        viewModelScope.launch {
            try {
                repository.deleteAllCategories()
                // Opcional: mostrar mensagem de sucesso
            } catch (e: Exception) {
                // Tratar erro
                e.printStackTrace()
            }
        }
    }

    suspend fun hasCustomCategories(): Boolean {
        return repository.getCustomCategoryCount() > 0
    }

    suspend fun getCustomCategoriesCount(): Int {
        return repository.getCustomCategoryCount()
    }

    val defaultCategoryId: StateFlow<Int?> = userPreferences.getDefaultCategoryId()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setDefaultCategory(categoryId: Int?) {
        viewModelScope.launch {
            userPreferences.saveDefaultCategoryId(categoryId)
        }
    }
}