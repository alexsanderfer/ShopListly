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
    @Transaction
    @Query("SELECT * FROM shopping_lists ORDER BY position ASC")
    fun getAllLists(): Flow<List<ShoppingListWithItems>>

    @Update
    suspend fun updateAllLists(lists: List<ShoppingList>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: ShoppingList): Long

    @Update
    suspend fun updateList(list: ShoppingList)

    @Delete
    suspend fun deleteList(list: ShoppingList)

    @Query("UPDATE shopping_lists SET totalItems = :total, completedItems = :completed WHERE id = :listId")
    suspend fun updateCounters(listId: Int, total: Int, completed: Int)

    @Query("SELECT * FROM shopping_lists WHERE id = :id LIMIT 1")
    suspend fun getListById(id: Int): ShoppingList?

    @Query("SELECT * FROM shopping_lists WHERE id = :id LIMIT 1")
    fun getListByIdFlow(id: Int): Flow<ShoppingList?>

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
