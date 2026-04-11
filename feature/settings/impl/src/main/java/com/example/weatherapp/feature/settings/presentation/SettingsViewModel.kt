package com.example.weatherapp.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherApp.feature.settings.publicApi.model.UnitOfMeasurement
import com.example.weatherapp.feature.settings.domain.repository.SettingsReader
import com.example.weatherapp.feature.settings.domain.repository.SettingsWriter
import com.example.weatherapp.feature.settings.presentation.mapper.SettingsUiModelMapper
import com.example.weatherapp.feature.settings.presentation.uimodel.SettingsUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    settingsReader: SettingsReader,
    settingsUiModelMapper: SettingsUiModelMapper,
    private val settingsWriter: SettingsWriter,
) : ViewModel() {

    val uiModel = combine(
        settingsReader.observeDynamicThemeEnabled(),
        settingsReader.observeThemeType(),
        settingsReader.observeMeasurementUnit(),
    ) { isDynamicThemeEnabled, selectedTheme, selectedMeasurementUnit ->
        SettingsUiModel(
            isDynamicThemeEnabled = isDynamicThemeEnabled,
            themeConfigUiModel = settingsUiModelMapper.toThemeConfigUiModel(selectedTheme),
            unitOfMeasurementConfigUiModel = settingsUiModelMapper.toUnitConfigUiModel(selectedMeasurementUnit),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiModel(),
    )

    fun setDynamicThemeEnabled(isEnabled: Boolean) {
        viewModelScope.launch {
            settingsWriter.setDynamicThemeEnabled(isEnabled)
        }
    }

    fun setSelectedThemeType(themeType: ThemeType) {
        viewModelScope.launch {
            settingsWriter.setThemeType(themeType)
        }
    }

    fun setSelectedMeasurementUnit(unitOfMeasurement: UnitOfMeasurement) {
        viewModelScope.launch {
            settingsWriter.setMeasurementUnit(unitOfMeasurement)
        }
    }
}
