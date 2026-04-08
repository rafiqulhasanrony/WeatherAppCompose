package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.baseapp.core.navigation.EntryProviderInstaller
import com.example.weatherApp.feature.settings.publicApi.model.ThemeType
import com.example.weatherapp.MainUiState.Loading.shouldKeepSplashScreen
import com.example.weatherapp.core.designsystem.component.AppBackground
import com.example.weatherapp.core.designsystem.theme.AppTheme
import com.example.weatherapp.navigation.WeatherAppNavDisplay
import com.example.weatherapp.utils.LocalSnackbarHostState
import com.example.weatherapp.utils.isSystemInDarkThemeFlow
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    isSystemInDarkThemeFlow(),
                    viewModel.uiState,
                ) { isSystemDark, state ->
                    resolveThemeSettings(state, isSystemDark).isDarkTheme
                }
                    .distinctUntilChanged()
                    .collect { darkTheme ->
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
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isOffline by viewModel.isOffline.collectAsStateWithLifecycle()

            val isSystemDark = isSystemInDarkTheme()
            val themeSettings = remember(uiState, isSystemDark) {
                resolveThemeSettings(uiState, isSystemDark)
            }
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
        val message = stringResource(R.string.no_internet_connection)

        LaunchedEffect(isOffline) {
            if (isOffline) {
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Indefinite,
                )
            }
        }
    }
}

data class ThemeSettings(
    val isDarkTheme: Boolean,
    val isDynamicThemeEnabled: Boolean,
)

fun resolveThemeSettings(
    uiState: MainUiState,
    isSystemDark: Boolean,
): ThemeSettings = when (uiState) {
    MainUiState.Loading -> ThemeSettings(
        isDarkTheme = isSystemDark,
        isDynamicThemeEnabled = false,
    )
    is MainUiState.Success -> ThemeSettings(
        isDarkTheme = when (uiState.selectedTheme) {
            ThemeType.Dark -> true
            ThemeType.Light -> false
            ThemeType.System -> isSystemDark
        },
        isDynamicThemeEnabled = uiState.isDynamicThemeEnabled,
    )
}
