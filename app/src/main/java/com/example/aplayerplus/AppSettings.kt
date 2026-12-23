package com.example.aplayerplus

import android.content.Context
import android.preference.PreferenceManager

@Suppress("DEPRECATION")
object AppSettings {
    private fun prefs(context: Context) =
        PreferenceManager.getDefaultSharedPreferences(context)

    private fun bgKey(screen: Int) = if (screen == 0) "menu_bg" else "player_bg"
    private fun pathKey(screen: Int) = if (screen == 0) "menu_bg_path" else "player_bg_path"
    private fun placeKey(screen: Int) = if (screen == 0) "menu_bg_place" else "player_bg_place"
    private fun backKey(screen: Int) = if (screen == 0) "menu_bg_back" else "player_bg_back"

    // Фон: 0 чёрный, 1 градиент, 2 полупрозрачный, 3 цветной, 4 свой файл
    // screen: 0 — меню, 1 — плеер
    fun getBackground(context: Context, screen: Int): Int =
        prefs(context).getInt(bgKey(screen), if (screen == 0) 3 else 0)

    fun setBackground(context: Context, screen: Int, value: Int) =
        prefs(context).edit().putInt(bgKey(screen), value).apply()

    // Глубина: 0 только Mus, 1 все подпапки, 2 папки и файлы списком (общая)
    fun getDepth(context: Context): Int = prefs(context).getInt("depth", 1)
    fun setDepth(context: Context, value: Int) =
        prefs(context).edit().putInt("depth", value).apply()

    fun getBonus(context: Context): Boolean = prefs(context).getBoolean("bonus", false)
    fun setBonus(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean("bonus", value).apply()

    // Свой фон — отдельный файл для каждого экрана
    fun getCustomPath(context: Context, screen: Int): String =
        prefs(context).getString(pathKey(screen), "") ?: ""

    fun setCustomPath(context: Context, screen: Int, value: String) =
        prefs(context).edit().putString(pathKey(screen), value).apply()

    // Расположение: 0 реальный размер, 1 квадрат, 2 заполнение, 3 подогнать
    fun getCustomPlace(context: Context, screen: Int): Int =
        prefs(context).getInt(placeKey(screen), 2)

    fun setCustomPlace(context: Context, screen: Int, value: Int) =
        prefs(context).edit().putInt(placeKey(screen), value).apply()

    // Подложка: 0 чёрный, 1 серый
    fun getCustomBack(context: Context, screen: Int): Int =
        prefs(context).getInt(backKey(screen), 0)

    fun setCustomBack(context: Context, screen: Int, value: Int) =
        prefs(context).edit().putInt(backKey(screen), value).apply()
}
