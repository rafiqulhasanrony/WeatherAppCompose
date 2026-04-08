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
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainDispatcherExtension::class)
class MainActivityViewModelTest{
    private val mockSettingsReader = mockk<SettingsReader>()
    private val mockNetworkMonitor = mockk<NetworkMonitor>()

    private lateinit var viewmodel: MainActivityViewModel

    private lateinit var dynamicThemeEnabled: MutableStateFlow<Boolean>
    private lateinit var themeType: MutableStateFlow<ThemeType>
    private lateinit var isOnline: MutableStateFlow<Boolean>

    @BeforeEach
    fun setUp(){
        dynamicThemeEnabled = MutableStateFlow(false)
        themeType = MutableStateFlow(ThemeType.System)
        isOnline = MutableStateFlow(true)

        every { mockSettingsReader.observeDynamicThemeEnabled() } returns dynamicThemeEnabled
        every { mockSettingsReader.observeThemeType() } returns themeType
        every { mockNetworkMonitor.isOnline } returns isOnline

        viewmodel = MainActivityViewModel(mockSettingsReader, mockNetworkMonitor)

    }

    @Test
    fun `WHEN network state is provided THEN emit offline state`() = runTest {

        viewmodel.isOffline.test {
            awaitItem() shouldEqual  false

            isOnline.emit(false)
            awaitItem() shouldEqual  true

            isOnline.emit(true)
            awaitItem() shouldEqual  false

            cancelAndIgnoreRemainingEvents()
        }
    }


}
