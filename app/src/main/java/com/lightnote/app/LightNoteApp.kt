package com.lightnote.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.lightnote.app.data.local.AppDatabase
import com.lightnote.app.data.repository.NoteRepository
import com.lightnote.app.data.repository.TagRepository
import com.lightnote.app.ui.main.ThemeColorHelper
import com.lightnote.app.utils.PrefsManager

class LightNoteApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val noteRepository by lazy { NoteRepository(database.noteDao()) }
    val tagRepository by lazy { TagRepository(database.tagDao()) }

    override fun onCreate() {
        super.onCreate()
        instance = this

        val prefsManager = PrefsManager(this)
        AppCompatDelegate.setDefaultNightMode(prefsManager.themeMode)
    }

    companion object {
        lateinit var instance: LightNoteApp
            private set
    }
}
