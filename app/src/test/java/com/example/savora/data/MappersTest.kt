package com.example.savora.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {

    private val raw = mapOf<String, String?>(
        "idMeal" to "42",
        "strMeal" to "Tom Kha Gai",
        "strCategory" to "Chicken",
        "strArea" to "Thai",
        "strInstructions" to "  Simmer gently.  ",
        "strMealThumb" to "https://example.com/thumb.jpg",
        "strTags" to "Soup, Spicy ,",
        "strYoutube" to "",
        "strIngredient1" to "Coconut milk",
        "strMeasure1" to " 400ml ",
        "strIngredient2" to "Chicken",
        "strMeasure2" to "300g",
        "strIngredient3" to "",
        "strMeasure3" to " ",
        "strIngredient4" to null,
        "strMeasure4" to null
    )

    @Test
    fun skipsBlankIngredients() {
        val meal = raw.toMeal()
        assertEquals(listOf("Coconut milk", "Chicken"), meal.ingredients.map { it.name })
    }

    @Test
    fun trimsMeasures() {
        assertEquals("400ml", raw.toMeal().ingredients.first().measure)
    }

    @Test
    fun parsesTagsAndDropsEmptyOnes() {
        assertEquals(listOf("Soup", "Spicy"), raw.toMeal().tags)
    }

    @Test
    fun blankYoutubeBecomesNull() {
        assertNull(raw.toMeal().youtube)
    }

    @Test
    fun trimsInstructions() {
        assertEquals("Simmer gently.", raw.toMeal().instructions)
    }

    @Test
    fun entityRoundTripKeepsMeal() {
        val meal = raw.toMeal()
        assertEquals(meal, meal.toEntity().toDomain())
    }
}
