package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

interface ItemsRepository {
    fun getItemsForList(listId: Int): Flow<List<ShoppingItem>>
    suspend fun insertItem(item: ShoppingItem)
    suspend fun updateItem(item: ShoppingItem)
    suspend fun deleteItem(itemId: Int)
    suspend fun updateItemCompletion(itemId: Int, completed: Boolean)
    suspend fun getItemListId(itemId: Int): Int
    suspend fun getItemById(itemId: Int): ShoppingItem?

    suspend fun saveShoppingItem(
        item: ShoppingItem,
        categoryName: String?,
        categoryColor: String,
        categoryIcon: String
    )
    suspend fun getCheckedItemsForList(listId: Int): Flow<List<ShoppingItem>>

}