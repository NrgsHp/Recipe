package com.example.savora.data

import com.example.savora.data.local.FavoriteDao
import com.example.savora.data.remote.MealApi
import com.example.savora.domain.Category
import com.example.savora.domain.Meal
import com.example.savora.domain.MealSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private inline fun <T> attempt(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

class MealRepository(
    private val api: MealApi,
    private val dao: FavoriteDao
) {
    private var categoryCache: List<Category>? = null

    suspend fun categories(): Result<List<Category>> =
        categoryCache?.let { Result.success(it) } ?: attempt {
            api.categories().categories.orEmpty().map { it.toDomain() }.also { categoryCache = it }
        }

    suspend fun byCategory(name: String): Result<List<MealSummary>> = attempt {
        api.byCategory(name).meals.orEmpty().map { it.toDomain() }
    }

    suspend fun search(query: String): Result<List<MealSummary>> = attempt {
        api.search(query).meals.orEmpty().map { it.toMeal().toSummary() }
    }

    suspend fun detail(id: String): Result<Meal> {
        val remote = attempt { api.lookup(id).meals.orEmpty().first().toMeal() }
        if (remote.isSuccess) return remote
        val local = dao.find(id)?.toDomain()
        return if (local != null) Result.success(local) else remote
    }

    fun favorites(): Flow<List<Meal>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun isFavorite(id: String): Flow<Boolean> = dao.observeIsFavorite(id)

    suspend fun toggleFavorite(meal: Meal) {
        if (dao.find(meal.id) != null) dao.delete(meal.id) else dao.upsert(meal.toEntity())
    }

    suspend fun removeFavorite(id: String) = dao.delete(id)
}
