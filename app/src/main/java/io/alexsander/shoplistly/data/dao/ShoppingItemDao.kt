package io.alexsander.shoplistly.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingItemDao {

    @Query("SELECT * FROM shopping_items")
    fun getAllItems(): Flow<List<ShoppingItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ShoppingItem)

    @Delete
    suspend fun deleteItem(item: ShoppingItem)

    @Update
    suspend fun updateItem(item: ShoppingItem)

    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("SELECT * FROM categories WHERE id = :categoryId LIMIT 1")
    suspend fun getCategoryById(categoryId: Int): Category?

    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun getCategoryByName(name: String): Category?

    @Query("SELECT * FROM shopping_items WHERE listId = :listId ORDER BY createdAt DESC")
    fun getItemsForList(listId: Int): Flow<List<ShoppingItem>>

    @Query("UPDATE shopping_items SET isChecked = :completed WHERE id = :itemId")
    suspend fun updateItemCompletion(itemId: Int, completed: Boolean)

    @Query("SELECT listId FROM shopping_items WHERE id = :itemId")
    suspend fun getItemListId(itemId: Int): Int

    @Query("SELECT * FROM shopping_items WHERE id = :itemId LIMIT 1")
    suspend fun getItemById(itemId: Int): ShoppingItem?

    @Query("SELECT * FROM shopping_items WHERE listId = :listId AND isChecked = 1")
    fun getCheckedItemsForList(listId: Int): Flow<List<ShoppingItem>>

}
