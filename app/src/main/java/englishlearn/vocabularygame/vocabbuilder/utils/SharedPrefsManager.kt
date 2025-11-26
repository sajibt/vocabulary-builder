package englishlearn.vocabularygame.vocabbuilder.utils

import android.content.Context
import android.content.SharedPreferences

// SharedPrefsManager.kt
object SharedPrefsManager {
    private val SHARED_PREFS_NAME = "Learnms_bookmarks"

    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getBoolean(context: Context, key: String, defaultValue: Boolean): Boolean {
        val sharedPreferences = getSharedPreferences(context)
        return sharedPreferences.getBoolean(key, defaultValue)
    }

    fun putBoolean(context: Context, key: String, value: Boolean) {
        val sharedPreferences = getSharedPreferences(context).edit()
        sharedPreferences.putBoolean(key, value)
        sharedPreferences.apply()
    }

    // You can add other methods for different data types (Int, String, etc.)
}
