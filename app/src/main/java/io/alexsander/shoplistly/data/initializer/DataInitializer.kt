package io.alexsander.shoplistly.data.initializer

import android.content.Context
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.model.Category
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataInitializer @Inject constructor(
    private val categoryDao: CategoryDao
) {
    suspend fun ensureDefaultCategoriesExist(context: Context) {
        if (categoryDao.getCategoryCount() == 0) {
            val defaultCategories = listOf(
                // Groceries & Fresh Produce
                Category(name = context.getString(R.string.fruits), icon = "🍎"),
                Category(name = context.getString(R.string.vegetables), icon = "🥬"),
                Category(name = context.getString(R.string.meat), icon = "🥩"),
                Category(name = context.getString(R.string.seafood), icon = "🐟"),
                Category(name = context.getString(R.string.dairy), icon = "🥛"),
                Category(name = context.getString(R.string.bakery), icon = "🍞"),

                // Pantry & Packaged Goods
                Category(name = context.getString(R.string.drinks), icon = "🥤"),
                Category(name = context.getString(R.string.alcoholic_drinks), icon = "🍷"),
                Category(name = context.getString(R.string.frozen), icon = "❄️"),
                Category(name = context.getString(R.string.canned_goods), icon = "🥫"),
                Category(name = context.getString(R.string.grains_cereals), icon = "🌾"),
                Category(name = context.getString(R.string.sauces_spices), icon = "🌶️"),
                Category(name = context.getString(R.string.snacks), icon = "🥨"),
                Category(name = context.getString(R.string.sweets_desserts), icon = "🍬"),
                Category(name = context.getString(R.string.baking), icon = "🍰"),
                Category(name = context.getString(R.string.healthy), icon = "🌿"),

                // Health, Home & Personal Care
                Category(name = context.getString(R.string.hygiene), icon = "🧼"),
                Category(name = context.getString(R.string.cleaning), icon = "🧹"),
                Category(name = context.getString(R.string.beauty), icon = "💄"),
                Category(name = context.getString(R.string.pharmacy_health), icon = "➕"),
                Category(name = context.getString(R.string.baby_care), icon = "👶"),
                Category(name = context.getString(R.string.pet_care), icon = "🐾"),
                Category(name = context.getString(R.string.household), icon = "📦"),

                // General Shopping & Hobbies
                Category(name = context.getString(R.string.electronics), icon = "💻"),
                Category(name = context.getString(R.string.clothing_accessories), icon = "👕"),
                Category(name = context.getString(R.string.office_school), icon = "✏️"),
                Category(name = context.getString(R.string.toys_games), icon = "🎮"),
                Category(name = context.getString(R.string.books_magazines), icon = "📚"),
                Category(name = context.getString(R.string.gardening), icon = "🌱"),
                Category(name = context.getString(R.string.diy_tools), icon = "🛠️"),
                Category(name = context.getString(R.string.automotive), icon = "🚗"),
            )
            categoryDao.insertCategories(defaultCategories)
        }
    }
}
