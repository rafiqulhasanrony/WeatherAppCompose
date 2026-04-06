package com.example.weatherapp.feature.settings.domain.repository

import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherApp.feature.settings.publicApi.model.UnitOfMeasurement
import kotlinx.coroutines.flow.Flow

interface SettingsReader {
    fun observeDynamicThemeEnabled(): Flow<Boolean>
    fun observeThemeType(): Flow<ThemeType>
    fun observeMeasurementUnit(): Flow<UnitOfMeasurement>
}
