package com.lightnote.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.lightnote.app.R
import com.lightnote.app.LightNoteApp
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.ui.main.MainActivity
import com.lightnote.app.ui.editor.EditorActivity
import com.lightnote.app.utils.PrefsManager
import kotlinx.coroutines.*

class MemoWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_UPDATE_WIDGET -> {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val ids = appWidgetManager.getAppWidgetIds(
                    ComponentName(context, MemoWidgetProvider::class.java)
                )
                onUpdate(context, appWidgetManager, ids)
            }
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_memo)

        // Click on widget opens app
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val openAppPending = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widgetTitle, openAppPending)

        // Load note data asynchronously
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as LightNoteApp
                val prefsManager = PrefsManager(context)
                val pinnedId = prefsManager.widgetNoteId

                val note: Note? = if (pinnedId != -1L) {
                    app.noteRepository.getById(pinnedId)
                } else {
                    app.noteRepository.getWidgetNote()
                }

                withContext(Dispatchers.Main) {
                    if (note != null) {
                        views.setTextViewText(R.id.widgetTitle, note.displayTitle)
                        views.setTextViewText(
                            R.id.widgetContent,
                            note.previewText.ifBlank { "点击查看详情" }
                        )

                        // Click on note opens editor
                        val openNoteIntent = Intent(context, EditorActivity::class.java).apply {
                            putExtra(EditorActivity.EXTRA_NOTE_ID, note.id)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        val openNotePending = PendingIntent.getActivity(
                            context, note.id.toInt(), openNoteIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(R.id.widgetContent, openNotePending)
                    } else {
                        views.setTextViewText(R.id.widgetTitle, "BeautifulMemo")
                        views.setTextViewText(
                            R.id.widgetContent,
                            "点击创建你的第一条笔记"
                        )
                    }
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    views.setTextViewText(R.id.widgetTitle, "BeautifulMemo")
                    views.setTextViewText(R.id.widgetContent, "点击打开应用")
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }

    companion object {
        const val ACTION_UPDATE_WIDGET = "com.lightnote.app.UPDATE_WIDGET"

        fun updateAllWidgets(context: Context) {
            val intent = Intent(context, MemoWidgetProvider::class.java).apply {
                action = ACTION_UPDATE_WIDGET
            }
            context.sendBroadcast(intent)
        }
    }
}
