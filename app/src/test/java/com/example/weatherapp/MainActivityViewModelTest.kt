package com.example.weatherapp

import app.cash.turbine.test
import com.example.baseapp.core.network.utils.NetworkMonitor
import com.example.baseapp.core.testing.MainDispatcherExtension
import com.example.baseapp.core.testing.shouldEqual
import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherapp.feature.settings.domain.repository.SettingsReader
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.ValueSource

@ExtendWith(MainDispatcherExtension::class)
class MainActivityViewModelTest {
    private val mockSettingsReader = mockk<SettingsReader>()
    private val mockNetworkMonitor = mockk<NetworkMonitor>()

    private lateinit var viewmodel: MainActivityViewModel

    private lateinit var dynamicThemeEnabledFlow: MutableStateFlow<Boolean>
    private lateinit var themeTypeFlow: MutableStateFlow<ThemeType>
    private lateinit var isOnlineFlow: MutableStateFlow<Boolean>

    @BeforeEach
    fun setUp() {
        dynamicThemeEnabledFlow = MutableStateFlow(false)
        themeTypeFlow = MutableStateFlow(ThemeType.System)
        isOnlineFlow = MutableStateFlow(true)

        every { mockSettingsReader.observeDynamicThemeEnabled() } returns dynamicThemeEnabledFlow
        every { mockSettingsReader.observeThemeType() } returns themeTypeFlow
        every { mockNetworkMonitor.isOnline } returns isOnlineFlow

        viewmodel = MainActivityViewModel(mockSettingsReader, mockNetworkMonitor)
    }

    @ParameterizedTest()
    @ValueSource(booleans = [true, false, true])
    fun `WHEN network state is provided THEN emit offline state`(isOnline: Boolean) = runTest {
        isOnlineFlow.emit(isOnline)

        viewmodel.isOffline.test {
            awaitItem() shouldEqual !isOnline

            cancelAndIgnoreRemainingEvents()
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = [false, true, false])
    fun `WHEN dynamic theme state is provided THEN emit correct ui state`(isEnabled: Boolean) = runTest {
        dynamicThemeEnabledFlow.emit(isEnabled)

        viewmodel.uiState.test {
            awaitItem() shouldEqual MainUiState.Success(isDynamicThemeEnabled = isEnabled, selectedTheme = ThemeType.System)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @ParameterizedTest
    @EnumSource(ThemeType::class)
    fun `WHEN theme type is provided THEN emit correct ui state`(type: ThemeType) = runTest {
        themeTypeFlow.emit(type)

        viewmodel.uiState.test {
            awaitItem() shouldEqual MainUiState.Success(isDynamicThemeEnabled = false, selectedTheme = type)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
