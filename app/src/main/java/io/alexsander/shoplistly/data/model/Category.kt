package io.alexsander.shoplistly.data.model

import android.graphics.drawable.Icon
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)

data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var name: String,
    var icon: String,
    val color: String,
    val isCustom: Boolean = false
)
