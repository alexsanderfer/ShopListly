package io.alexsander.shoplistly.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "shopping_lists")
data class ShoppingList(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val completedItems: Int = 0,
    val totalItems: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val position: Int = 0
)

data class ShoppingListWithItems(
    @Embedded val list: ShoppingList,
    @Relation(
        parentColumn = "id",
        entityColumn = "listId"
    )
    val items: List<ShoppingItem>
) {
    val totalItems: Int get() = items.size
    val completedItems: Int get() = items.count { it.isChecked }

}