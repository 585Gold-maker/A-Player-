package com.example.aplayerplus

import android.os.Bundle
import android.widget.CheckBox
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val bgGroup = findViewById<RadioGroup>(R.id.bgGroup)
        val depthGroup = findViewById<RadioGroup>(R.id.depthGroup)
        val bonusCheck = findViewById<CheckBox>(R.id.bonusCheck)

        when (AppSettings.getBackground(this)) {
            0 -> bgGroup.check(R.id.bgBlack)
            1 -> bgGroup.check(R.id.bgGradient)
            2 -> bgGroup.check(R.id.bgTranslucent)
            3 -> bgGroup.check(R.id.bgColor)
        }
        when (AppSettings.getDepth(this)) {
            0 -> depthGroup.check(R.id.depthFlat)
            1 -> depthGroup.check(R.id.depthRecursive)
            2 -> depthGroup.check(R.id.depthBrowse)
        }
        bonusCheck.isChecked = AppSettings.getBonus(this)

        bgGroup.setOnCheckedChangeListener { _, checkedId ->
            val value = when (checkedId) {
                R.id.bgBlack -> 0
                R.id.bgGradient -> 1
                R.id.bgTranslucent -> 2
                else -> 3
            }
            AppSettings.setBackground(this, value)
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
    }
}
