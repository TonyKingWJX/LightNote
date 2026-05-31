package com.lightnote.app.ui.main

import com.lightnote.app.R

object ThemeColorHelper {

    val COLOR_NAMES = listOf("紫色", "蓝色", "青色", "绿色", "橙色", "红色", "粉色", "靛蓝")

    fun getThemeRes(colorIndex: Int): Int {
        return when (colorIndex) {
            0 -> R.style.Theme_BeautifulMemo
            1 -> R.style.Theme_BeautifulMemo_Blue
            2 -> R.style.Theme_BeautifulMemo_Cyan
            3 -> R.style.Theme_BeautifulMemo_Green
            4 -> R.style.Theme_BeautifulMemo_Orange
            5 -> R.style.Theme_BeautifulMemo_Red
            6 -> R.style.Theme_BeautifulMemo_Pink
            7 -> R.style.Theme_BeautifulMemo_Indigo
            else -> R.style.Theme_BeautifulMemo
        }
    }

    fun getColorName(index: Int): String {
        return COLOR_NAMES.getOrElse(index) { COLOR_NAMES[0] }
    }
}
