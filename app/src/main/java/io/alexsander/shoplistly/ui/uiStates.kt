package io.alexsander.shoplistly.ui

import io.alexsander.shoplistly.data.model.Category

data class AddCategoryUiState(
    val isLoading: Boolean = true,
    val category: Category? = null,
    val defaultEmojis: List<String> = emptyList(),
    val popularEmojis: List<String> = emptyList(),
    val error: String? = null
)