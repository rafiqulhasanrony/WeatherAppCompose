package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.baseapp.core.navigation.EntryProviderInstaller
import com.example.weatherapp.MainUiState.Loading.shouldKeepSplashScreen
import com.example.weatherapp.MainUiState.Loading.shouldUseDarkTheme
import com.example.weatherapp.MainUiState.Loading.shouldUseDynamicColor
import com.example.weatherapp.core.designsystem.component.AppBackground
import com.example.weatherapp.core.designsystem.theme.AppTheme
import com.example.weatherapp.navigation.WeatherAppNavDisplay
import com.example.weatherapp.utils.LocalSnackbarHostState
import com.example.weatherapp.utils.isSystemInDarkTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var entryProviderInstaller: Set<@JvmSuppressWildcards EntryProviderInstaller>

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // We keep this as a mutable state, so that we can track changes inside the composition.
        // This allows us to react to dark/light mode changes.
        var themeSettings by mutableStateOf(
            ThemeSettings(
                isDarkTheme = resources.configuration.isSystemInDarkTheme,
                isDynamicThemeEnabled = false,
            ),
        )
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    isSystemInDarkTheme(),
                    viewModel.uiState,
                ) { isSystemInDarkTheme, uiState ->
                    ThemeSettings(
                        isDarkTheme = uiState.shouldUseDarkTheme(isSystemInDarkTheme),
                        isDynamicThemeEnabled = uiState.shouldUseDynamicColor(),
                    )
                }.onEach { themeSettings = it }
                    .map { it.isDarkTheme }
                    .distinctUntilChanged()
                    .collect { darkTheme ->
                        // This enables edge-to-edge drawing and makes the system bar icon style follow app theme state
                        // instead of following the device configuration. we manually resolve whether or not to show
                        // dark theme in status bar using uiState, since it can be different
                        // than the configuration's dark theme value based on the user preference.
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.auto(
                                lightScrim = android.graphics.Color.TRANSPARENT,
                                darkScrim = android.graphics.Color.TRANSPARENT,
                            ) { darkTheme },
                        )
                    }
            }
        }

        // Keep the splash screen on-screen until the UI state is loaded. This condition is
        // evaluated each time the app needs to be redrawn so it should be fast to avoid blocking
        // the UI.
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value.shouldKeepSplashScreen() }
        setContent {
            val isOffline by viewModel.isOffline.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            AppTheme(
                isDarkTheme = themeSettings.isDarkTheme,
                isDynamicTheme = themeSettings.isDynamicThemeEnabled,
            ) {
                CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
                    AppBackground {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onBackground,
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            contentWindowInsets = WindowInsets(0),
                        ) { paddingValues ->
                            OfflineSnackbarEffect(isOffline = isOffline)
                            WeatherAppNavDisplay(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingValues),
                                entryInstallers = entryProviderInstaller,
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun OfflineSnackbarEffect(isOffline: Boolean) {
        val snackbarHostState = LocalSnackbarHostState.current
        val offlineMessage = stringResource(R.string.no_internet_connection)
        val backOnlineMessage = stringResource(R.string.back_online)
        val wasOffline = rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(isOffline) {
            when {
                isOffline -> {
                    wasOffline.value = true
                    snackbarHostState.showSnackbar(
                        message = offlineMessage,
                        duration = SnackbarDuration.Indefinite,
                    )
                }

                wasOffline.value -> {
                    snackbarHostState.showSnackbar(
                        message = backOnlineMessage,
                        duration = SnackbarDuration.Short,
                    )
                    wasOffline.value = false
                }
            }
        }
    }
}

data class ThemeSettings(
    val isDarkTheme: Boolean,
    val isDynamicThemeEnabled: Boolean,
)
