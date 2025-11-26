package com.fpoly.beeflix.movie.qrcodescanning.utils

import android.content.Context

class MyPrefHelper(context: Context) {

    companion object {
        private const val PREF_NAME = "BeeFlix pref"

    }

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor = prefs.edit()
    fun saveIdToken(idToken: String?) {
        editor.putString("idToken", idToken)
        editor.apply()
    }
    fun getIdToken(): String? {
        return prefs.getString("idToken", null)
    }
    fun saveUserId(userId: String) {
        editor.putString("userId", userId)
        editor.apply()
    }
    fun getUserId(): String? {
        return prefs.getString("userId", null)
    }

    // Notification Settings
    fun saveNotificationSetting(key: String, value: Boolean) {
        editor.putBoolean("notif_$key", value)
        editor.apply()
    }

    fun getNotificationSetting(key: String, defaultValue: Boolean = true): Boolean {
        return prefs.getBoolean("notif_$key", defaultValue)
    }

    // Download Settings
    fun saveDownloadSetting(key: String, value: Boolean) {
        editor.putBoolean("download_$key", value)
        editor.apply()
    }

    fun getDownloadSetting(key: String, defaultValue: Boolean = true): Boolean {
        return prefs.getBoolean("download_$key", defaultValue)
    }

    // Security Settings
    fun saveSecuritySetting(key: String, value: Boolean) {
        editor.putBoolean("security_$key", value)
        editor.apply()
    }

    fun getSecuritySetting(key: String, defaultValue: Boolean = true): Boolean {
        return prefs.getBoolean("security_$key", defaultValue)
    }
}