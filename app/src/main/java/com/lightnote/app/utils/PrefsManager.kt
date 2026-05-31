package com.lightnote.app.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class PrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ========== Theme ==========

    var themeMode: Int
        get() = prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) {
            prefs.edit().putInt(KEY_THEME_MODE, value).apply()
            AppCompatDelegate.setDefaultNightMode(value)
        }

    var themeColorIndex: Int
        get() = prefs.getInt(KEY_THEME_COLOR, 0)
        set(value) = prefs.edit().putInt(KEY_THEME_COLOR, value).apply()

    // ========== View Mode ==========

    var isGridView: Boolean
        get() = prefs.getBoolean(KEY_GRID_VIEW, false)
        set(value) = prefs.edit().putBoolean(KEY_GRID_VIEW, value).apply()

    var sortMode: Int
        get() = prefs.getInt(KEY_SORT_MODE, SORT_BY_DATE_DESC)
        set(value) = prefs.edit().putInt(KEY_SORT_MODE, value).apply()

    // ========== Editor ==========

    var markdownPreviewEnabled: Boolean
        get() = prefs.getBoolean(KEY_MARKDOWN_PREVIEW, true)
        set(value) = prefs.edit().putBoolean(KEY_MARKDOWN_PREVIEW, value).apply()

    var autoSaveEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SAVE, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_SAVE, value).apply()

    // ========== Widget ==========

    var widgetNoteId: Long
        get() = prefs.getLong(KEY_WIDGET_NOTE_ID, -1L)
        set(value) = prefs.edit().putLong(KEY_WIDGET_NOTE_ID, value).apply()

    // ========== First Launch ==========

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    // ========== Privacy ==========

    var biometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC, value).apply()

    // ========== Haptic ==========

    var hapticEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTIC, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTIC, value).apply()

    companion object {
        private const val PREFS_NAME = "beautiful_memo_prefs"

        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_THEME_COLOR = "theme_color"
        private const val KEY_GRID_VIEW = "grid_view"
        private const val KEY_SORT_MODE = "sort_mode"
        private const val KEY_MARKDOWN_PREVIEW = "markdown_preview"
        private const val KEY_AUTO_SAVE = "auto_save"
        private const val KEY_WIDGET_NOTE_ID = "widget_note_id"
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_BIOMETRIC = "biometric"
        private const val KEY_HAPTIC = "haptic"

        const val SORT_BY_DATE_DESC = 0
        const val SORT_BY_DATE_ASC = 1
        const val SORT_BY_TITLE_ASC = 2
        const val SORT_BY_TITLE_DESC = 3
    }
}
