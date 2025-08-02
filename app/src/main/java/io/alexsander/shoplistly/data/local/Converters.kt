package io.alexsander.shoplistly.data.local

import androidx.room.TypeConverter
import io.alexsander.shoplistly.data.model.MeasurementUnit

class Converters {
    @TypeConverter
    fun fromMeasurementUnit(unit: MeasurementUnit?): String? = unit?.name

    @TypeConverter
    fun toMeasurementUnit(value: String?): MeasurementUnit =
        if (value == null) MeasurementUnit.UNIT else MeasurementUnit.valueOf(value)
}
