package com.lightnote.app.utils

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

object EdgeToEdgeHelper {

    /** 启用 edge-to-edge（透明系统栏） */
    fun applyImmersive(activity: ComponentActivity) {
        activity.enableEdgeToEdge()
    }

    /** 顶部栏避开状态栏（保证返回按钮完整显示） */
    fun applyTopInset(topBar: View) {
        ViewCompat.setOnApplyWindowInsetsListener(topBar) { view, windowInsets ->
            val insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.statusBars() or
                WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(top = insets.top)
            // 同时增加 View 的最小高度，避免内容被裁切
            val lp = view.layoutParams
            val baseHeight = (56 * view.resources.displayMetrics.density).toInt()
            lp.height = baseHeight + insets.top
            view.layoutParams = lp
            windowInsets
        }
    }

    /** 底部工具栏避开手势条 */
    fun applyBottomBarInset(bottomBar: View) {
        ViewCompat.setOnApplyWindowInsetsListener(bottomBar) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars())
            view.updatePadding(bottom = insets.bottom)
            windowInsets
        }
    }

    /** RecyclerView 底部避开手势条 */
    fun applyBottomInset(scrollableView: View, extraDp: Int = 64) {
        ViewCompat.setOnApplyWindowInsetsListener(scrollableView) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val extraPx = (extraDp * view.resources.displayMetrics.density).toInt()
            view.updatePadding(bottom = insets.bottom + extraPx)
            windowInsets
        }
    }

    /** FAB 向上偏移避开手势条 */
    fun applyFabInset(fab: View, marginDp: Int = 16) {
        ViewCompat.setOnApplyWindowInsetsListener(fab) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val marginPx = (marginDp * view.resources.displayMetrics.density).toInt()
            val lp = view.layoutParams as? ViewGroup.MarginLayoutParams
            lp?.bottomMargin = marginPx + insets.bottom
            view.layoutParams = lp
            windowInsets
        }
    }
}
