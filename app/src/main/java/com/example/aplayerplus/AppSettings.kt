package com.example.aplayerplus

import android.content.Context
import android.preference.PreferenceManager

@Suppress("DEPRECATION")
object AppSettings {
    private const val KEY_BG = "background"
    private const val KEY_DEPTH = "depth"
    private const val KEY_BONUS = "bonus"

    private fun prefs(context: Context) =
        PreferenceManager.getDefaultSharedPreferences(context)

    fun getBackground(context: Context): Int = prefs(context).getInt(KEY_BG, 0)
    fun setBackground(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_BG, value).apply()

    fun getDepth(context: Context): Int = prefs(context).getInt(KEY_DEPTH, 1)
    fun setDepth(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_DEPTH, value).apply()

    fun getBonus(context: Context): Boolean = prefs(context).getBoolean(KEY_BONUS, false)
    fun setBonus(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_BONUS, value).apply()
}
