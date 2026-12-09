package com.example.savora.data.local

import androidx.room.TypeConverter
import com.example.savora.domain.Ingredient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromIngredients(value: List<Ingredient>): String = gson.toJson(value)

    @TypeConverter
    fun toIngredients(value: String): List<Ingredient> =
        gson.fromJson<List<Ingredient>>(value, object : TypeToken<List<Ingredient>>() {}.type) ?: emptyList()

    @TypeConverter
    fun fromTags(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toTags(value: String): List<String> =
        gson.fromJson<List<String>>(value, object : TypeToken<List<String>>() {}.type) ?: emptyList()
}
