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

    private data class Section(
        val screen: Int,
        val bgGroup: Int,
        val bgIds: List<Int>,
        val customBox: Int,
        val pick: Int,
        val del: Int,
        val status: Int,
        val placeGroup: Int,
        val placeIds: List<Int>,
        val backGroup: Int,
        val backIds: List<Int>
    )

    private val sections = listOf(
        Section(
            0, R.id.menuBgGroup,
            listOf(R.id.menuBgBlack, R.id.menuBgGradient,
                R.id.menuBgTranslucent, R.id.menuBgColor, R.id.menuBgCustom),
            R.id.menuCustomBox, R.id.btnMenuPick, R.id.btnMenuDelete, R.id.menuStatus,
            R.id.menuPlaceGroup,
            listOf(R.id.placeMenuReal, R.id.placeMenuSquare,
                R.id.placeMenuFill, R.id.placeMenuFit),
            R.id.menuBackGroup, listOf(R.id.backMenuBlack, R.id.backMenuGray)
        ),
        Section(
            1, R.id.playerBgGroup,
            listOf(R.id.playerBgBlack, R.id.playerBgGradient,
                R.id.playerBgTranslucent, R.id.playerBgColor, R.id.playerBgCustom),
            R.id.playerCustomBox, R.id.btnPlayerPick, R.id.btnPlayerDelete, R.id.playerStatus,
            R.id.playerPlaceGroup,
            listOf(R.id.placePlayerReal, R.id.placePlayerSquare,
                R.id.placePlayerFill, R.id.placePlayerFit),
            R.id.playerBackGroup, listOf(R.id.backPlayerBlack, R.id.backPlayerGray)
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        sections.forEach { s ->
            val bgGroup = findViewById<RadioGroup>(s.bgGroup)
            val customBox = findViewById<View>(s.customBox)
            val placeGroup = findViewById<RadioGroup>(s.placeGroup)
            val backGroup = findViewById<RadioGroup>(s.backGroup)
            val status = findViewById<TextView>(s.status)

            bgGroup.check(
                s.bgIds[AppSettings.getBackground(this, s.screen).coerceIn(0, 4)]
            )
            placeGroup.check(
                s.placeIds[AppSettings.getCustomPlace(this, s.screen).coerceIn(0, 3)]
            )
            backGroup.check(
                if (AppSettings.getCustomBack(this, s.screen) == 1) s.backIds[1] else s.backIds[0]
            )

            bgGroup.setOnCheckedChangeListener { _, checkedId ->
                val value = s.bgIds.indexOf(checkedId)
                if (value >= 0) {
                    AppSettings.setBackground(this, s.screen, value)
                    customBox.visibility = if (value == 4) View.VISIBLE else View.GONE
                    updateStatus(status, s.screen)
                }
            }

            placeGroup.setOnCheckedChangeListener { _, checkedId ->
                val value = s.placeIds.indexOf(checkedId)
                if (value >= 0) AppSettings.setCustomPlace(this, s.screen, value)
            }

            backGroup.setOnCheckedChangeListener { _, checkedId ->
                AppSettings.setCustomBack(this, s.screen, s.backIds.indexOf(checkedId))
            }

            findViewById<Button>(s.pick).setOnClickListener {
                val intent = Intent(Intent.ACTION_GET_CONTENT)
                intent.type = "image/*"
                intent.addCategory(Intent.CATEGORY_OPENABLE)
                startActivityForResult(
                    Intent.createChooser(intent, "Выбрать картинку"), 100 + s.screen
                )
            }

            findViewById<Button>(s.del).setOnClickListener {
                val f = File(AppSettings.getCustomPath(this, s.screen))
                if (f.exists()) f.delete()
                AppSettings.setCustomPath(this, s.screen, "")
                if (AppSettings.getBackground(this, s.screen) == 4) {
                    AppSettings.setBackground(this, s.screen, 3)
                    bgGroup.check(s.bgIds[3])
                    customBox.visibility = View.GONE
                }
                updateStatus(status, s.screen)
            }

            customBox.visibility =
                if (AppSettings.getBackground(this, s.screen) == 4) View.VISIBLE else View.GONE
            updateStatus(status, s.screen)
        }

        val depthGroup = findViewById<RadioGroup>(R.id.depthGroup)
        when (AppSettings.getDepth(this)) {
            0 -> depthGroup.check(R.id.depthFlat)
            1 -> depthGroup.check(R.id.depthRecursive)
            else -> depthGroup.check(R.id.depthBrowse)
        }
        depthGroup.setOnCheckedChangeListener { _, checkedId ->
            val value = when (checkedId) {
                R.id.depthFlat -> 0
                R.id.depthRecursive -> 1
                else -> 2
            }
            AppSettings.setDepth(this, value)
        }

        val bonusCheck = findViewById<CheckBox>(R.id.bonusCheck)
        bonusCheck.isChecked = AppSettings.getBonus(this)
        bonusCheck.setOnCheckedChangeListener { _, checked ->
            AppSettings.setBonus(this, checked)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode in 100..101 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            val screen = requestCode - 100
            try {
                val dst = File(filesDir, if (screen == 0) "bg_menu.jpg" else "bg_player.jpg")
                contentResolver.openInputStream(uri)?.use { input ->
                    dst.outputStream().use { output -> input.copyTo(output) }
                }
                AppSettings.setCustomPath(this, screen, dst.absolutePath)
                AppSettings.setBackground(this, screen, 4)
                val s = sections[screen]
                findViewById<RadioGroup>(s.bgGroup).check(s.bgIds[4])
                findViewById<View>(s.customBox).visibility = View.VISIBLE
                updateStatus(findViewById(s.status), screen)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updateStatus(status: TextView, screen: Int) {
        val path = AppSettings.getCustomPath(this, screen)
        status.text = if (path.isNotEmpty() && File(path).exists())
            "Текущая картинка: ${File(path).name}" else "Картинка не выбрана"
    }
}
