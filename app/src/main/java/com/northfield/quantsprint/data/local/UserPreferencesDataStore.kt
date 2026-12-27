package com.northfield.quantsprint.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.quantsprint.domain.model.OperationBucket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val Context.quantSprintDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "quant_sprint_prefs",
)

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val autoSubmitExact: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val dynamicColorEnabled: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val defaultDurationSeconds: Int = 60,
    val proPreviewEnabled: Boolean = false,
    val billingOwnedPro: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val adaptiveScores: Map<OperationBucket, Int> = emptyMap(),
) {
    val isProEffective: Boolean
        get() = billingOwnedPro || proPreviewEnabled
}

class UserPreferencesDataStore(private val context: Context) {
    private object Keys {
        val AUTO_SUBMIT = booleanPreferencesKey("auto_submit_exact")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_DURATION = intPreferencesKey("default_duration_s")
        val PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val BILLING_PRO = booleanPreferencesKey("billing_owned_pro")
        val LAST_SYNCED = longPreferencesKey("last_synced_epoch_ms")
        val ADAPTIVE_SCORES = stringPreferencesKey("adaptive_scores_json")
    }

    private val json = Json { ignoreUnknownKeys = true }

    val preferencesFlow: Flow<UserPreferences> = context.quantSprintDataStore.data.map { prefs ->
        val theme = ThemePreference.entries.firstOrNull {
            it.name == prefs[Keys.THEME_MODE]
        } ?: ThemePreference.SYSTEM
        val adaptiveMap = prefs[Keys.ADAPTIVE_SCORES]?.let { raw ->
            runCatching {
                json.decodeFromString<Map<String, Int>>(raw)
                    .mapNotNull { (k, v) ->
                        OperationBucket.entries.firstOrNull { it.id == k }?.let { it to v }
                    }
                    .toMap()
            }.getOrDefault(emptyMap())
        } ?: emptyMap()

        UserPreferences(
            autoSubmitExact = prefs[Keys.AUTO_SUBMIT] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            themePreference = theme,
            defaultDurationSeconds = prefs[Keys.DEFAULT_DURATION] ?: 60,
            proPreviewEnabled = prefs[Keys.PRO_PREVIEW] ?: false,
            billingOwnedPro = prefs[Keys.BILLING_PRO] ?: false,
            lastSyncedEpochMs = prefs[Keys.LAST_SYNCED] ?: 0L,
            adaptiveScores = adaptiveMap,
        )
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setAutoSubmitExact(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.AUTO_SUBMIT] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setThemePreference(theme: ThemePreference) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.THEME_MODE] = theme.name }
    }

    suspend fun setDefaultDurationSeconds(seconds: Int) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.DEFAULT_DURATION] = seconds }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.PRO_PREVIEW] = enabled }
    }

    suspend fun setBillingOwnedPro(owned: Boolean) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.BILLING_PRO] = owned }
    }

    suspend fun setLastSyncedEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        context.quantSprintDataStore.edit { it[Keys.LAST_SYNCED] = epochMs }
    }

    suspend fun updateAdaptiveScores(scores: Map<OperationBucket, Int>) = withContext(Dispatchers.IO) {
        val rawMap = scores.mapKeys { it.key.id }
        context.quantSprintDataStore.edit {
            it[Keys.ADAPTIVE_SCORES] = json.encodeToString(rawMap)
        }
    }
}
