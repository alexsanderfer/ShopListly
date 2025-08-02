package io.alexsander.shoplistly.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Enum para representar as unidades disponíveis
enum class MeasurementUnit {
    UNIT,       // Unidade
    KILOGRAM,   // Quilograma
    GRAM,       // Grama
    LITER,      // Litro
    MILLILITER, // Mililitro
    OUNCE,
    POUND
}

@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ShoppingList::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("categoryId"),
        Index("listId")
    ]
)
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int = 1,
    val unit: MeasurementUnit = MeasurementUnit.UNIT,
    val isChecked: Boolean = false,
    val estimatedPrice: Double? = null,
    val notes: String = "",
    val storeName: String = "",
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val categoryId: Int? = null,
    val listId: Int,
) {

    fun getUnitAbbreviation(): String {
        return when (unit) {
            MeasurementUnit.UNIT -> "un"
            MeasurementUnit.KILOGRAM -> "kg"
            MeasurementUnit.GRAM -> "g"
            MeasurementUnit.LITER -> "L"
            MeasurementUnit.MILLILITER -> "ml"
            MeasurementUnit.OUNCE -> "oz"
            MeasurementUnit.POUND -> "lb"
        }
    }
}