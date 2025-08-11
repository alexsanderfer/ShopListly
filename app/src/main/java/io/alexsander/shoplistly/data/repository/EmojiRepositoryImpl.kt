package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.dao.EmojiDao
import io.alexsander.shoplistly.data.model.Emoji
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class EmojiRepositoryImpl @Inject constructor(
    private val dao: EmojiDao
) : EmojiRepository {
    // Mantenha as listas de emojis como constantes privadas
    private val defaultEmojis = listOf(
        "🏷️", "🍷", "🐾", "👶", "🥕", "🧴", "🍴", "💻", "🍞", "🥫", "☕", "📍", "❄️",
        "🧀", "🧊", "💖", "🥖", "🌶️", "🐟", "🥒", "🍎", "👕", "🛠️", "🌿", "✏️", "🥚", "🛒"
    )

    private val popularEmojis = listOf(
        "😄", "😂", "😆", "🤣", "😊", "😌", "😉", "😍", "🥰", "😘", "😋", "🙂", "🙃", "🤗",
        "🤭", "🤫", "🤐", "😬", "🤪", "😜", "🤓", "😎", "🤑", "🤠", "🥸", "🤡", "🥳", "😇",
        "🤯", "😳", "🥺", "😢", "😭", "😤", "😠", "🤬", "😱", "😨", "😰", "😥", "😓", "🤔"
    )

    override fun getDefaultEmojis(): Flow<List<Emoji>> {
        return dao.getEmojisByCategory("default")
    }

    override fun getPopularEmojis(): Flow<List<Emoji>> {
        return dao.getEmojisByCategory("popular")
    }

    override suspend fun initializeEmojis() {
        val existingEmojis = dao.getEmojisByCategory("default").first() +
                dao.getEmojisByCategory("popular").first()

        if (existingEmojis.isEmpty()) {
            val defaultEmojiEntities = defaultEmojis.map { Emoji(it, "default") }
            val popularEmojiEntities = popularEmojis.map { Emoji(it, "popular") }
            dao.insertAll(defaultEmojiEntities + popularEmojiEntities)
        }
    }
}