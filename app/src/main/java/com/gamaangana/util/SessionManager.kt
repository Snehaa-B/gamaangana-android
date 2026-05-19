package com.gamaangana.util

import android.content.Context

object SessionManager {
    private const val PREFS_NAME = "gamaangana_prefs"
    private const val KEY_ADMIN_TOKEN = "admin_token"
    private const val KEY_ADMIN_NAME = "admin_name"

    fun saveAdminSession(context: Context, token: String, name: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_ADMIN_TOKEN, token)
            .putString(KEY_ADMIN_NAME, name)
            .apply()
    }

    fun getAdminToken(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ADMIN_TOKEN, null)
    }

    fun clearAdminSession(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .remove(KEY_ADMIN_TOKEN)
            .remove(KEY_ADMIN_NAME)
            .apply()
    }

    fun isAdmin(context: Context): Boolean {
        return getAdminToken(context) != null
    }
}
