package com.example.savora.data

import com.example.savora.data.local.FavoriteEntity
import com.example.savora.data.remote.CategoryDto
import com.example.savora.data.remote.MealSummaryDto
import com.example.savora.domain.Category
import com.example.savora.domain.Ingredient
import com.example.savora.domain.Meal
import com.example.savora.domain.MealSummary

fun CategoryDto.toDomain() = Category(name = strCategory, thumb = strCategoryThumb)

fun MealSummaryDto.toDomain() = MealSummary(id = idMeal, name = strMeal, thumb = strMealThumb)

fun Map<String, String?>.toMeal(): Meal {
    val ingredients = (1..20).mapNotNull { index ->
        val name = this["strIngredient$index"]?.trim().orEmpty()
        if (name.isEmpty()) null
        else Ingredient(name, this["strMeasure$index"]?.trim().orEmpty())
    }
    return Meal(
        id = this["idMeal"].orEmpty(),
        name = this["strMeal"].orEmpty(),
        category = this["strCategory"].orEmpty(),
        area = this["strArea"].orEmpty(),
        instructions = this["strInstructions"].orEmpty().trim(),
        thumb = this["strMealThumb"].orEmpty(),
        ingredients = ingredients,
        tags = this["strTags"]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty(),
        youtube = this["strYoutube"]?.takeIf { it.isNotBlank() }
    )
}

fun Meal.toSummary() = MealSummary(id = id, name = name, thumb = thumb)

fun Meal.toEntity() = FavoriteEntity(
    id = id,
    name = name,
    thumb = thumb,
    category = category,
    area = area,
    instructions = instructions,
    ingredients = ingredients,
    tags = tags,
    youtube = youtube,
    savedAt = System.currentTimeMillis()
)

fun FavoriteEntity.toDomain() = Meal(
    id = id,
    name = name,
    category = category,
    area = area,
    instructions = instructions,
    thumb = thumb,
    ingredients = ingredients,
    tags = tags,
    youtube = youtube
)
