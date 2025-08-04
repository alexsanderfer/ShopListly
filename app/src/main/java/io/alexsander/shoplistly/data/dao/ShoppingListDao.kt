package io.alexsander.shoplistly.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {
    @Query("SELECT * FROM shopping_lists ORDER BY position ASC")
    fun getAllLists(): Flow<List<ShoppingListWithItems>>

    @Update
    suspend fun updateAllLists(lists: List<ShoppingList>)

    @Transaction
    @Query("SELECT * FROM shopping_lists")
    fun getListsWithItems(): Flow<List<ShoppingListWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: ShoppingList): Long

    @Update
    suspend fun updateList(list: ShoppingList)

    @Delete
    suspend fun deleteList(list: ShoppingList)

    @Query("UPDATE shopping_lists SET totalItems = totalItems + 1 WHERE id = :listId")
    suspend fun incrementTotalItems(listId: Int)

    @Query("UPDATE shopping_lists SET completedItems = completedItems + 1 WHERE id = :listId")
    suspend fun incrementCompletedItems(listId: Int)

    @Query("UPDATE shopping_lists SET completedItems = completedItems - 1 WHERE id = :listId")
    suspend fun decrementCompletedItems(listId: Int)

    @Query("SELECT * FROM shopping_lists WHERE id = :id LIMIT 1")
    suspend fun getListById(id: Int): ShoppingList?

    // Nova versão Flow
    @Query("SELECT * FROM shopping_lists WHERE id = :id LIMIT 1")
    fun getListByIdFlow(id: Int): Flow<ShoppingList?>

    @Query("UPDATE shopping_lists SET completedItems = :completed WHERE id = :listId")
    suspend fun updateCompletedItems(listId: Int, completed: Int)

    @Query("UPDATE shopping_lists SET totalItems = :total WHERE id = :listId")
    suspend fun updateTotalItems(listId: Int, total: Int)

    @Update
    suspend fun updateLists(lists: List<ShoppingList>)

    // Ou, se quiser uma implementação mais específica:
    @Transaction
    @Query("SELECT * FROM shopping_lists WHERE id = :id LIMIT 1")
    fun getListWithItemsById(id: Int): Flow<ShoppingListWithItems?>

    @Transaction
    suspend fun updateListsPositions(lists: List<ShoppingList>) {
        lists.forEach { list ->
            updateListPosition(list.id, list.position)
        }
    }

    @Query("UPDATE shopping_lists SET position = :position WHERE id = :id")
    suspend fun updateListPosition(id: Int, position: Int)


}