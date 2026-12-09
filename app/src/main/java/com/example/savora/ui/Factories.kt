package com.example.savora.ui

import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.savora.AppContainer
import com.example.savora.ui.detail.DetailViewModel
import com.example.savora.ui.favorites.FavoritesViewModel
import com.example.savora.ui.home.HomeViewModel
import com.example.savora.ui.settings.SettingsViewModel

fun homeFactory(container: AppContainer) = viewModelFactory {
    initializer { HomeViewModel(container.repository) }
}

fun detailFactory(container: AppContainer) = viewModelFactory {
    initializer { DetailViewModel(container.repository, createSavedStateHandle()) }
}

fun favoritesFactory(container: AppContainer) = viewModelFactory {
    initializer { FavoritesViewModel(container.repository) }
}

fun settingsFactory(container: AppContainer) = viewModelFactory {
    initializer { SettingsViewModel(container.settings) }
}
