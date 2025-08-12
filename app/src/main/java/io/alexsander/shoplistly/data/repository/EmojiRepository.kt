package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.dao.EmojiDao
import io.alexsander.shoplistly.data.model.Emoji
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface EmojiRepository {
    fun getDefaultEmojis(): Flow<List<Emoji>>
    fun getPopularEmojis(): Flow<List<Emoji>>

    suspend fun initializeEmojis()

    suspend fun getEmojiCount(): Int


}