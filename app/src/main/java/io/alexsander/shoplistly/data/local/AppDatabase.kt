package io.alexsander.shoplistly.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.dao.EmojiDao
import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.Emoji
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList

@Database(
    entities = [ShoppingItem::class, Category::class, ShoppingList::class, Emoji::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun shoppingListDao(): ShoppingListDao

    abstract fun emojiDao(): EmojiDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shopping_db"
                )
                    .addMigrations()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
