package com.example.campusrunner.util

import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator

// View 从顶部滑入 (显示)
fun View.slideInFromTop(duration: Long = 300,onEnd: () -> Unit = {}) {
    if (visibility == View.VISIBLE) return

    // 先把 View 移到上方屏幕外 (高度取反)
    // 注意：如果 View 还没测量完 height 是 0，可以用 post 处理，或者假设固定高度
    // 这里简单处理：先 VISIBLE 测量，再动画
    visibility = View.VISIBLE
    val h = height.toFloat()
    translationY = -h

    animate()
        .translationY(0f)
        .setDuration(duration)
        .setInterpolator(DecelerateInterpolator())
        .withEndAction {
          onEnd.invoke()
        }
        .start()
}

// View 向顶部滑出 (隐藏)
fun View.slideOutToTop(duration: Long = 300, onEnd: () -> Unit = {}) {
    if (visibility != View.VISIBLE) return

    val h = height.toFloat()
    animate()
        .translationY(-h)
        .setDuration(duration)
        .setInterpolator(AccelerateInterpolator())
        .withEndAction {
            visibility = View.GONE
            onEnd()
        }
        .start()
}

// 遮罩淡入
fun View.fadeIn(duration: Long = 300) {
    if (visibility == View.VISIBLE) return
    alpha = 0f
    visibility = View.VISIBLE
    animate().alpha(1f).setDuration(duration).start()
}

// 遮罩淡出
fun View.fadeOut(duration: Long = 300) {
    if (visibility != View.VISIBLE) return
    animate().alpha(0f).setDuration(duration).withEndAction {
        visibility = View.GONE
    }.start()
}