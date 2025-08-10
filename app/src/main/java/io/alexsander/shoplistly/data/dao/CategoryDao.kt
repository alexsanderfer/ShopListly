package io.alexsander.shoplistly.data.dao

import android.content.Context
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: Category): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: Int): Category?

    @Query("SELECT * FROM categories WHERE name = :name")
    suspend fun getCategoryByName(name: String): Category?

    @Transaction
    suspend fun getOrCreateCategory(name: String, color: String): Category {
        getCategoryByName(name)?.let { return it }

        val newId = insertCategory(Category(name = name, color = color))
        return if (newId != -1L) {
            getCategoryById(newId.toInt())!!
        } else {
            getCategoryByName(name)!!
        }
    }

    suspend fun insertDefaultCategories(context: Context) {
        val defaultCategories = listOf(
            Category(name = context.getString(R.string.fruits), color = "#FF9800"),
            Category(name = context.getString(R.string.vegetables), color = "#4CAF50"),
            Category(name = context.getString(R.string.drinks), color = "#2196F3"),
            Category(name = context.getString(R.string.meat), color = "#F44336"),
            Category(name = context.getString(R.string.dairy), color = "#9C27B0"),
            Category(name = context.getString(R.string.hygiene), color = "#3F51B5"),
            Category(name = context.getString(R.string.cleaning), color = "#009688"),
            Category(name = context.getString(R.string.frozen), color = "#00BCD4"),
            Category(name = context.getString(R.string.healthy), color = "#8BC34A"),
            Category(name = context.getString(R.string.beauty), color = "#E91E63"),
            Category(name = context.getString(R.string.pet_supplies), color = "#795548"),
            Category(name = context.getString(R.string.seafood), color = "#607D8B")
        )
        defaultCategories.forEach { insertCategory(it) }
    }

}

