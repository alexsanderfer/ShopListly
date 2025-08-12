package io.alexsander.shoplistly.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.alexsander.shoplistly.data.model.Emoji
import kotlinx.coroutines.flow.Flow

@Dao
interface EmojiDao {
    @Query("SELECT * FROM emojis WHERE category = :category")
    fun getEmojisByCategory(category: String): Flow<List<Emoji>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(emojis: List<Emoji>)

    @Query("SELECT COUNT(*) FROM emojis")
    suspend fun getEmojiCount(): Int


}