package com.example.weatherapp.feature.settings.data.repository

import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherApp.feature.settings.publicApi.model.UnitOfMeasurement
import com.example.weatherapp.feature.settings.domain.preference.SettingsPreferenceDataSource
import com.example.weatherapp.feature.settings.domain.repository.SettingsReader
import com.example.weatherapp.feature.settings.domain.repository.SettingsWriter
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataSource: SettingsPreferenceDataSource,
) : SettingsReader, SettingsWriter {

    override fun observeDynamicThemeEnabled(): Flow<Boolean> = dataSource.observeDynamicThemeEnabled()

    override fun observeThemeType(): Flow<ThemeType> = dataSource.observeSelectedTheme()

    override fun observeMeasurementUnit(): Flow<UnitOfMeasurement> = dataSource.observeSelectedMeasurementUnit()

    override suspend fun setDynamicThemeEnabled(enabled: Boolean) =
        dataSource.saveDynamicTheme(enabled)

    override suspend fun setThemeType(themeType: ThemeType) =
        dataSource.saveTheme(themeType)

    override suspend fun setMeasurementUnit(unit: UnitOfMeasurement) =
        dataSource.saveMeasurementUnit(unit)
}
