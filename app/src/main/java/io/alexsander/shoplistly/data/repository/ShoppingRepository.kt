/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.local.ShoppingItemWithCategory
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {
    // Shopping List operations
    fun getAllLists(): Flow<List<ShoppingListWithItems>>
    fun getListById(id: Int): Flow<ShoppingList?>
    fun getListWithItemsById(id: Int): Flow<ShoppingListWithItems?>
    suspend fun insertList(list: ShoppingList): Long
    suspend fun updateList(list: ShoppingList)
    suspend fun deleteList(list: ShoppingList)
    suspend fun updateListsOrder(lists: List<ShoppingList>)

    // Shopping Item operations
    fun getAllItems(): Flow<List<ShoppingItem>>
    fun getItemsForList(listId: Int): Flow<List<ShoppingItemWithCategory>>
    suspend fun insertItem(item: ShoppingItem): Long
    suspend fun updateItem(item: ShoppingItem)
    suspend fun deleteItem(item: ShoppingItem)
    suspend fun updateItemCompletion(itemId: Int, completed: Boolean)
    suspend fun getItemById(itemId: Int): ShoppingItem?
    suspend fun saveShoppingItem(
        item: ShoppingItem,
        categoryName: String?,
        categoryColor: String,
        categoryIcon: String
    )

    // Category operations
    fun getAllCategories(): Flow<List<Category>>
    fun getCustomCategories(): Flow<List<Category>>
    suspend fun getCategoryById(id: Int): Category?
    suspend fun getCategoryByName(name: String): Category?
    suspend fun insertCategory(category: Category): Long
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
    suspend fun getOrCreateCategory(name: String, color: String, icon: String): Category
    suspend fun getCustomCategoryCount(): Int
    suspend fun deleteAllCustomCategories()
    suspend fun deleteAllCategories()
}
