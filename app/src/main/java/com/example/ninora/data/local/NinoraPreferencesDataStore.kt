package com.example.ninora.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ninora.core.constants.NinoraConstants
import com.example.ninora.domain.model.AppPreferences
import com.example.ninora.domain.model.UserRole
import com.example.ninora.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = NinoraConstants.DATASTORE_NAME
)

@Singleton
class NinoraPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_ROLE = stringPreferencesKey("user_role")
        val LANGUAGE = stringPreferencesKey("language_code")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val VOICE_GUIDANCE = booleanPreferencesKey("voice_guidance")
        val SAMPLE_DATA_SEEDED = booleanPreferencesKey("sample_data_seeded")
    }

    override val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            userId = prefs[Keys.USER_ID] ?: "",
            userName = prefs[Keys.USER_NAME] ?: "",
            userRole = runCatching {
                UserRole.valueOf(prefs[Keys.USER_ROLE] ?: UserRole.ELDERLY.name)
            }.getOrDefault(UserRole.ELDERLY),
            languageCode = prefs[Keys.LANGUAGE] ?: NinoraConstants.DEFAULT_LANGUAGE,
            fontScaleMultiplier = prefs[Keys.FONT_SCALE] ?: NinoraConstants.DEFAULT_FONT_SCALE,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            voiceGuidanceEnabled = prefs[Keys.VOICE_GUIDANCE] ?: true,
            sampleDataSeeded = prefs[Keys.SAMPLE_DATA_SEEDED] ?: false
        )
    }

    override suspend fun setSession(userId: String, userName: String, role: UserRole) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USER_NAME] = userName
            prefs[Keys.USER_ROLE] = role.name
        }
    }

    override suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.USER_ID] = ""
            prefs[Keys.USER_NAME] = ""
        }
    }

    override suspend fun setLanguage(languageCode: String) {
        context.dataStore.edit { prefs -> prefs[Keys.LANGUAGE] = languageCode }
    }

    override suspend fun setFontScale(multiplier: Float) {
        context.dataStore.edit { prefs -> prefs[Keys.FONT_SCALE] = multiplier }
    }

    override suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.DARK_THEME] = enabled }
    }

    override suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.REDUCED_MOTION] = enabled }
    }

    override suspend fun setSampleDataSeeded(seeded: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.SAMPLE_DATA_SEEDED] = seeded }
    }
}
