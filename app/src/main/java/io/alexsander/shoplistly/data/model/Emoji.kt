package io.alexsander.shoplistly.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emojis")
data class Emoji(
    @PrimaryKey val emoji: String,
    val category: String,
    val isFavorite: Boolean = false
)