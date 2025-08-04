package io.alexsander.shoplistly.di


import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.alexsander.shoplistly.data.ChatGptRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChatGptModule {

    @Provides
    @Singleton
    fun provideChatGptRepository(): ChatGptRepository {
        val apiKey = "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" // **não deixe hardcoded em produção**
        return ChatGptRepository(apiKey)
    }
}
