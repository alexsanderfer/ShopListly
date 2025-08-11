package io.alexsander.shoplistly.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.dao.EmojiDao
import io.alexsander.shoplistly.data.dao.ShoppingItemDao
import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.Emoji
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ShoppingItem::class, Category::class, ShoppingList::class, Emoji::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun shoppingItemDao(): ShoppingItemDao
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
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Insert standard categories in the first creation
                            CoroutineScope(Dispatchers.IO).launch {
                                val dbInstance = getDatabase(context)
                                dbInstance.categoryDao().insertDefaultCategories(context)
                                dbInstance.emojiDao()

                            }
                        }
                    })
                    .addMigrations()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
