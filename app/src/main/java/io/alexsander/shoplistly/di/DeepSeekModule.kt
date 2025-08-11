package io.alexsander.shoplistly.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.alexsander.shoplistly.data.DeepSeekRepository

import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DeepSeekModule {

    @Provides
    @Singleton
    fun provideDeepSeekRepository(): DeepSeekRepository {
        val apiKey = "" // TODO: Move to secure storage
        return DeepSeekRepository(apiKey)
    }
}