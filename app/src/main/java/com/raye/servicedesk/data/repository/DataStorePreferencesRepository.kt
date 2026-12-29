package com.raye.servicedesk.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.raye.servicedesk.domain.model.AppPreferences
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CardDensity
import com.raye.servicedesk.domain.model.DriverRecord
import com.raye.servicedesk.domain.model.ThemeMode
import com.raye.servicedesk.domain.model.ThemePreset
import com.raye.servicedesk.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.serviceDeskDataStore by preferencesDataStore(name = "service_desk_prefs")

@Singleton
class DataStorePreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : PreferencesRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CARD_DENSITY = stringPreferencesKey("card_density")
        val EXPRESSIVE_MOTION = booleanPreferencesKey("expressive_motion")
        val ACTIVE_TAB = stringPreferencesKey("active_tab")
        val SHOW_QUICK_ACTIONS = booleanPreferencesKey("show_quick_actions")
        val SAVED_DRIVERS = stringPreferencesKey("saved_drivers")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded")
    }

    override val preferences: Flow<AppPreferences> =
        context.serviceDeskDataStore.data.map { prefs ->
            val drivers = prefs[Keys.SAVED_DRIVERS]?.let { raw ->
                runCatching { json.decodeFromString<List<DriverRecord>>(raw) }.getOrDefault(
                    emptyList()
                )
            } ?: emptyList()

            AppPreferences(
                themePreset = prefs[Keys.THEME_PRESET]
                    ?.let { name -> ThemePreset.entries.firstOrNull { it.name == name } }
                    ?: ThemePreset.SIGNAL_MOTORSPORT,
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                    ?: ThemeMode.SYSTEM,
                cardDensity = prefs[Keys.CARD_DENSITY]
                    ?.let { name -> CardDensity.entries.firstOrNull { it.name == name } }
                    ?: CardDensity.HERO,
                useExpressiveMotion = prefs[Keys.EXPRESSIVE_MOTION] ?: true,
                activeTab = prefs[Keys.ACTIVE_TAB]
                    ?.let { code -> BoardSection.entries.firstOrNull { it.code == code } }
                    ?: BoardSection.NEEDS_ME,
                showQuickActionsOnCard = prefs[Keys.SHOW_QUICK_ACTIONS] ?: true,
                savedDrivers = drivers,
                hasSeeded = prefs[Keys.HAS_SEEDED] ?: false
            )
        }

    override suspend fun setThemePreset(preset: ThemePreset) {
        context.serviceDeskDataStore.edit { it[Keys.THEME_PRESET] = preset.name }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.serviceDeskDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setCardDensity(density: CardDensity) {
        context.serviceDeskDataStore.edit { it[Keys.CARD_DENSITY] = density.name }
    }

    override suspend fun setUseExpressiveMotion(enabled: Boolean) {
        context.serviceDeskDataStore.edit { it[Keys.EXPRESSIVE_MOTION] = enabled }
    }

    override suspend fun setActiveTab(section: BoardSection) {
        context.serviceDeskDataStore.edit { it[Keys.ACTIVE_TAB] = section.code }
    }

    override suspend fun setShowQuickActions(show: Boolean) {
        context.serviceDeskDataStore.edit { it[Keys.SHOW_QUICK_ACTIONS] = show }
    }

    override suspend fun saveDriver(name: String, phone: String) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        if (cleanName.isEmpty() && cleanPhone.isEmpty()) return
        context.serviceDeskDataStore.edit { prefs ->
            val existing = prefs[Keys.SAVED_DRIVERS]?.let { raw ->
                runCatching { json.decodeFromString<List<DriverRecord>>(raw) }.getOrDefault(
                    emptyList()
                )
            } ?: emptyList()

            val updated = (existing.filterNot {
                (cleanName.isNotEmpty() && it.name.equals(cleanName, ignoreCase = true)) ||
                        (cleanPhone.isNotEmpty() && it.phone == cleanPhone)
            } + DriverRecord(cleanName, cleanPhone)).distinct()

            prefs[Keys.SAVED_DRIVERS] = json.encodeToString(updated)
        }
    }

    override suspend fun removeDriver(name: String, phone: String) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        context.serviceDeskDataStore.edit { prefs ->
            val existing = prefs[Keys.SAVED_DRIVERS]?.let { raw ->
                runCatching { json.decodeFromString<List<DriverRecord>>(raw) }.getOrDefault(
                    emptyList()
                )
            } ?: emptyList()

            val updated = existing.filterNot {
                it.name.equals(cleanName, ignoreCase = true) && it.phone == cleanPhone
            }
            prefs[Keys.SAVED_DRIVERS] = json.encodeToString(updated)
        }
    }

    override suspend fun setHasSeeded(seeded: Boolean) {
        context.serviceDeskDataStore.edit { it[Keys.HAS_SEEDED] = seeded }
    }
}
