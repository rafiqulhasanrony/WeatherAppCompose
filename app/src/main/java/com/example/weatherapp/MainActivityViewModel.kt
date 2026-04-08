package com.example.weatherapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.baseapp.core.network.utils.NetworkMonitor
import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherapp.MainUiState.Loading.shouldUseDarkTheme
import com.example.weatherapp.MainUiState.Loading.shouldUseDynamicColor
import com.example.weatherapp.feature.settings.domain.repository.SettingsReader
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    settingsReader: SettingsReader,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    val isOffline = networkMonitor.isOnline
        .map(Boolean::not)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    val uiState = combine(
        settingsReader.observeDynamicThemeEnabled(),
        settingsReader.observeThemeType(),
    ) { isDynamicThemeEnabled, selectedTheme ->
        MainUiState.Success(
            isDynamicThemeEnabled = isDynamicThemeEnabled,
            selectedTheme = selectedTheme,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState.Loading,
    )

    fun themeSettings(isSystemInDarkTheme: Boolean): StateFlow<ThemeSettings> =
        uiState
            .map { uiState ->
                ThemeSettings(
                    isDarkTheme = uiState.shouldUseDarkTheme(isSystemInDarkTheme),
                    isDynamicThemeEnabled = uiState.shouldUseDynamicColor(),
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ThemeSettings(
                    isDarkTheme = isSystemInDarkTheme,
                    isDynamicThemeEnabled = false,
                ),
            )
}

sealed interface MainUiState {
    data class Success(
        val isDynamicThemeEnabled: Boolean,
        val selectedTheme: ThemeType,
    ) : MainUiState

    object Loading : MainUiState

    fun MainUiState.shouldKeepSplashScreen(): Boolean = this is Loading

    fun MainUiState.shouldUseDarkTheme(
        isSystemDarkTheme: Boolean,
    ): Boolean = when (this) {
        Loading -> isSystemDarkTheme
        is Success -> when (selectedTheme) {
            ThemeType.Dark -> return true
            ThemeType.Light -> return false
            ThemeType.System -> return isSystemDarkTheme
        }
    }

    fun MainUiState.shouldUseDynamicColor(): Boolean = when (this) {
        Loading -> false
        is Success -> isDynamicThemeEnabled
    }
}
