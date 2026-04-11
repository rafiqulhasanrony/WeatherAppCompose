package com.example.settings.data.presentation.mapper

import com.example.baseapp.core.testing.shouldEqual
import com.example.settings.data.SettingsTestData.getMeasurementConfigUiModel
import com.example.settings.data.SettingsTestData.getThemeConfigUiModel
import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherApp.feature.settings.publicApi.model.UnitOfMeasurement
import com.example.weatherapp.feature.settings.presentation.mapper.SettingsUiModelMapper
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class SettingsUiModelMapperTest {

    private val settingsUiModelMapper = SettingsUiModelMapper()

    @ParameterizedTest
    @EnumSource(ThemeType::class)
    fun `WHEN selected theme is provided THEN return correct ThemeConfigUiModel`(selectedTheme: ThemeType) {
        // Act
        val themeConfigUiModel = settingsUiModelMapper.toThemeConfigUiModel(selectedTheme)

        // Verify
        val expectedThemeConfigUiModel = getThemeConfigUiModel(selectedTheme)
        themeConfigUiModel shouldEqual expectedThemeConfigUiModel
    }

    @ParameterizedTest
    @EnumSource(UnitOfMeasurement::class)
    fun `WHEN selected unit of measurement is provided THEN return correct UnitOfMeasurementConfigUiModel`(selectedUnit: UnitOfMeasurement) {
        // Act
        val unitOfMeasurementConfigUiModel = settingsUiModelMapper.toUnitConfigUiModel(selectedUnit)

        // Verify
        val expectedUnitOfMeasurementConfigUiModel = getMeasurementConfigUiModel(selectedUnit)
        unitOfMeasurementConfigUiModel shouldEqual expectedUnitOfMeasurementConfigUiModel
    }
}
