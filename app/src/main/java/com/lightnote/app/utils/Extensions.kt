package com.lightnote.app.utils

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.text.format.DateUtils
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import com.lightnote.app.data.local.entity.Note
import java.text.SimpleDateFormat
import java.util.*

// ========== Time Formatting ==========

fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this

    return when {
        diff < DateUtils.MINUTE_IN_MILLIS -> "刚刚"
        diff < DateUtils.HOUR_IN_MILLIS -> "${diff / DateUtils.MINUTE_IN_MILLIS} 分钟前"
        diff < DateUtils.DAY_IN_MILLIS -> "${diff / DateUtils.HOUR_IN_MILLIS} 小时前"
        diff < DateUtils.DAY_IN_MILLIS * 2 -> "昨天"
        diff < DateUtils.DAY_IN_MILLIS * 7 -> "${diff / DateUtils.DAY_IN_MILLIS} 天前"
        else -> {
            val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
            sdf.format(Date(this))
        }
    }
}

fun Long.toDateString(): String {
    val sdf = SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toShortDateString(): String {
    val sdf = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
    return sdf.format(Date(this))
}

// ========== View Animations ==========

fun View.fadeIn(duration: Long = 300) {
    alpha = 0f
    visibility = View.VISIBLE
    animate()
        .alpha(1f)
        .setDuration(duration)
        .setInterpolator(AccelerateDecelerateInterpolator())
        .start()
}

fun View.fadeOut(duration: Long = 200, onEnd: (() -> Unit)? = null) {
    animate()
        .alpha(0f)
        .setDuration(duration)
        .withEndAction {
            visibility = View.GONE
            onEnd?.invoke()
        }
        .start()
}

fun View.slideUp(duration: Long = 350) {
    translationY = height.toFloat()
    alpha = 0f
    visibility = View.VISIBLE
    animate()
        .translationY(0f)
        .alpha(1f)
        .setDuration(duration)
        .setInterpolator(AccelerateDecelerateInterpolator())
        .start()
}

fun View.slideDown(duration: Long = 300) {
    animate()
        .translationY(height.toFloat())
        .alpha(0f)
        .setDuration(duration)
        .withEndAction {
            visibility = View.GONE
            translationY = 0f
        }
        .start()
}

fun View.scaleBounce() {
    scaleX = 0.8f
    scaleY = 0.8f
    alpha = 0f
    visibility = View.VISIBLE
    animate()
        .scaleX(1f)
        .scaleY(1f)
        .alpha(1f)
        .setDuration(400)
        .setInterpolator(OvershootInterpolator(1.5f))
        .start()
}

fun View.popIn() {
    val scaleX = ObjectAnimator.ofFloat(this, View.SCALE_X, 0f, 1f)
    val scaleY = ObjectAnimator.ofFloat(this, View.SCALE_Y, 0f, 1f)
    val alpha = ObjectAnimator.ofFloat(this, View.ALPHA, 0f, 1f)

    AnimatorSet().apply {
        playTogether(scaleX, scaleY, alpha)
        duration = 350
        interpolator = OvershootInterpolator(1.2f)
        start()
    }
}

fun View.popOut(onEnd: (() -> Unit)? = null) {
    val scaleX = ObjectAnimator.ofFloat(this, View.SCALE_X, 1f, 0f)
    val scaleY = ObjectAnimator.ofFloat(this, View.SCALE_Y, 1f, 0f)
    val alpha = ObjectAnimator.ofFloat(this, View.ALPHA, 1f, 0f)

    AnimatorSet().apply {
        playTogether(scaleX, scaleY, alpha)
        duration = 250
        interpolator = AccelerateDecelerateInterpolator()
        addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                visibility = View.GONE
                onEnd?.invoke()
            }
        })
        start()
    }
}

fun View.shake() {
    animate()
        .translationX(10f)
        .setDuration(50)
        .withEndAction {
            animate()
                .translationX(-10f)
                .setDuration(50)
                .withEndAction {
                    animate()
                        .translationX(5f)
                        .setDuration(50)
                        .withEndAction {
                            animate()
                                .translationX(0f)
                                .setDuration(50)
                                .start()
                        }
                        .start()
                }
                .start()
        }
        .start()
}

// ========== Note Color ==========

fun Note.getCardColorRes(): Int {
    return when (colorIndex) {
        0 -> android.R.color.transparent  // Default - uses theme surface
        1 -> com.lightnote.app.R.color.note_card_pink
        2 -> com.lightnote.app.R.color.note_card_blue
        3 -> com.lightnote.app.R.color.note_card_green
        4 -> com.lightnote.app.R.color.note_card_yellow
        5 -> com.lightnote.app.R.color.note_card_orange
        6 -> com.lightnote.app.R.color.note_card_cyan
        7 -> com.lightnote.app.R.color.note_card_lavender
        else -> android.R.color.transparent
    }
}

// ========== String Extensions ==========

fun String.truncate(maxLength: Int = 100): String {
    return if (length > maxLength) take(maxLength) + "..." else this
}

fun String.extractImagePaths(): List<String> {
    val pattern = Regex("!\\[.*?\\]\\((.*?)\\)")
    return pattern.findAll(this).map { it.groupValues[1] }.toList()
}
