package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "md_elite_prefs")

const val DEFAULT_ANNUAL_PRICE_LABEL = "$10 / 1 Year"
const val ONE_YEAR_UNLOCK_MILLIS = 365L * 24L * 60L * 60L * 1000L

private const val DEFAULT_OWNER_PASSWORD_HASH =
    "881c3c7ffd749bb37c8f7434b78cbec2f6daf82db90ef555756f602e2af0fd18"

fun hashOwnerPassword(raw: String): String {
    val bytes = java.security.MessageDigest
        .getInstance("SHA-256")
        .digest(raw.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

data class AppPreferences(
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val defaultCvLanguage: AppLanguage = AppLanguage.ENGLISH,
    val activeUserId: String = "local_user",
    val isDarkTheme: Boolean = true,
    val isAdminModeUnlocked: Boolean = false,
    val atsMinThreshold: Int = 75,
    val monetizationEnabled: Boolean = false,
    val subscriptionPriceLabel: String = DEFAULT_ANNUAL_PRICE_LABEL,
    val premiumExpiresAtMillis: Long = 0L,
    val ownerPinEnabled: Boolean = true,
    val ownerPasswordHash: String = DEFAULT_OWNER_PASSWORD_HASH
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val APP_LANG = stringPreferencesKey("app_language")
        val DEFAULT_CV_LANG = stringPreferencesKey("default_cv_language")
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ADMIN_UNLOCKED = booleanPreferencesKey("is_admin_unlocked")
        val ATS_THRESHOLD = intPreferencesKey("ats_threshold")
        val MONETIZATION_ENABLED = booleanPreferencesKey("monetization_enabled")
        val SUBSCRIPTION_PRICE_LABEL = stringPreferencesKey("subscription_price_label_v2")
        val PREMIUM_EXPIRES_AT_MILLIS = longPreferencesKey("premium_expires_at_millis")
        val OWNER_LOCK_ENABLED = booleanPreferencesKey("owner_lock_enabled_v2")
        val OWNER_PASSWORD_HASH = stringPreferencesKey("owner_password_hash_v2")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANG]),
            defaultCvLanguage = AppLanguage.fromCode(prefs[Keys.DEFAULT_CV_LANG]),
            activeUserId = prefs[Keys.ACTIVE_USER_ID] ?: "local_user",
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            isAdminModeUnlocked = prefs[Keys.ADMIN_UNLOCKED] ?: false,
            atsMinThreshold = prefs[Keys.ATS_THRESHOLD] ?: 75,
            monetizationEnabled = prefs[Keys.MONETIZATION_ENABLED] ?: false,
            subscriptionPriceLabel = prefs[Keys.SUBSCRIPTION_PRICE_LABEL] ?: DEFAULT_ANNUAL_PRICE_LABEL,
            premiumExpiresAtMillis = prefs[Keys.PREMIUM_EXPIRES_AT_MILLIS] ?: 0L,
            ownerPinEnabled = prefs[Keys.OWNER_LOCK_ENABLED] ?: true,
            ownerPasswordHash = prefs[Keys.OWNER_PASSWORD_HASH] ?: DEFAULT_OWNER_PASSWORD_HASH
        )
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANG] = language.code }
    }

    suspend fun setDefaultCvLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.DEFAULT_CV_LANG] = language.code }
    }

    suspend fun setActiveUserId(uid: String) {
        context.dataStore.edit { it[Keys.ACTIVE_USER_ID] = uid }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = isDark }
    }

    suspend fun setAdminUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.ADMIN_UNLOCKED] = unlocked }
    }

    suspend fun setAtsThreshold(threshold: Int) {
        context.dataStore.edit { it[Keys.ATS_THRESHOLD] = threshold.coerceIn(50, 95) }
    }

    suspend fun setMonetizationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MONETIZATION_ENABLED] = enabled }
    }

    suspend fun setSubscriptionPriceLabel(priceLabel: String) {
        val cleaned = priceLabel.trim().ifEmpty { DEFAULT_ANNUAL_PRICE_LABEL }
        context.dataStore.edit { it[Keys.SUBSCRIPTION_PRICE_LABEL] = cleaned }
    }

    suspend fun setPremiumExpiresAtMillis(expiresAtMillis: Long) {
        context.dataStore.edit { it[Keys.PREMIUM_EXPIRES_AT_MILLIS] = expiresAtMillis }
    }

    suspend fun setOwnerPasswordConfig(enabled: Boolean, newPlainPassword: String?) {
        context.dataStore.edit {
            it[Keys.OWNER_LOCK_ENABLED] = enabled
            if (!newPlainPassword.isNullOrBlank()) {
                it[Keys.OWNER_PASSWORD_HASH] = hashOwnerPassword(newPlainPassword.trim())
            }
        }
    }
}

