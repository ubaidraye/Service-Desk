package com.raye.servicedesk.domain.model

enum class ThemePreset(
    val displayName: String,
    val subtitle: String,
    val supportsDynamicColor: Boolean = false
) {
    SIGNAL_MOTORSPORT("Signal Red", "Motorsport job-control board"),
    HONDA_COBALT("Cobalt Bay", "Crisp Honda workshop precision blue"),
    PITLANE_AMBER("Pitlane Amber", "Warm racing ochre contrast"),
    GARAGE_FOREST("Garage Emerald", "Calm technical mineral teal"),
    CARBON_VIOLET("Bodyshop Plum", "Custom studio violet tones"),
    DYNAMIC("Wallpaper", "Matches your device colours", supportsDynamicColor = true)
}

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class CardDensity(val displayName: String, val subtitle: String) {
    HERO("Showroom", "Large plate & colour header"),
    COMPACT("Compact", "Dense board for busy shifts")
}

data class AppPreferences(
    val themePreset: ThemePreset = ThemePreset.SIGNAL_MOTORSPORT,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val cardDensity: CardDensity = CardDensity.HERO,
    val useExpressiveMotion: Boolean = true,
    val activeTab: BoardSection = BoardSection.NEEDS_ME,
    val showQuickActionsOnCard: Boolean = true,
    val savedDrivers: List<DriverRecord> = emptyList(),
    val hasSeeded: Boolean = false
)
