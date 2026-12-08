package vn.edu.ute.apppasscsinhvin_nhom11.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase

object UserProfileManager {

    private const val PREF_NAME = "user_profile_prefs"
    private const val KEY_FULL_NAME = "user_full_name"
    private const val KEY_NICKNAME = "user_nickname"
    private const val KEY_FACULTY = "user_faculty"
    private const val KEY_BATCH = "user_batch"
    private const val KEY_BIO = "user_bio"
    private const val KEY_PREFERRED_ADDRESS = "preferred_address"
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getFullName(context: Context): String {
        return getPrefs(context).getString(KEY_FULL_NAME, "Lê Minh Anh") ?: "Lê Minh Anh"
    }

    fun getNickname(context: Context): String {
        return getPrefs(context).getString(KEY_NICKNAME, "Minh Anh") ?: "Minh Anh"
    }

    fun getFaculty(context: Context): String {
        return getPrefs(context).getString(KEY_FACULTY, "Khoa Công nghệ Thông tin") ?: "Khoa Công nghệ Thông tin"
    }

    fun getBatch(context: Context): String {
        return getPrefs(context).getString(KEY_BATCH, "K66 (2022 - 2026)") ?: "K66 (2022 - 2026)"
    }

    fun getBio(context: Context): String {
        return getPrefs(context).getString(
            KEY_BIO,
            "Sinh viên năm 3 thích đọc sách và trao đổi giáo trình CNTT tại KTX Khu A. Luôn rep tin nhắn nhanh!"
        ) ?: ""
    }

    fun getPreferredAddress(context: Context): String {
        val legacy = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).getString(KEY_PREFERRED_ADDRESS, null)
        if (!legacy.isNullOrEmpty()) return legacy
        return getPrefs(context).getString(KEY_PREFERRED_ADDRESS, "KTX Bách Khoa") ?: "KTX Bách Khoa"
    }

    fun syncCacheFromUser(
        context: Context,
        fullName: String,
        nickname: String,
        faculty: String,
        batch: String,
        bio: String,
        preferredAddress: String
    ) {
        getPrefs(context).edit().apply {
            putString(KEY_FULL_NAME, fullName)
            putString(KEY_NICKNAME, nickname)
            putString(KEY_FACULTY, faculty)
            putString(KEY_BATCH, batch)
            putString(KEY_BIO, bio)
            putString(KEY_PREFERRED_ADDRESS, preferredAddress)
            apply()
        }
    }

    fun saveProfile(
        context: Context,
        fullName: String,
        nickname: String,
        faculty: String,
        batch: String,
        bio: String
    ) {
        getPrefs(context).edit().apply {
            putString(KEY_FULL_NAME, fullName)
            putString(KEY_NICKNAME, nickname)
            putString(KEY_FACULTY, faculty)
            putString(KEY_BATCH, batch)
            putString(KEY_BIO, bio)
            apply()
        }
        val appCtx = context.applicationContext
        ioScope.launch {
            val db = UniTradeDatabase.getInstance(appCtx)
            DatabaseSeeder.ensureSeeded(appCtx, db)
            val userId = SessionManager.getCurrentUserId(appCtx)
            val user = db.userDao().getUserById(userId)
            if (user != null) {
                db.userDao().updateProfile(userId, fullName, nickname, faculty, batch, bio, user.avatarResName, user.avatarUri)
            }
        }
    }

    fun savePreferredAddress(context: Context, address: String) {
        getPrefs(context).edit().putString(KEY_PREFERRED_ADDRESS, address).apply()
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().putString(KEY_PREFERRED_ADDRESS, address).apply()
        val appCtx = context.applicationContext
        ioScope.launch {
            val db = UniTradeDatabase.getInstance(appCtx)
            DatabaseSeeder.ensureSeeded(appCtx, db)
            db.userDao().updatePreferredAddress(SessionManager.getCurrentUserId(appCtx), address)
        }
    }
}
