package com.example.savora.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

data class CategoriesResponse(val categories: List<CategoryDto>?)

data class CategoryDto(
    val idCategory: String,
    val strCategory: String,
    val strCategoryThumb: String
)

data class MealListResponse(val meals: List<MealSummaryDto>?)

data class MealSummaryDto(
    val idMeal: String,
    val strMeal: String,
    val strMealThumb: String
)

data class MealDetailResponse(val meals: List<Map<String, String?>>?)

interface MealApi {
    @GET("categories.php")
    suspend fun categories(): CategoriesResponse

    @GET("filter.php")
    suspend fun byCategory(@Query("c") category: String): MealListResponse

    @GET("search.php")
    suspend fun search(@Query("s") query: String): MealDetailResponse

    @GET("lookup.php")
    suspend fun lookup(@Query("i") id: String): MealDetailResponse
}
