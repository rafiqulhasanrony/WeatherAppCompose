package com.example.weatherapp.feature.settings.domain.preference

import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherApp.feature.settings.publicApi.model.UnitOfMeasurement
import kotlinx.coroutines.flow.Flow

interface SettingsPreferenceDataSource {
    fun observeDynamicThemeEnabled(): Flow<Boolean>
    fun observeSelectedTheme(): Flow<ThemeType>
    fun observeSelectedMeasurementUnit(): Flow<UnitOfMeasurement>

    suspend fun saveDynamicTheme(isEnabled: Boolean)
    suspend fun saveTheme(themeType: ThemeType)
    suspend fun saveMeasurementUnit(unitOfMeasurement: UnitOfMeasurement)
}
