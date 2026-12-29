package uk.org.ndovu.valuedash.data.pref

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import uk.org.ndovu.valuedash.ui.theme.ThemeMode
import uk.org.ndovu.valuedash.ui.util.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "valuedash_user_prefs")

data class UserSettings(
    val alias: String,
    val trustScore: Int,
    val editsToday: Int,
    val themeMode: ThemeMode,
    val appLanguage: AppLanguage,
    val fuelConsumptionL100km: Float,
    val fuelPricePerLiter: Float,
    val total30DaySavings: Float
)

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private val KEY_ALIAS = stringPreferencesKey("user_alias")
        private val KEY_TRUST_SCORE = intPreferencesKey("trust_score")
        private val KEY_DAILY_EDITS = intPreferencesKey("daily_edits")
        private val KEY_LAST_EDIT_DATE = stringPreferencesKey("last_edit_date")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")
        private val KEY_FUEL_CONSUMPTION = floatPreferencesKey("fuel_consumption")
        private val KEY_FUEL_PRICE = floatPreferencesKey("fuel_price")
        private val KEY_30DAY_SAVINGS = floatPreferencesKey("rolling_30day_savings")
        private val KEY_BASKET_ITEMS = stringPreferencesKey("persistent_basket_items")
        private val KEY_SAVED_LISTS = stringPreferencesKey("saved_shopping_lists_json")
        private val KEY_TEAM_CODE = stringPreferencesKey("team_code")
    }

    /** Optional class / team code (counts towards team totals only). Empty = none. */
    val teamCodeFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[KEY_TEAM_CODE] ?: "" }

    suspend fun setTeamCode(code: String) {
        context.dataStore.edit { prefs -> prefs[KEY_TEAM_CODE] = code.trim().uppercase() }
    }

    val userBasketFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val saved = prefs[KEY_BASKET_ITEMS]
        if (saved != null) {
            if (saved.isBlank()) emptyList()
            else saved.split(",").map { it.trim() }.filter { it.isNotBlank() }
        } else {
            listOf("Eggs", "Chicken Breast", "Oats", "Milk")
        }
    }

    val savedShoppingListsFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_SAVED_LISTS]
        if (!raw.isNullOrBlank()) {
            raw.split("|||").map { it.trim() }.filter { it.isNotBlank() }
        } else {
            emptyList()
        }
    }

    suspend fun saveShoppingList(listName: String, items: List<String>) {
        if (items.isEmpty()) return
        context.dataStore.edit { prefs ->
            val existingRaw = prefs[KEY_SAVED_LISTS] ?: ""
            val existing = if (existingRaw.isNotBlank()) existingRaw.split("|||").toMutableList() else mutableListOf()
            val entry = "$listName:::${items.joinToString(",")}"
            // Replace if same name exists, else prepend
            existing.removeAll { it.startsWith("$listName:::") }
            existing.add(0, entry)
            prefs[KEY_SAVED_LISTS] = existing.joinToString("|||")
        }
    }

    suspend fun deleteSavedShoppingList(entry: String) {
        context.dataStore.edit { prefs ->
            val existingRaw = prefs[KEY_SAVED_LISTS] ?: ""
            val existing = if (existingRaw.isNotBlank()) existingRaw.split("|||").toMutableList() else mutableListOf()
            existing.remove(entry)
            prefs[KEY_SAVED_LISTS] = existing.joinToString("|||")
        }
    }

    suspend fun saveBasketItems(items: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_BASKET_ITEMS] = items.joinToString(",")
        }
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val alias = prefs[KEY_ALIAS] ?: generateRandomAlias()
        val trustScore = prefs[KEY_TRUST_SCORE] ?: 100
        val lastDate = prefs[KEY_LAST_EDIT_DATE] ?: ""
        val today = currentFormattedDate()
        val edits = if (lastDate == today) prefs[KEY_DAILY_EDITS] ?: 0 else 0

        val themeModeStr = prefs[KEY_THEME_MODE] ?: ThemeMode.LIGHT.name
        val themeMode = runCatching { ThemeMode.valueOf(themeModeStr) }.getOrDefault(ThemeMode.LIGHT)

        val langCode = prefs[KEY_APP_LANGUAGE] ?: AppLanguage.EN.code
        val appLanguage = AppLanguage.entries.find { it.code == langCode } ?: AppLanguage.EN

        val fuelConsumption = prefs[KEY_FUEL_CONSUMPTION] ?: 7.5f
        val fuelPrice = prefs[KEY_FUEL_PRICE] ?: 1.85f
        val savings = prefs[KEY_30DAY_SAVINGS] ?: 42.50f

        UserSettings(
            alias = alias,
            trustScore = trustScore,
            editsToday = edits,
            themeMode = themeMode,
            appLanguage = appLanguage,
            fuelConsumptionL100km = fuelConsumption,
            fuelPricePerLiter = fuelPrice,
            total30DaySavings = savings
        )
    }

    suspend fun ensureAliasInitialized(): String {
        var resultAlias = ""
        context.dataStore.edit { prefs ->
            val existing = prefs[KEY_ALIAS]
            if (existing.isNullOrEmpty()) {
                val newAlias = generateRandomAlias()
                prefs[KEY_ALIAS] = newAlias
                prefs[KEY_TRUST_SCORE] = 100
                prefs[KEY_DAILY_EDITS] = 0
                prefs[KEY_LAST_EDIT_DATE] = currentFormattedDate()
                resultAlias = newAlias
            } else {
                resultAlias = existing
            }
        }
        return resultAlias
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = language.code
        }
    }

    suspend fun updateVehicleSettings(fuelL100km: Float, fuelPrice: Float) {
        context.dataStore.edit { prefs ->
            prefs[KEY_FUEL_CONSUMPTION] = fuelL100km
            prefs[KEY_FUEL_PRICE] = fuelPrice
        }
    }

    suspend fun recordContributionEdit(): Boolean {
        var allowed = false
        context.dataStore.edit { prefs ->
            val today = currentFormattedDate()
            val lastDate = prefs[KEY_LAST_EDIT_DATE] ?: ""
            val count = if (lastDate == today) prefs[KEY_DAILY_EDITS] ?: 0 else 0

            if (count < 50) {
                prefs[KEY_DAILY_EDITS] = count + 1
                prefs[KEY_LAST_EDIT_DATE] = today
                allowed = true
            } else {
                allowed = false
            }
        }
        return allowed
    }

    suspend fun addSavings(amount: Float) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_30DAY_SAVINGS] ?: 0f
            prefs[KEY_30DAY_SAVINGS] = (current + amount).coerceAtLeast(0f)
        }
    }

    private fun generateRandomAlias(): String {
        val randomSuffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.ROOT)
        return "User_$randomSuffix"
    }

    private fun currentFormattedDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
