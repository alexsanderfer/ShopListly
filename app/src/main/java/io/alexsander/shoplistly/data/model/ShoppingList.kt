package io.alexsander.shoplistly.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_lists")
data class ShoppingList(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val completedItems: Int = 0,
    val totalItems: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val position: Int = 0
)