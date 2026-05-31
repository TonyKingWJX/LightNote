package com.lightnote.app.utils

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.lightnote.app.R

object NoteColorHelper {

    data class NoteColor(
        val name: String,
        val lightColor: Int,
        val darkColor: Int,
        val iconRes: Int
    )

    fun getNoteColors(context: Context): List<NoteColor> {
        return listOf(
            NoteColor("默认",
                getColor(context, R.color.note_card_default),
                getColor(context, R.color.note_card_default),
                R.drawable.ic_favorite_outline
            ),
            NoteColor("粉色",
                getColor(context, R.color.note_card_pink),
                getColor(context, R.color.note_card_pink),
                R.drawable.ic_favorite_outline
            ),
            NoteColor("蓝色",
                getColor(context, R.color.note_card_blue),
                getColor(context, R.color.note_card_blue),
                R.drawable.ic_favorite_outline
            ),
            NoteColor("绿色",
                getColor(context, R.color.note_card_green),
                getColor(context, R.color.note_card_green),
                R.drawable.ic_favorite_outline
            ),
            NoteColor("黄色",
                getColor(context, R.color.note_card_yellow),
                getColor(context, R.color.note_card_yellow),
                R.drawable.ic_favorite_outline
            ),
            NoteColor("橙色",
                getColor(context, R.color.note_card_orange),
                getColor(context, R.color.note_card_orange),
                R.drawable.ic_favorite_outline
            ),
            NoteColor("青色",
                getColor(context, R.color.note_card_cyan),
                getColor(context, R.color.note_card_cyan),
                R.drawable.ic_favorite_outline
            ),
            NoteColor("薰衣草",
                getColor(context, R.color.note_card_lavender),
                getColor(context, R.color.note_card_lavender),
                R.drawable.ic_favorite_outline
            )
        )
    }

    fun getColorForIndex(context: Context, index: Int): Int {
        val colors = getNoteColors(context)
        return colors.getOrElse(index) { colors[0] }.lightColor
    }

    private fun getColor(context: Context, colorRes: Int): Int {
        return ContextCompat.getColor(context, colorRes)
    }
}
