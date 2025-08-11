package io.alexsander.shoplistly.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// data/model/Emoji.kt
@Entity(tableName = "emojis")
data class Emoji(
    @PrimaryKey val emoji: String,
    val category: String, // "default" ou "popular"
    val isFavorite: Boolean = false
)