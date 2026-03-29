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
import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.model.Emoji
import io.alexsander.shoplistly.data.repository.ShoppingRepository
import io.alexsander.shoplistly.data.repository.ShoppingRepositoryImpl
import io.alexsander.shoplistly.data.repository.EmojiRepository
import io.alexsander.shoplistly.data.repository.EmojiRepositoryImpl
import io.alexsander.shoplistly.utils.UserPreferences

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
    fun provideShoppingRepository(
        shoppingListDao: ShoppingListDao,
        categoryDao: CategoryDao,
        appDatabase: AppDatabase
    ): ShoppingRepository {
        return ShoppingRepositoryImpl(
            shoppingListDao,
            categoryDao,
            appDatabase
        )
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

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }

}