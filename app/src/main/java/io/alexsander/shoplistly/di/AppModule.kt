package io.alexsander.shoplistly.di

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.alexsander.shoplistly.data.local.AppDatabase
import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.dao.EmojiDao
import io.alexsander.shoplistly.data.dao.ShoppingItemDao
import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.model.Emoji
import io.alexsander.shoplistly.data.repository.CategoryRepository
import io.alexsander.shoplistly.data.repository.CategoryRepositoryImpl
import io.alexsander.shoplistly.data.repository.EmojiRepository
import io.alexsander.shoplistly.data.repository.EmojiRepositoryImpl
import io.alexsander.shoplistly.data.repository.ItemsRepository
import io.alexsander.shoplistly.data.repository.ItemsRepositoryImpl
import io.alexsander.shoplistly.data.repository.ShoppingListRepository
import io.alexsander.shoplistly.data.repository.ShoppingListRepositoryImpl
import io.alexsander.shoplistly.data.repository.ShoppingRepository

import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "shopping_db"
        ).fallbackToDestructiveMigration() // Adicionado para lidar com migrações
            .build()
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("shoplistly_prefs", Context.MODE_PRIVATE)
    }

    @Provides
    fun provideShoppingItemDao(db: AppDatabase): ShoppingItemDao {
        return db.shoppingItemDao()
    }

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao {
        return db.categoryDao()
    }

    // Adiciona o DAO para as listas de compras
    @Provides
    fun provideShoppingListDao(db: AppDatabase): ShoppingListDao {
        return db.shoppingListDao()
    }

    // Adiciona o repositório para as listas de compras
    @Provides
    fun provideShoppingListRepository(
        shoppingListDao: ShoppingListDao
    ): ShoppingListRepository {
        return ShoppingListRepositoryImpl(shoppingListDao)
    }

    @Provides
    fun provideItemsRepository(
        shoppingItemDao: ShoppingItemDao,
        categoryDao: CategoryDao,
        appDatabase: AppDatabase,
        shoppingListDao: ShoppingListDao
    ): ItemsRepository {
        return ItemsRepositoryImpl(
            shoppingItemDao,
            shoppingListDao,
            categoryDao,
            appDatabase,
        )
    }

    @Provides
    fun provideCategoryRepository(categoryDao: CategoryDao): CategoryRepository {
        return CategoryRepositoryImpl(categoryDao)
    }

    @Provides
    fun provideContext(application: Application): Context {
        return application.applicationContext
    }

    @Provides
    fun provideEmojiDao(database: AppDatabase): EmojiDao {
        return database.emojiDao()
    }

    @Provides
    fun provideEmojiRepository(emojiDao: EmojiDao): EmojiRepository {
        return EmojiRepositoryImpl(emojiDao)
    }

}