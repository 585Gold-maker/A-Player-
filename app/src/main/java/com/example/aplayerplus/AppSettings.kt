package com.example.aplayerplus

import android.content.Context
import android.preference.PreferenceManager

@Suppress("DEPRECATION")
object AppSettings {
    private const val KEY_BG = "background"
    private const val KEY_DEPTH = "depth"
    private const val KEY_BONUS = "bonus"
    private const val KEY_CUSTOM_PATH = "custom_bg_path"
    private const val KEY_CUSTOM_PLACE = "custom_bg_place"
    private const val KEY_CUSTOM_BACK = "custom_bg_back"

    private fun prefs(context: Context) =
        PreferenceManager.getDefaultSharedPreferences(context)

    // Фон: 0 чёрный, 1 градиент, 2 полупрозрачный, 3 цветной, 4 свой файл
    fun getBackground(context: Context): Int = prefs(context).getInt(KEY_BG, 3)
    fun setBackground(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_BG, value).apply()

    // Глубина: 0 только Mus, 1 все подпапки, 2 папки и файлы списком
    fun getDepth(context: Context): Int = prefs(context).getInt(KEY_DEPTH, 1)
    fun setDepth(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_DEPTH, value).apply()

    fun getBonus(context: Context): Boolean = prefs(context).getBoolean(KEY_BONUS, false)
    fun setBonus(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_BONUS, value).apply()

    // Свой фон: путь к картинке
    fun getCustomPath(context: Context): String =
        prefs(context).getString(KEY_CUSTOM_PATH, "") ?: ""

    fun setCustomPath(context: Context, value: String) =
        prefs(context).edit().putString(KEY_CUSTOM_PATH, value).apply()

    // Расположение: 0 реальный размер, 1 квадрат, 2 заполнение экрана, 3 подогнать
    fun getCustomPlace(context: Context): Int = prefs(context).getInt(KEY_CUSTOM_PLACE, 2)
    fun setCustomPlace(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_CUSTOM_PLACE, value).apply()

    // Подложка под своим фоном: 0 чёрный, 1 серый
    fun getCustomBack(context: Context): Int = prefs(context).getInt(KEY_CUSTOM_BACK, 0)
    fun setCustomBack(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_CUSTOM_BACK, value).apply()
}
