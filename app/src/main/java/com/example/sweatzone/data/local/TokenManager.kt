package com.example.sweatzone.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object TokenManager {
    private const val PREF_NAME = "auth_pref_secure"
    private const val KEY_TOKEN = "jwt_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_LEVEL = "user_level"
    private const val KEY_USER_GENDER = "user_gender"
    private const val KEY_USER_GOAL = "user_goal"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        val appContext = context.applicationContext
        prefs = try {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                appContext,
                PREF_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        }
    }

    fun saveToken(token: String) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? {
        if (!::prefs.isInitialized) return null
        return prefs.getString(KEY_TOKEN, null)
    }

    fun saveUserId(userId: Int) {
        if (!::prefs.isInitialized) return
        prefs.edit().putInt(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): Int {
        if (!::prefs.isInitialized) return -1
        return prefs.getInt(KEY_USER_ID, -1)
    }

    fun saveUserLevel(level: String) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString(KEY_USER_LEVEL, level.trim().lowercase()).apply()
    }

    fun getUserLevel(): String {
        if (!::prefs.isInitialized) return "beginner"
        return prefs.getString(KEY_USER_LEVEL, "beginner") ?: "beginner"
    }

    fun saveUserGender(gender: String) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString(KEY_USER_GENDER, gender).apply()
    }

    fun getUserGender(): String? {
        if (!::prefs.isInitialized) return null
        return prefs.getString(KEY_USER_GENDER, null)
    }

    fun saveUserGoal(goal: String) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString(KEY_USER_GOAL, goal).apply()
    }

    fun getUserGoal(): String? {
        if (!::prefs.isInitialized) return null
        return prefs.getString(KEY_USER_GOAL, null)
    }

    fun clear() {
        LocalCacheManager.clearAll()
        if (!::prefs.isInitialized) return
        prefs.edit().clear().apply()
    }
}
