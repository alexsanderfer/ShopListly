package io.alexsander.shoplistly.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.dao.ShoppingItemDao
import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList

@Database(
    entities = [ShoppingItem::class, Category::class, ShoppingList::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shoppingItemDao(): ShoppingItemDao
    abstract fun categoryDao(): CategoryDao

    abstract fun shoppingListDao(): ShoppingListDao
}
