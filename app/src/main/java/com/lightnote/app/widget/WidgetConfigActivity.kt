package com.lightnote.app.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lightnote.app.LightNoteApp
import com.lightnote.app.R
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.utils.PrefsManager
import kotlinx.coroutines.launch

class WidgetConfigActivity : AppCompatActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(Activity.RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setContentView(R.layout.activity_widget_config)

        val recyclerView = findViewById<RecyclerView>(R.id.widgetConfigRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val app = application as LightNoteApp
        lifecycleScope.launch {
            val notes = app.noteRepository.getRecentNotes(20)
            recyclerView.adapter = WidgetNoteAdapter(notes) { note ->
                selectNote(note)
            }
        }
    }

    private fun selectNote(note: Note) {
        val prefsManager = PrefsManager(this)
        prefsManager.widgetNoteId = note.id

        // Update widget
        val appWidgetManager = AppWidgetManager.getInstance(this)
        MemoWidgetProvider().onUpdate(
            this, appWidgetManager, intArrayOf(appWidgetId)
        )

        val resultValue = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        setResult(Activity.RESULT_OK, resultValue)
        finish()
    }
}

class WidgetNoteAdapter(
    private val notes: List<Note>,
    private val onClick: (Note) -> Unit
) : RecyclerView.Adapter<WidgetNoteAdapter.ViewHolder>() {

    inner class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val title: android.widget.TextView = view.findViewById(android.R.id.text1)
        init {
            view.setOnClickListener { onClick(notes[adapterPosition]) }
        }
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.widget.TextView(parent.context).apply {
            id = android.R.id.text1
            setPadding(48, 32, 48, 32)
            textSize = 16f
        }
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.title.text = notes[position].displayTitle
    }

    override fun getItemCount() = notes.size
}
