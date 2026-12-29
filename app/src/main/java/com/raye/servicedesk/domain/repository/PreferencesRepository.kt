package com.raye.servicedesk.domain.repository

import com.raye.servicedesk.domain.model.AppPreferences
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CardDensity
import com.raye.servicedesk.domain.model.ThemeMode
import com.raye.servicedesk.domain.model.ThemePreset
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<AppPreferences>
    suspend fun setThemePreset(preset: ThemePreset)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setCardDensity(density: CardDensity)
    suspend fun setUseExpressiveMotion(enabled: Boolean)
    suspend fun setActiveTab(section: BoardSection)
    suspend fun setShowQuickActions(show: Boolean)
    suspend fun saveDriver(name: String, phone: String)
    suspend fun removeDriver(name: String, phone: String)
    suspend fun setHasSeeded(seeded: Boolean)
}
