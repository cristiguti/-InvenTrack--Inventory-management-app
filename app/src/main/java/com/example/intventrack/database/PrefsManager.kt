package com.example.intventrack.database


import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {

    companion object {
        private const val PREFS_NAME            = "inventrack_prefs"
        const val KEY_USERNAME                  = "username"
        const val KEY_LOW_STOCK_THRESHOLD       = "low_stock_threshold"
        const val KEY_DARK_MODE                 = "dark_mode"
        const val KEY_SORT_OPTION               = "sort_option"
        const val DEFAULT_THRESHOLD             = 5
        const val DEFAULT_SORT                  = "name"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveUsername(username: String) =
        prefs.edit().putString(KEY_USERNAME, username).apply()

    fun getUsername(): String =
        prefs.getString(KEY_USERNAME, "") ?: ""

    fun hasUsername(): Boolean = getUsername().isNotEmpty()

    fun saveLowStockThreshold(threshold: Int) =
        prefs.edit().putInt(KEY_LOW_STOCK_THRESHOLD, threshold).apply()

    fun getLowStockThreshold(): Int =
        prefs.getInt(KEY_LOW_STOCK_THRESHOLD, DEFAULT_THRESHOLD)

    fun saveDarkMode(enabled: Boolean) =
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()

    fun isDarkMode(): Boolean =
        prefs.getBoolean(KEY_DARK_MODE, false)

    fun saveSortOption(option: String) =
        prefs.edit().putString(KEY_SORT_OPTION, option).apply()

    fun getSortOption(): String =
        prefs.getString(KEY_SORT_OPTION, DEFAULT_SORT) ?: DEFAULT_SORT

    fun saveAllSettings(threshold: Int, darkMode: Boolean, sortOption: String) {
        prefs.edit()
            .putInt(KEY_LOW_STOCK_THRESHOLD, threshold)
            .putBoolean(KEY_DARK_MODE, darkMode)
            .putString(KEY_SORT_OPTION, sortOption)
            .apply()
    }
}
