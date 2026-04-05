package com.example.settings

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.example.baseapp.core.testing.getResourceString
import com.example.settings.fake.FakeSettingsRepository
import com.example.weatherApp.feature.settings.publicApi.R.string
import com.example.weatherapp.core.designsystem.component.APPLIST_TITLE_WITH_SWITCH_TEST_TAG
import com.example.weatherapp.core.designsystem.component.AppBackground
import com.example.weatherapp.core.designsystem.component.SEGMENTED_BUTTON_TEST_TAG
import com.example.weatherapp.core.designsystem.foundation.TAG_TEST_TAG
import com.example.weatherapp.core.designsystem.theme.AppTheme
import com.example.weatherapp.core.ui.APP_STANDARD_TOOLBAR_TEST_TAG
import com.example.weatherapp.feature.settings.domain.repository.SettingsRepository
import com.example.weatherapp.feature.settings.presentation.SettingsScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class SettingsScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val fakeRepository get() = settingsRepository as FakeSettingsRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    /*
     *   Test spec
     *   name: screen launch correctly and theme and unit related view should be visible correctly
     *   steps:
     *       - [Action] launch setting screen
     *       - [Assert] toolbar should be visible with correct title
     *       - [Assert] theme section should be visible with correct title and selection
     *       - [Assert] unit of measurement section should be visible with correct title and selection
     */
    @Test
    fun GIVEM_default_ui_state_THEN_verify_default_state() {
        launchSettingsScreen()

        // verify toolbar
        composeRule.onNode(hasTestTag(APP_STANDARD_TOOLBAR_TEST_TAG)).assertExists()
        composeRule.onNode(hasText(getResourceString(string.feature_settings_public_api_toolbar_title))).assertExists()

        // verify dynamic theme state
        composeRule.onNode(hasText(getResourceString(string.feature_settings_public_api_title_dynamic_theme)))
            .assertExists()
        composeRule.onNode(hasTestTag(APPLIST_TITLE_WITH_SWITCH_TEST_TAG)).assertIsOff()

        // verify theme section
        verifySettingsItem(
            title = getResourceString(string.feature_settings_public_api_title_current_theme),
            selectedItem = getResourceString(string.feature_settings_public_api_theme_system),
            unselectedItem = getResourceString(string.feature_settings_public_api_theme_light),
            unselectedItem2 = getResourceString(string.feature_settings_public_api_theme_dark),
        )

        // verify unit of measurement section
        verifySettingsItem(
            title = getResourceString(string.feature_settings_public_api_title_unit_of_measurement),
            selectedItem = getResourceString(string.feature_settings_public_api_measurement_unit_metric),
            unselectedItem = getResourceString(string.feature_settings_public_api_measurement_unit_imperial),
            unselectedItem2 = null,
        )
    }

    /*
     *   Test spec
     *   name: screen launch correctly and check dynamic theme state
     *   steps:
     *       - [Action] launch setting screen
     *       - [Action] click on dynamic theme switch
     *       - [Assert] dynamic theme switch should be on
     */
    @Test
    fun GIVEN_dynmic_theme_is_disabled_WHEN_pressed_THEN_show_dynamic_theme_is_enabled() {
        launchSettingsScreen()

        composeRule
            .onNode(hasText(getResourceString(string.feature_settings_public_api_title_dynamic_theme)))
            .assertExists()

        composeRule.onNode(hasTestTag(APPLIST_TITLE_WITH_SWITCH_TEST_TAG)).assertIsOff().performClick()
        composeRule.onNode(hasTestTag(APPLIST_TITLE_WITH_SWITCH_TEST_TAG)).assertIsOn()
    }

    /*
     *   Test spec
     *   name: screen launch correctly and verify theme change
     *   steps:
     *       - [Action] launch setting screen
     *       - [Action] choose light theme
     *       - [Assert] light theme should be selected
     */
    @Test
    fun GIVEN_default_theme_is_system_WHEN_light_theme_selected_THEN_verify_light_theme_is_selected() {
        launchSettingsScreen()

        composeRule
            .onNode(hasText(getResourceString(string.feature_settings_public_api_theme_light)))
            .performClick()

        // verify light is selected
        verifySettingsItem(
            title = getResourceString(string.feature_settings_public_api_title_current_theme),
            selectedItem = getResourceString(string.feature_settings_public_api_theme_light),
            unselectedItem = getResourceString(string.feature_settings_public_api_theme_dark),
            unselectedItem2 = getResourceString(string.feature_settings_public_api_theme_system),
        )
    }

    /*
     *   Test spec
     *   name: screen launch correctly and verify unit of measurement change
     *   steps:
     *       - [Action] launch setting screen
     *       - [Action] choose Imperial Unit
     *       - [Assert] Imperial should be selected
     */
    @Test
    fun GIVEN_default_unit_is_metric_WHEN_imperial_selected_THEN_verify_imperial_unit_is_selected() {
        launchSettingsScreen()

        composeRule
            .onNode(hasText(getResourceString(string.feature_settings_public_api_measurement_unit_imperial)))
            .performClick()

        // verify light is selected
        verifySettingsItem(
            title = getResourceString(string.feature_settings_public_api_title_unit_of_measurement),
            selectedItem = getResourceString(string.feature_settings_public_api_measurement_unit_imperial),
            unselectedItem = getResourceString(string.feature_settings_public_api_measurement_unit_metric),
            unselectedItem2 = null,
        )
    }

    private fun launchSettingsScreen() {
        composeRule.setContent {
            AppTheme {
                AppBackground {
                    SettingsScreen(onBackPress = {})
                }
            }
        }
    }

    private fun verifySettingsItem(
        title: String,
        selectedItem: String,
        unselectedItem: String,
        unselectedItem2: String?,
    ) {
        // verify title
        composeRule.onNode(hasText(title))
            .assertExists()
        // selected tag
        composeRule
            .onAllNodesWithText(selectedItem)
            .filter(hasTestTag(TAG_TEST_TAG))
            .onFirst()
            .assertExists()
        // selected segmented item
        composeRule
            .onAllNodesWithText(selectedItem)
            .filter(hasTestTag(SEGMENTED_BUTTON_TEST_TAG))
            .onFirst()
            .assertIsSelected()

        // unselected segmented item
        composeRule.onNode(hasText(unselectedItem)).assertIsNotSelected()
        unselectedItem2?.let {
            composeRule.onNode(hasText(unselectedItem2)).assertIsNotSelected()
        }
    }
}
