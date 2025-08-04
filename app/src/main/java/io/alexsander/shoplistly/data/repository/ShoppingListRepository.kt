package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import kotlinx.coroutines.flow.Flow

interface ShoppingListRepository {
    fun getAllLists(): Flow<List<ShoppingListWithItems>>
    fun getListById(id: Int): Flow<ShoppingList?>
    suspend fun insertList(list: ShoppingList): Long
    suspend fun updateList(list: ShoppingList)
    suspend fun deleteList(list: ShoppingList)
    suspend fun incrementTotalItems(listId: Int)
    suspend fun incrementCompletedItems(listId: Int)
    suspend fun decrementCompletedItems(listId: Int)
    suspend fun updateListsOrder(lists: List<ShoppingList>)

}