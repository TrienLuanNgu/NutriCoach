package com.fit2081.fit2081_ngutrienluan34347860_a1.databases

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromListString(list: List<String>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun toListString(data: String): List<String> {
        return if (data.isEmpty()) emptyList()
        else data.split(",").map { it.trim() }
    }
}
