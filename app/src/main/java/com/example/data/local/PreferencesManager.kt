package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DemoSimulationSettings
import com.example.model.NotificationPreferences
import com.example.model.ThemeMode
import com.example.model.UserRole
import com.example.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kora_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val IS_VERIFIED = booleanPreferencesKey("is_verified")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_AVATAR = stringPreferencesKey("user_avatar")
        val USER_ROLE = stringPreferencesKey("user_role")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_COUPON = stringPreferencesKey("active_coupon")

        val PREF_PROMOS = booleanPreferencesKey("pref_promos")
        val PREF_ORDERS = booleanPreferencesKey("pref_orders")
        val PREF_ALERTS = booleanPreferencesKey("pref_alerts")
        val PREF_NOTICES = booleanPreferencesKey("pref_notices")

        val DEMO_OFFLINE = booleanPreferencesKey("demo_offline")
        val DEMO_SERVER_ERROR = booleanPreferencesKey("demo_server_error")
        val DEMO_SELLER_CONTROLS = booleanPreferencesKey("demo_seller_controls")
    }

    val userSession: Flow<UserSession> = context.dataStore.data.map { prefs ->
        val role = when (prefs[Keys.USER_ROLE]) {
            UserRole.SELLER.name -> UserRole.SELLER
            else -> UserRole.BUYER
        }
        UserSession(
            isOnboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            isGuest = prefs[Keys.IS_GUEST] ?: true,
            isVerified = prefs[Keys.IS_VERIFIED] ?: true,
            role = role,
            fullName = prefs[Keys.USER_NAME] ?: "Mateo Paredes",
            email = prefs[Keys.USER_EMAIL] ?: "mateo.paredes@kora.pe",
            phone = prefs[Keys.USER_PHONE] ?: "+51 987 654 321",
            avatarUri = prefs[Keys.USER_AVATAR]
        )
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[Keys.THEME_MODE]) {
            ThemeMode.DARK.name -> ThemeMode.DARK
            ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
            else -> ThemeMode.LIGHT
        }
    }

    val activeCouponCode: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_COUPON]?.takeIf { it.isNotBlank() }
    }

    val notificationPreferences: Flow<NotificationPreferences> = context.dataStore.data.map { prefs ->
        NotificationPreferences(
            promos = prefs[Keys.PREF_PROMOS] ?: true,
            orders = prefs[Keys.PREF_ORDERS] ?: true,
            productAlerts = prefs[Keys.PREF_ALERTS] ?: true,
            storeNotices = prefs[Keys.PREF_NOTICES] ?: true
        )
    }

    val demoSettings: Flow<DemoSimulationSettings> = context.dataStore.data.map { prefs ->
        DemoSimulationSettings(
            isOffline = prefs[Keys.DEMO_OFFLINE] ?: false,
            isServerError = prefs[Keys.DEMO_SERVER_ERROR] ?: false,
            isSellerControlsVisible = prefs[Keys.DEMO_SELLER_CONTROLS] ?: true
        )
    }

    suspend fun completeOnboardingAsGuest() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.IS_GUEST] = true
            prefs[Keys.IS_VERIFIED] = true
            prefs[Keys.USER_ROLE] = UserRole.BUYER.name
            prefs[Keys.USER_NAME] = "Invitado Kora"
            prefs[Keys.USER_EMAIL] = "invitado@kora.pe"
        }
    }

    suspend fun enterAsSeller() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.IS_GUEST] = false
            prefs[Keys.IS_VERIFIED] = true
            prefs[Keys.USER_ROLE] = UserRole.SELLER.name
            if (prefs[Keys.USER_NAME].isNullOrBlank() || prefs[Keys.USER_NAME] == "Invitado Kora") {
                prefs[Keys.USER_NAME] = "Kora Studio Admin"
                prefs[Keys.USER_EMAIL] = "ventas@kora.pe"
            }
        }
    }

    suspend fun setUserRole(role: UserRole) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.USER_ROLE] = role.name
        }
    }

    suspend fun signInDemoUser(name: String, email: String, phone: String = "+51 987 654 321", verified: Boolean = true) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.IS_GUEST] = false
            prefs[Keys.IS_VERIFIED] = verified
            prefs[Keys.USER_ROLE] = UserRole.BUYER.name
            prefs[Keys.USER_NAME] = name
            prefs[Keys.USER_EMAIL] = email
            prefs[Keys.USER_PHONE] = phone
        }
    }

    suspend fun verifyAccount() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_VERIFIED] = true
        }
    }

    suspend fun updateProfile(name: String, email: String, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name
            prefs[Keys.USER_EMAIL] = email
            prefs[Keys.USER_PHONE] = phone
        }
    }

    suspend fun updateAvatarUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri == null) prefs.remove(Keys.USER_AVATAR)
            else prefs[Keys.USER_AVATAR] = uri
        }
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = false
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.IS_GUEST] = true
            prefs[Keys.USER_ROLE] = UserRole.BUYER.name
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setActiveCoupon(code: String?) {
        context.dataStore.edit { prefs ->
            if (code.isNullOrBlank()) prefs.remove(Keys.ACTIVE_COUPON)
            else prefs[Keys.ACTIVE_COUPON] = code.uppercase()
        }
    }

    suspend fun updateNotificationPrefs(updated: NotificationPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PREF_PROMOS] = updated.promos
            prefs[Keys.PREF_ORDERS] = updated.orders
            prefs[Keys.PREF_ALERTS] = updated.productAlerts
            prefs[Keys.PREF_NOTICES] = updated.storeNotices
        }
    }

    suspend fun updateDemoSettings(updated: DemoSimulationSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEMO_OFFLINE] = updated.isOffline
            prefs[Keys.DEMO_SERVER_ERROR] = updated.isServerError
            prefs[Keys.DEMO_SELLER_CONTROLS] = updated.isSellerControlsVisible
        }
    }
}
