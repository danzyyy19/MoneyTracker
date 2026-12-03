package com.danzyyy.moneytracker.data.local

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.domain.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "money_tracker_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class UserPrefs(
    val displayName: String = "Pengguna",
    val ledgerSubtitle: String = "Kas Pribadi",
    val currencySymbol: String = "Rp",
    val palette: AppPalette = AppPalette.ONYX,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val cycleStartDay: Int = 1,
    val hideAmounts: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val biometricPromptShown: Boolean = false,
    val showQuickActionsOnHome: Boolean = true,
    val showBudgetOnHome: Boolean = true,
    val homeQuickActions: List<QuickActionId> = QuickActionId.DEFAULT_HOME,
    val homePinnedFacilityIds: List<String> = emptyList(),
    val homeBudgetCategoryIds: List<String> = emptyList(),
    val weeklyAutoBackupEnabled: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val autoDownloadUpdates: Boolean = false,
    val billRemindersEnabled: Boolean = true
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val LEDGER_SUBTITLE = stringPreferencesKey("ledger_subtitle")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val PALETTE = stringPreferencesKey("palette")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CYCLE_START_DAY = intPreferencesKey("cycle_start_day")
        val HIDE_AMOUNTS = booleanPreferencesKey("hide_amounts")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val BIOMETRIC_PROMPT_SHOWN = booleanPreferencesKey("biometric_prompt_shown")
        val SHOW_QUICK_HOME = booleanPreferencesKey("show_quick_home")
        val SHOW_BUDGET_HOME = booleanPreferencesKey("show_budget_home")
        val HOME_QUICK_ACTIONS = stringPreferencesKey("home_quick_actions")
        val HOME_PINNED_FACILITIES = stringPreferencesKey("home_pinned_facilities")
        val HOME_BUDGET_CATEGORIES = stringPreferencesKey("home_budget_categories")
        val WEEKLY_AUTO_BACKUP = booleanPreferencesKey("weekly_auto_backup")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val AUTO_DOWNLOAD_UPDATES = booleanPreferencesKey("auto_download_updates")
        val BILL_REMINDERS_ENABLED = booleanPreferencesKey("bill_reminders_enabled")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        val parsedActions = prefs[Keys.HOME_QUICK_ACTIONS]
            ?.split(",")
            ?.mapNotNull { name -> runCatching { QuickActionId.valueOf(name.trim()) }.getOrNull() }
            ?.filter { it != QuickActionId.BACKUP }
            ?.distinct()
            ?.takeIf { it.isNotEmpty() }
            ?: QuickActionId.DEFAULT_HOME

        val parsedPinnedFacilities = prefs[Keys.HOME_PINNED_FACILITIES]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinct()
            ?.take(2)
            ?: emptyList()

        val parsedHomeBudgets = prefs[Keys.HOME_BUDGET_CATEGORIES]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinct()
            ?: emptyList()

        UserPrefs(
            displayName = prefs[Keys.DISPLAY_NAME]?.takeIf { it.isNotBlank() } ?: "Pengguna",
            ledgerSubtitle = prefs[Keys.LEDGER_SUBTITLE]?.takeIf { it.isNotBlank() } ?: "Kas Pribadi",
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL]?.takeIf { it.isNotBlank() } ?: "Rp",
            palette = prefs[Keys.PALETTE]?.let { runCatching { AppPalette.valueOf(it) }.getOrNull() } ?: AppPalette.ONYX,
            themePreference = prefs[Keys.THEME_MODE]?.let { runCatching { ThemePreference.valueOf(it) }.getOrNull() } ?: ThemePreference.SYSTEM,
            cycleStartDay = (prefs[Keys.CYCLE_START_DAY] ?: 1).coerceIn(1, 28),
            hideAmounts = prefs[Keys.HIDE_AMOUNTS] ?: false,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            biometricPromptShown = prefs[Keys.BIOMETRIC_PROMPT_SHOWN] ?: false,
            showQuickActionsOnHome = prefs[Keys.SHOW_QUICK_HOME] ?: true,
            showBudgetOnHome = prefs[Keys.SHOW_BUDGET_HOME] ?: true,
            homeQuickActions = parsedActions,
            homePinnedFacilityIds = parsedPinnedFacilities,
            homeBudgetCategoryIds = parsedHomeBudgets,
            weeklyAutoBackupEnabled = prefs[Keys.WEEKLY_AUTO_BACKUP] ?: false,
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            autoDownloadUpdates = prefs[Keys.AUTO_DOWNLOAD_UPDATES] ?: false,
            billRemindersEnabled = prefs[Keys.BILL_REMINDERS_ENABLED] ?: true
        )
    }

    suspend fun setProfile(displayName: String, ledgerSubtitle: String) {
        context.dataStore.edit {
            it[Keys.DISPLAY_NAME] = displayName.trim().ifEmpty { "Pengguna" }
            it[Keys.LEDGER_SUBTITLE] = ledgerSubtitle.trim().ifEmpty { "Kas Pribadi" }
        }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit {
            it[Keys.CURRENCY_SYMBOL] = symbol.trim().ifEmpty { "Rp" }
        }
    }

    suspend fun setPalette(palette: AppPalette) {
        context.dataStore.edit { it[Keys.PALETTE] = palette.name }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME_MODE] = theme.name }
    }

    suspend fun setCycleStartDay(day: Int) {
        context.dataStore.edit { it[Keys.CYCLE_START_DAY] = day.coerceIn(1, 28) }
    }

    suspend fun setHideAmounts(hidden: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_AMOUNTS] = hidden }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.BIOMETRIC_LOCK] = enabled
            it[Keys.BIOMETRIC_PROMPT_SHOWN] = true
        }
    }

    suspend fun setBiometricPromptShown() {
        context.dataStore.edit { it[Keys.BIOMETRIC_PROMPT_SHOWN] = true }
    }

    suspend fun setHomeQuickActions(actions: List<QuickActionId>) {
        val clean = actions.filter { it != QuickActionId.BACKUP }.distinct().ifEmpty { QuickActionId.DEFAULT_HOME }
        context.dataStore.edit { it[Keys.HOME_QUICK_ACTIONS] = clean.joinToString(",") { a -> a.name } }
    }

    suspend fun setHomePinnedFacilityIds(facilityIds: List<String>) {
        val clean = facilityIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(2)
        context.dataStore.edit { it[Keys.HOME_PINNED_FACILITIES] = clean.joinToString(",") }
    }

    suspend fun setHomeBudgetCategoryIds(categoryIds: List<String>) {
        val clean = categoryIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        context.dataStore.edit { it[Keys.HOME_BUDGET_CATEGORIES] = clean.joinToString(",") }
    }

    suspend fun setWeeklyAutoBackupEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WEEKLY_AUTO_BACKUP] = enabled }
    }

    suspend fun setShowQuickActionsOnHome(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_QUICK_HOME] = show }
    }

    suspend fun setShowBudgetOnHome(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_BUDGET_HOME] = show }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    }

    suspend fun setAutoDownloadUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_DOWNLOAD_UPDATES] = enabled }
    }

    suspend fun setBillRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BILL_REMINDERS_ENABLED] = enabled }
    }
}
