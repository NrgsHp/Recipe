package com.example.savora.ui

sealed class Route(val path: String) {
    data object Home : Route("home")
    data object Favorites : Route("favorites")
    data object Settings : Route("settings")
    data object Detail : Route("detail/{id}") {
        fun create(id: String) = "detail/$id"
    }
}
