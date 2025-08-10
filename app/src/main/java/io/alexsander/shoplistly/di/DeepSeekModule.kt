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
        val apiKey = "sk-bd33ef6705084190a4024cdd08057d19" // TODO: Move to secure storage
        return DeepSeekRepository(apiKey)
    }
}