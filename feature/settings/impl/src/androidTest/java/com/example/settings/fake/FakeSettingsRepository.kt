package com.example.settings.fake

import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherApp.feature.settings.publicApi.model.UnitOfMeasurement
import com.example.weatherapp.feature.settings.domain.repository.SettingsReader
import com.example.weatherapp.feature.settings.domain.repository.SettingsWriter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository : SettingsReader, SettingsWriter {

    private val dynamicTheme = MutableStateFlow(false)
    private val theme = MutableStateFlow(ThemeType.System)
    private val unit = MutableStateFlow(UnitOfMeasurement.Metric)

    override fun observeDynamicThemeEnabled(): Flow<Boolean> = dynamicTheme
    override fun observeThemeType(): Flow<ThemeType> = theme
    override fun observeMeasurementUnit(): Flow<UnitOfMeasurement> = unit

    override suspend fun setDynamicThemeEnabled(enabled: Boolean) {
        dynamicTheme.value = enabled
    }

    override suspend fun setThemeType(themeType: ThemeType) {
        theme.value = themeType
    }

    override suspend fun setMeasurementUnit(unit: UnitOfMeasurement) {
        this.unit.value = unit
    }

    // Test helpers
    fun setDynamicTheme(enabled: Boolean) {
        dynamicTheme.value = enabled
    }
    fun setTheme(themeType: ThemeType) {
        theme.value = themeType
    }
    fun setUnit(unit: UnitOfMeasurement) {
        this.unit.value = unit
    }
}
