package com.example.aplayerplus

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import java.io.File

object BgLoader {

    // Красит корневой экран и, если выбран свой файл, кладёт картинку фоном
    fun apply(root: FrameLayout, bgView: ImageView, context: Context) {
        when (AppSettings.getBackground(context)) {
            0 -> { // абсолютно чёрный
                root.setBackgroundResource(android.R.color.black)
                bgView.visibility = View.GONE
            }
            1 -> {
                root.setBackgroundResource(R.drawable.bg_gradient)
                bgView.visibility = View.GONE
            }
            2 -> {
                root.setBackgroundResource(R.drawable.bg_translucent)
                bgView.visibility = View.GONE
            }
            3 -> {
                root.setBackgroundResource(R.drawable.bg_color)
                bgView.visibility = View.GONE
            }
            else -> { // 4: свой файл на подложке
                root.setBackgroundColor(
                    if (AppSettings.getCustomBack(context) == 1)
                        0xFF4A4A4A.toInt() else 0xFF000000.toInt()
                )
                val path = AppSettings.getCustomPath(context)
                if (path.isNotEmpty() && File(path).exists()) {
                    bgView.visibility = View.VISIBLE
                    bgView.post { load(bgView, path, AppSettings.getCustomPlace(context)) }
                } else {
                    bgView.visibility = View.GONE
                }
            }
        }
    }

    private fun load(view: ImageView, path: String, place: Int) {
        // читаем размер файла, не раздувая память
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 1080 &&
            bounds.outHeight / (sample * 2) >= 1920) sample *= 2
        val bmp = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply {
            inSampleSize = sample
        }) ?: return

        view.setImageBitmap(bmp)
        val lp = view.layoutParams as FrameLayout.LayoutParams

        when (place) {
            0 -> { // реальный размер, по центру
                view.scaleType = ImageView.ScaleType.MATRIX
                val m = Matrix()
                m.setTranslate(
                    (view.width - bmp.width) / 2f,
                    (view.height - bmp.height) / 2f
                )
                view.imageMatrix = m
            }
            1 -> { // квадрат в центре
                val side = minOf(view.width, view.height)
                lp.width = side
                lp.height = side
                lp.gravity = Gravity.CENTER
                view.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            2 -> { // заполнение экрана (с обрезкой краёв)
                lp.width = FrameLayout.LayoutParams.MATCH_PARENT
                lp.height = FrameLayout.LayoutParams.MATCH_PARENT
                view.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            else -> { // подогнать под экран целиком
                lp.width = FrameLayout.LayoutParams.MATCH_PARENT
                lp.height = FrameLayout.LayoutParams.MATCH_PARENT
                view.scaleType = ImageView.ScaleType.FIT_CENTER
            }
        }
        view.layoutParams = lp
    }
}
