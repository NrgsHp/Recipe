package com.example.savora.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.savora.domain.Ingredient

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val thumb: String,
    val category: String,
    val area: String,
    val instructions: String,
    val ingredients: List<Ingredient>,
    val tags: List<String>,
    val youtube: String?,
    val savedAt: Long
)
