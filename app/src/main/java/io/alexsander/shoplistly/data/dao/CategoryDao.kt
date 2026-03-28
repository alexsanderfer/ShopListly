/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.alexsander.shoplistly.data.local.ShoppingItemWithCategory
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: Category): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ShoppingItem): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Update
    suspend fun updateItem(item: ShoppingItem)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Delete
    suspend fun deleteItem(item: ShoppingItem)

    @Query("DELETE FROM categories WHERE isCustom = 1")
    suspend fun deleteAllCustomCategories()

    @Query("DELETE FROM categories")
    suspend fun deleteAllCategories()

    @Query("SELECT COUNT(*) FROM categories WHERE isCustom = 1")
    suspend fun getCustomCategoryCount(): Int

    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: Int): Category?

    @Query("SELECT * FROM categories WHERE name = :name")
    suspend fun getCategoryByName(name: String): Category?

    @Transaction
    suspend fun getOrCreateCategory(name: String, color: String, icon: String): Category {
        getCategoryByName(name)?.let { return it }

        val newId = insertCategory(Category(name = name, color = color, icon = icon))
        return if (newId != -1L) {
            getCategoryById(newId.toInt())!!
        } else {
            getCategoryByName(name)!!
        }
    }

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<Category>)

    @Query("SELECT * FROM categories WHERE isCustom = 1")
    fun getCustomCategories(): Flow<List<Category>>

    @Query("SELECT * FROM shopping_items")
    fun getAllItems(): Flow<List<ShoppingItem>>

    @Transaction
    @Query("SELECT * FROM shopping_items WHERE listId = :listId ORDER BY createdAt DESC")
    fun getItemsWithCategoryForList(listId: Int): Flow<List<ShoppingItemWithCategory>>

    @Query("UPDATE shopping_items SET isChecked = :completed WHERE id = :itemId")
    suspend fun updateItemCompletion(itemId: Int, completed: Boolean)

    @Query("SELECT listId FROM shopping_items WHERE id = :itemId")
    suspend fun getItemListId(itemId: Int): Int

    @Query("SELECT * FROM shopping_items WHERE id = :itemId LIMIT 1")
    suspend fun getItemById(itemId: Int): ShoppingItem?

    @Query("SELECT * FROM shopping_items WHERE listId = :listId AND isChecked = 1")
    fun getCheckedItemsForList(listId: Int): Flow<List<ShoppingItem>>

    @Query("SELECT COUNT(*) FROM shopping_items WHERE listId = :listId")
    suspend fun getItemCountForList(listId: Int): Int

    @Query("SELECT COUNT(*) FROM shopping_items WHERE listId = :listId AND isChecked = 1")
    suspend fun getCheckedItemCountForList(listId: Int): Int
}
