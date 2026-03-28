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
                Category(name = context.getString(R.string.fruits), color = "#FF9800", icon = "🍎"),
                Category(name = context.getString(R.string.vegetables), color = "#4CAF50", icon = "🥬"),
                Category(name = context.getString(R.string.meat), color = "#F44336", icon = "🥩"),
                Category(name = context.getString(R.string.seafood), color = "#607D8B", icon = "🐟"),
                Category(name = context.getString(R.string.dairy), color = "#9C27B0", icon = "🥛"),
                Category(name = context.getString(R.string.bakery), color = "#FFD54F", icon = "🍞"),

                // Pantry & Packaged Goods
                Category(name = context.getString(R.string.drinks), color = "#2196F3", icon = "🥤"),
                Category(name = context.getString(R.string.alcoholic_drinks), color = "#880E4F", icon = "🍷"),
                Category(name = context.getString(R.string.frozen), color = "#00BCD4", icon = "❄️"),
                Category(name = context.getString(R.string.canned_goods), color = "#9E9E9E", icon = "🥫"),
                Category(name = context.getString(R.string.grains_cereals), color = "#FBC02D", icon = "🌾"),
                Category(name = context.getString(R.string.sauces_spices), color = "#AFB42B", icon = "🌶️"),
                Category(name = context.getString(R.string.snacks), color = "#FF5722", icon = "🥨"),
                Category(name = context.getString(R.string.sweets_desserts), color = "#E040FB", icon = "🍬"),
                Category(name = context.getString(R.string.baking), color = "#D7CCC8", icon = "🍰"),
                Category(name = context.getString(R.string.healthy), color = "#8BC34A", icon = "🌿"),

                // Health, Home & Personal Care
                Category(name = context.getString(R.string.hygiene), color = "#3F51B5", icon = "🧼"),
                Category(name = context.getString(R.string.cleaning), color = "#009688", icon = "🧹"),
                Category(name = context.getString(R.string.beauty), color = "#E91E63", icon = "💄"),
                Category(name = context.getString(R.string.pharmacy_health), color = "#B71C1C", icon = "➕"),
                Category(name = context.getString(R.string.baby_care), color = "#90CAF9", icon = "👶"),
                Category(name = context.getString(R.string.pet_care), color = "#795548", icon = "🐾"),
                Category(name = context.getString(R.string.household), color = "#6D4C41", icon = "📦"),

                // General Shopping & Hobbies
                Category(name = context.getString(R.string.electronics), color = "#455A64", icon = "💻"),
                Category(name = context.getString(R.string.clothing_accessories), color = "#AD1457", icon = "👕"),
                Category(name = context.getString(R.string.office_school), color = "#FFAB00", icon = "✏️"),
                Category(name = context.getString(R.string.toys_games), color = "#18FFFF", icon = "🎮"),
                Category(name = context.getString(R.string.books_magazines), color = "#0D47A1", icon = "📚"),
                Category(name = context.getString(R.string.gardening), color = "#33691E", icon = "🌱"),
                Category(name = context.getString(R.string.diy_tools), color = "#FF6F00", icon = "🛠️"),
                Category(name = context.getString(R.string.automotive), color = "#212121", icon = "🚗"),
            )
            categoryDao.insertCategories(defaultCategories)
        }
    }
}
