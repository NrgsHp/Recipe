package com.example.savora.domain

data class Category(val name: String, val thumb: String)

data class MealSummary(val id: String, val name: String, val thumb: String)

data class Ingredient(val name: String, val measure: String)

data class Meal(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val instructions: String,
    val thumb: String,
    val ingredients: List<Ingredient>,
    val tags: List<String>,
    val youtube: String?
)
