/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.dao.ShoppingItemDao
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShoppingRepository @Inject constructor(
    private val itemsDao: ShoppingItemDao,
    private val categoryDao: CategoryDao
) {
    // Flow para itens
    val items = itemsDao.getAllItems()

    // Flow para categorias
    val categories = categoryDao.getAllCategories()

    fun getCustomCategories(): Flow<List<Category>> {
        return categoryDao.getCustomCategories()
    }

    // Operações com itens
    suspend fun addItem(item: ShoppingItem) = itemsDao.insertItem(item)

    suspend fun getItemById(id: Int): ShoppingItem? = itemsDao.getItemById(id)

    suspend fun deleteItem(item: ShoppingItem) = itemsDao.deleteItem(item)

    suspend fun updateItem(item: ShoppingItem) = itemsDao.updateItem(item)

    // Operações com categorias
    suspend fun addCategory(category: Category): Long = categoryDao.insertCategory(category)

    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)

    suspend fun updateCategory(category: Category) = categoryDao.updateCategory(category)

    suspend fun getCategoryById(id: Int): Category? = categoryDao.getCategoryById(id)

    suspend fun getCategoryByName(name: String): Category? =
        categoryDao.getCategoryByName(name = name)

    suspend fun deleteAllCustomCategories() = categoryDao.deleteAllCustomCategories()

    suspend fun deleteAllCategories() = categoryDao.deleteAllCategories()

    suspend fun getCustomCategoryCount(): Int = categoryDao.getCustomCategoryCount()
}