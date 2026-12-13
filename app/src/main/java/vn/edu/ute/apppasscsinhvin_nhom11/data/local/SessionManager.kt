package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import android.content.Context
import android.content.SharedPreferences

object SessionManager {
    private const val PREF_NAME = "unitrade_session_prefs"
    private const val KEY_USER_ID = "active_user_id"
    private const val KEY_LAST_STUDENT_USER_ID = "last_student_user_id"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_REMEMBER_DEVICE = "remember_device"

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getCurrentUserId(context: Context): String {
        return prefs(context).getString(KEY_USER_ID, DatabaseSeeder.DEFAULT_USER_ID)
            ?.takeIf { it.isNotBlank() }
            ?: DatabaseSeeder.DEFAULT_USER_ID
    }

    fun getLastStudentUserId(context: Context): String {
        return prefs(context).getString(KEY_LAST_STUDENT_USER_ID, DatabaseSeeder.DEFAULT_USER_ID)
            ?.takeIf { it.isNotBlank() && it != DatabaseSeeder.ADMIN_USER_ID }
            ?: DatabaseSeeder.DEFAULT_USER_ID
    }

    fun isAdminSession(context: Context): Boolean {
        return getCurrentUserId(context) == DatabaseSeeder.ADMIN_USER_ID
    }

    fun isLoggedIn(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun isRememberDevice(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_REMEMBER_DEVICE, true)
    }

    fun saveSession(context: Context, userId: String, rememberDevice: Boolean = true) {
        prefs(context).edit().apply {
            putString(KEY_USER_ID, userId)
            if (userId != DatabaseSeeder.ADMIN_USER_ID) {
                putString(KEY_LAST_STUDENT_USER_ID, userId)
            }
            putBoolean(KEY_IS_LOGGED_IN, true)
            putBoolean(KEY_REMEMBER_DEVICE, rememberDevice)
            apply()
        }
    }

    fun switchToAdminSession(context: Context, adminUserId: String = DatabaseSeeder.ADMIN_USER_ID) {
        val current = getCurrentUserId(context)
        prefs(context).edit().apply {
            if (current != adminUserId && current != DatabaseSeeder.ADMIN_USER_ID) {
                putString(KEY_LAST_STUDENT_USER_ID, current)
            }
            putString(KEY_USER_ID, adminUserId)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun switchBackToStudentSession(context: Context): String {
        val targetStudentId = getLastStudentUserId(context)
        prefs(context).edit().apply {
            putString(KEY_USER_ID, targetStudentId)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
        return targetStudentId
    }

    fun clearSession(context: Context) {
        prefs(context).edit().apply {
            remove(KEY_USER_ID)
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }
    }
}
