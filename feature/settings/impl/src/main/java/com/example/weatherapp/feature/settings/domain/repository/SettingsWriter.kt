package com.example.weatherapp.feature.settings.domain.repository

import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherApp.feature.settings.publicApi.model.UnitOfMeasurement

interface SettingsWriter {
    suspend fun setDynamicThemeEnabled(enabled: Boolean)
    suspend fun setThemeType(themeType: ThemeType)
    suspend fun setMeasurementUnit(unit: UnitOfMeasurement)
}
