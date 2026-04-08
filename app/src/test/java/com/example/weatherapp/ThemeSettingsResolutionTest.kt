package com.example.weatherapp

import com.example.baseapp.core.testing.shouldEqual
import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeSettingsResolutionTest {
    class ThemeResolutionTest {
        @Test
        fun `WHEN loading state THEN dynamic theme is disabled`() {
            resolveThemeSettings(MainUiState.Loading, isSystemDark = true) shouldEqual ThemeSettings(isDarkTheme = true, isDynamicThemeEnabled = false)
        }

        @Test fun `WHEN user select dark theme THEN Dark overrides system Light`() {
            val state = MainUiState.Success(
                isDynamicThemeEnabled = false,
                selectedTheme = ThemeType.Dark,
            )
            assertTrue(resolveThemeSettings(state, isSystemDark = false).isDarkTheme)
        }

        @Test fun `WHEN user select System Theme THEN System theme follows device setting`() {
            val state = MainUiState.Success(
                isDynamicThemeEnabled = true,
                selectedTheme = ThemeType.System,
            )
            assertFalse(resolveThemeSettings(state, isSystemDark = false).isDarkTheme)
            assertTrue(resolveThemeSettings(state, isSystemDark = true).isDarkTheme)
        }
    }
}
