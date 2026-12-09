package com.example.savora.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savora.data.MealRepository
import com.example.savora.domain.Meal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Error(val message: String) : DetailUiState
    data class Content(val meal: Meal) : DetailUiState
}

class DetailViewModel(
    private val repository: MealRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val mealId: String = checkNotNull(savedStateHandle.get<String>("id"))

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    val isFavorite: StateFlow<Boolean> = repository.isFavorite(mealId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = DetailUiState.Loading
            repository.detail(mealId).fold(
                onSuccess = { _state.value = DetailUiState.Content(it) },
                onFailure = { _state.value = DetailUiState.Error("Couldn't load this recipe.") }
            )
        }
    }

    fun toggleFavorite() {
        val content = _state.value as? DetailUiState.Content ?: return
        viewModelScope.launch { repository.toggleFavorite(content.meal) }
    }
}
