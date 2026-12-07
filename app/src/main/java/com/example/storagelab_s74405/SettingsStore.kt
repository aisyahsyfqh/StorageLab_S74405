package com.example.storagelab_s74405

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.SharedPreferencesMigration

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "app_prefs"))
    }
)

object Keys {
    val NAME = stringPreferencesKey("name")
    val AGE = intPreferencesKey("age")
    val DARK = booleanPreferencesKey("dark")
    val FONT_SIZE = intPreferencesKey("font_size")
}