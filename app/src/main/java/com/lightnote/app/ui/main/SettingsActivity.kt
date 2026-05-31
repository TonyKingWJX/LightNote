package com.lightnote.app.ui.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.lightnote.app.R
import com.lightnote.app.utils.PrefsManager
import com.lightnote.app.utils.EdgeToEdgeHelper

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefsManager: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme color
        val prefs = PrefsManager(this)
        setTheme(ThemeColorHelper.getThemeRes(prefs.themeColorIndex))

        EdgeToEdgeHelper.applyImmersive(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefsManager = PrefsManager(this)

        // Immersive
        val tb = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        EdgeToEdgeHelper.applyTopInset(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        setupThemeColor()
        setupDarkMode()
        setupSwitches()
    }

    private fun setupThemeColor() {
        val optionThemeColor = findViewById<LinearLayout>(R.id.optionThemeColor)
        val tvCurrentColor = findViewById<TextView>(R.id.tvCurrentColor)
        tvCurrentColor.text = ThemeColorHelper.getColorName(prefsManager.themeColorIndex)

        optionThemeColor.setOnClickListener {
            val names = ThemeColorHelper.COLOR_NAMES.toTypedArray()
            val current = prefsManager.themeColorIndex

            MaterialAlertDialogBuilder(this)
                .setTitle("选择主题颜色")
                .setSingleChoiceItems(names, current) { dialog, which ->
                    prefsManager.themeColorIndex = which
                    tvCurrentColor.text = names[which]
                    dialog.dismiss()
                    setResult(Activity.RESULT_OK)
                    finish()
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                }
                .show()
        }
    }

    private fun setupDarkMode() {
        val optionDarkMode = findViewById<LinearLayout>(R.id.optionDarkMode)
        val tvDarkMode = findViewById<TextView>(R.id.tvDarkMode)

        tvDarkMode.text = when (prefsManager.themeMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> "浅色"
            AppCompatDelegate.MODE_NIGHT_YES -> "深色"
            else -> "跟随系统"
        }

        optionDarkMode.setOnClickListener {
            val modes = arrayOf("浅色", "深色", "跟随系统")
            val currentMode = when (prefsManager.themeMode) {
                AppCompatDelegate.MODE_NIGHT_NO -> 0
                AppCompatDelegate.MODE_NIGHT_YES -> 1
                else -> 2
            }

            MaterialAlertDialogBuilder(this)
                .setTitle("深色模式")
                .setSingleChoiceItems(modes, currentMode) { dialog, which ->
                    val mode = when (which) {
                        0 -> AppCompatDelegate.MODE_NIGHT_NO
                        1 -> AppCompatDelegate.MODE_NIGHT_YES
                        else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    }
                    prefsManager.themeMode = mode
                    tvDarkMode.text = modes[which]
                    dialog.dismiss()
                    prefsManager.themeMode = mode
                    AppCompatDelegate.setDefaultNightMode(mode)
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                .show()
        }
    }

    private fun setupSwitches() {
        val switchAutoSave = findViewById<SwitchMaterial>(R.id.switchAutoSave)
        val switchHaptic = findViewById<SwitchMaterial>(R.id.switchHaptic)

        switchAutoSave.isChecked = prefsManager.autoSaveEnabled
        switchAutoSave.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.autoSaveEnabled = isChecked
        }

        switchHaptic.isChecked = prefsManager.hapticEnabled
        switchHaptic.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.hapticEnabled = isChecked
        }
    }
}
