package ru.shevyrev.playlistmaker.data.preferences

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.searchHistoryDataStore by preferencesDataStore(
    name = "search_history_datastore"
)

val Context.themeSettingsDataStore by preferencesDataStore(
    name = "theme_settings_datastore"
)
