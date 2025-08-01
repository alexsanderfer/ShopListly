package io.alexsander.shoplistly.data.local

import androidx.room.Embedded
import androidx.room.Relation
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem

data class ShoppingItemWithCategory(
    @Embedded val item: ShoppingItem,

    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: Category?
)
