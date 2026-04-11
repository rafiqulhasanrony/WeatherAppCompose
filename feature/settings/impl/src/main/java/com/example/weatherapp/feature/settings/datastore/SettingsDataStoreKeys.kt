package com.example.weatherapp.feature.settings.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object SettingsDataStoreKeys {
    val DYNAMIC_THEME_PREF_KEY = booleanPreferencesKey(Keys.DYNAMIC_THEME)
    val THEME_PREF_KEY = stringPreferencesKey(Keys.THEME_MODE)
    val MEASUREMENT_UNIT_PREF_KEY = stringPreferencesKey(Keys.MEASUREMENT_UNIT)
}
