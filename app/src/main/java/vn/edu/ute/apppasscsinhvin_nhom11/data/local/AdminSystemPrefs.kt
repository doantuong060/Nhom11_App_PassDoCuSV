package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists Admin moderation policy toggles locally so both Student submission pipelines
 * and Admin System settings stay synchronized cleanly.
 */
object AdminSystemPrefs {
    private const val PREF_NAME = "unitrade_admin_system_prefs"
    private const val KEY_AI_KEYWORDS = "ai_keyword_scan_enabled"
    private const val KEY_AI_PRICE_CHECK = "ai_price_anomaly_enabled"
    private const val KEY_PRE_APPROVAL = "require_admin_pre_approval"

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isKeywordModerationEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AI_KEYWORDS, true)

    fun setKeywordModerationEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AI_KEYWORDS, enabled).apply()
    }

    fun isPriceAnomalyCheckEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AI_PRICE_CHECK, true)

    fun setPriceAnomalyCheckEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AI_PRICE_CHECK, enabled).apply()
    }

    fun isPreApprovalRequired(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PRE_APPROVAL, true)

    fun setPreApprovalRequired(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_PRE_APPROVAL, enabled).apply()
    }
}
