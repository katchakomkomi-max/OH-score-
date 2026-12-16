package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.apiSettingsDataStore by preferencesDataStore(name = "football_data_settings")

class ApiKeyPreferences(private val context: Context) {
  private val apiKeyPref = stringPreferencesKey("football_data_api_key")

  val customApiKeyFlow: Flow<String> =
    context.apiSettingsDataStore.data.map { prefs -> prefs[apiKeyPref].orEmpty() }

  val effectiveApiKeyFlow: Flow<String> =
    customApiKeyFlow.map { customKey -> resolveEffectiveKey(customKey) }

  suspend fun saveCustomApiKey(key: String) {
    context.apiSettingsDataStore.edit { prefs -> prefs[apiKeyPref] = key.trim() }
  }

  suspend fun clearCustomApiKey() {
    context.apiSettingsDataStore.edit { prefs -> prefs.remove(apiKeyPref) }
  }

  companion object {
    private const val PLACEHOLDER_KEY = "YOUR_FOOTBALL_DATA_API_KEY"

    fun buildConfigApiKey(): String {
      val raw = BuildConfig.FOOTBALL_DATA_API_KEY.trim()
      return if (raw.isBlank() || raw == PLACEHOLDER_KEY) "" else raw
    }

    fun resolveEffectiveKey(customKey: String): String {
      val trimmedCustom = customKey.trim()
      if (trimmedCustom.isNotEmpty() && trimmedCustom != PLACEHOLDER_KEY) {
        return trimmedCustom
      }
      return buildConfigApiKey()
    }
  }
}
