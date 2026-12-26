package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "raastasafe_prefs")

data class AppPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val citizenDarkMode: Boolean = false,
    val adminLightMode: Boolean = false,
    val privacyApproximateLocation: Boolean = true,
    val currentUserId: String = "",
    val hasSeenWelcome: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val CITIZEN_DARK_MODE = booleanPreferencesKey("citizen_dark_mode")
        val ADMIN_LIGHT_MODE = booleanPreferencesKey("admin_light_mode")
        val PRIVACY_APPROX_LOCATION = booleanPreferencesKey("privacy_approx_location")
        val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
        val HAS_SEEN_WELCOME = booleanPreferencesKey("has_seen_welcome")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.EN.code
        AppPreferences(
            language = if (langCode == AppLanguage.UR.code) AppLanguage.UR else AppLanguage.EN,
            citizenDarkMode = prefs[Keys.CITIZEN_DARK_MODE] ?: false,
            adminLightMode = prefs[Keys.ADMIN_LIGHT_MODE] ?: false,
            privacyApproximateLocation = prefs[Keys.PRIVACY_APPROX_LOCATION] ?: true,
            currentUserId = prefs[Keys.CURRENT_USER_ID] ?: "",
            hasSeenWelcome = prefs[Keys.HAS_SEEN_WELCOME] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setCitizenDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CITIZEN_DARK_MODE] = enabled }
    }

    suspend fun setAdminLightMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADMIN_LIGHT_MODE] = enabled }
    }

    suspend fun setPrivacyApproximateLocation(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_APPROX_LOCATION] = enabled }
    }

    suspend fun setCurrentUserId(userId: String) {
        context.dataStore.edit { it[Keys.CURRENT_USER_ID] = userId }
    }

    suspend fun setHasSeenWelcome(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_WELCOME] = seen }
    }
}
