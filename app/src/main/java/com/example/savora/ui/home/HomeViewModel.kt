package com.example.savora.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.savora.data.MealRepository
import com.example.savora.domain.Category
import com.example.savora.domain.MealSummary
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val categories: List<Category> = emptyList(),
    val selected: String? = null,
    val query: String = "",
    val meals: List<MealSummary> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class HomeViewModel(private val repository: MealRepository) : ViewModel() {

    private sealed interface Request {
        data class ByCategory(val name: String) : Request
        data class Search(val query: String) : Request
    }

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val request = MutableStateFlow<Request?>(null)
    private val retryTick = MutableStateFlow(0)

    init {
        observeRequests()
        loadCategories()
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
        val trimmed = value.trim()
        request.value = if (trimmed.isNotEmpty()) {
            Request.Search(trimmed)
        } else {
            _state.value.selected?.let { Request.ByCategory(it) }
        }
    }

    fun onCategorySelected(name: String) {
        _state.update { it.copy(selected = name, query = "") }
        request.value = Request.ByCategory(name)
    }

    fun retry() {
        if (_state.value.categories.isEmpty()) loadCategories()
        retryTick.update { it + 1 }
    }

    @OptIn(FlowPreview::class)
    private fun observeRequests() {
        viewModelScope.launch {
            combine(request.filterNotNull(), retryTick) { current, _ -> current }
                .debounce { if (it is Request.Search) 400L else 0L }
                .collectLatest { current ->
                    _state.update { it.copy(loading = true, error = null) }
                    val result = when (current) {
                        is Request.ByCategory -> repository.byCategory(current.name)
                        is Request.Search -> repository.search(current.query)
                    }
                    result.fold(
                        onSuccess = { meals ->
                            _state.update { it.copy(meals = meals, loading = false) }
                        },
                        onFailure = {
                            _state.update { s ->
                                s.copy(loading = false, error = "Couldn't load recipes. Check your connection.")
                            }
                        }
                    )
                }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.categories().fold(
                onSuccess = { categories ->
                    _state.update { it.copy(categories = categories) }
                    val first = categories.firstOrNull()?.name
                    if (first != null && request.value == null) onCategorySelected(first)
                },
                onFailure = {
                    _state.update { s ->
                        s.copy(loading = false, error = "Couldn't load recipes. Check your connection.")
                    }
                }
            )
        }
    }
}
