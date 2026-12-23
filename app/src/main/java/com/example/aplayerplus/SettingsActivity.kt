package com.example.aplayerplus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val bgGroup = findViewById<RadioGroup>(R.id.bgGroup)
        val customBox = findViewById<View>(R.id.customBox)
        val placeGroup = findViewById<RadioGroup>(R.id.placeGroup)
        val backGroup = findViewById<RadioGroup>(R.id.backGroup)
        val depthGroup = findViewById<RadioGroup>(R.id.depthGroup)
        val bonusCheck = findViewById<CheckBox>(R.id.bonusCheck)
        val customStatus = findViewById<TextView>(R.id.customStatus)

        when (AppSettings.getBackground(this)) {
            0 -> bgGroup.check(R.id.bgBlack)
            1 -> bgGroup.check(R.id.bgGradient)
            2 -> bgGroup.check(R.id.bgTranslucent)
            3 -> bgGroup.check(R.id.bgColor)
            else -> bgGroup.check(R.id.bgCustom)
        }
        when (AppSettings.getCustomPlace(this)) {
            0 -> placeGroup.check(R.id.placeReal)
            1 -> placeGroup.check(R.id.placeSquare)
            2 -> placeGroup.check(R.id.placeFill)
            else -> placeGroup.check(R.id.placeFit)
        }
        if (AppSettings.getCustomBack(this) == 1) backGroup.check(R.id.backGray)
        else backGroup.check(R.id.backBlack)

        when (AppSettings.getDepth(this)) {
            0 -> depthGroup.check(R.id.depthFlat)
            1 -> depthGroup.check(R.id.depthRecursive)
            else -> depthGroup.check(R.id.depthBrowse)
        }
        bonusCheck.isChecked = AppSettings.getBonus(this)

        bgGroup.setOnCheckedChangeListener { _, checkedId ->
            val value = when (checkedId) {
                R.id.bgBlack -> 0
                R.id.bgGradient -> 1
                R.id.bgTranslucent -> 2
                R.id.bgColor -> 3
                else -> 4
            }
            AppSettings.setBackground(this, value)
            customBox.visibility = if (value == 4) View.VISIBLE else View.GONE
            updateStatus(customStatus)
        }

        placeGroup.setOnCheckedChangeListener { _, checkedId ->
            val value = when (checkedId) {
                R.id.placeReal -> 0
                R.id.placeSquare -> 1
                R.id.placeFill -> 2
                else -> 3
            }
            AppSettings.setCustomPlace(this, value)
        }

        backGroup.setOnCheckedChangeListener { _, checkedId ->
            AppSettings.setCustomBack(this, if (checkedId == R.id.backGray) 1 else 0)
        }

        depthGroup.setOnCheckedChangeListener { _, checkedId ->
            val value = when (checkedId) {
                R.id.depthFlat -> 0
                R.id.depthRecursive -> 1
                else -> 2
            }
            AppSettings.setDepth(this, value)
        }

        bonusCheck.setOnCheckedChangeListener { _, checked ->
            AppSettings.setBonus(this, checked)
        }

        findViewById<Button>(R.id.btnPick).setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            startActivityForResult(
                Intent.createChooser(intent, "Выбрать картинку"), 10
            )
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val f = File(AppSettings.getCustomPath(this))
            if (f.exists()) f.delete()
            AppSettings.setCustomPath(this, "")
            if (AppSettings.getBackground(this) == 4) {
                AppSettings.setBackground(this, 3)
                bgGroup.check(R.id.bgColor)
                customBox.visibility = View.GONE
            }
            updateStatus(customStatus)
        }

        customBox.visibility =
            if (AppSettings.getBackground(this) == 4) View.VISIBLE else View.GONE
        updateStatus(customStatus)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 10 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                val dst = File(filesDir, "bg_custom.jpg")
                contentResolver.openInputStream(uri)?.use { input ->
                    dst.outputStream().use { output -> input.copyTo(output) }
                }
                AppSettings.setCustomPath(this, dst.absolutePath)
                AppSettings.setBackground(this, 4)
                findViewById<RadioGroup>(R.id.bgGroup).check(R.id.bgCustom)
                findViewById<View>(R.id.customBox).visibility = View.VISIBLE
                updateStatus(findViewById(R.id.customStatus))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updateStatus(status: TextView) {
        val path = AppSettings.getCustomPath(this)
        status.text = if (path.isNotEmpty() && File(path).exists())
            "Текущая картинка: ${File(path).name}" else "Картинка не выбрана"
    }
}
