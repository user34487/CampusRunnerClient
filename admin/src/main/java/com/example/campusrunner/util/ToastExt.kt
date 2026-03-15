package com.example.campusrunner.util

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment

// 记录上一次 Toast 显示的时间
private var lastToastTime: Long = 0L

// ================= Context 扩展 =================

/**
 * @param throttle 防抖节流时间(毫秒)，默认为 5 秒。
 */
fun Context.toast(
    message: CharSequence?,
    duration: Int = Toast.LENGTH_SHORT,
    throttle: Long = 5000L
) {
    if (message.isNullOrEmpty()) return
    showToastImpl(this, message, duration, throttle)
}

fun Context.toast(
    @StringRes messageRes: Int,
    duration: Int = Toast.LENGTH_SHORT,
    throttle: Long = 5000L
) {
    showToastImpl(this, getString(messageRes), duration, throttle)
}

// ================= Fragment 扩展 =================

fun Fragment.toast(
    message: CharSequence?,
    duration: Int = Toast.LENGTH_SHORT,
    throttle: Long = 5000L
) {
    if (message.isNullOrEmpty()) return
    context?.let { showToastImpl(it, message, duration, throttle) }
}

fun Fragment.toast(
    @StringRes messageRes: Int,
    duration: Int = Toast.LENGTH_SHORT,
    throttle: Long = 5000L
) {
    context?.let { showToastImpl(it, getString(messageRes), duration, throttle) }
}

// ================= View 扩展 =================

fun View.toast(message: CharSequence?, duration: Int = Toast.LENGTH_SHORT, throttle: Long = 5000L) {
    if (message.isNullOrEmpty()) return
    context.toast(message, duration, throttle)
}

fun View.toast(
    @StringRes messageRes: Int,
    duration: Int = Toast.LENGTH_SHORT,
    throttle: Long = 5000L
) {
    context.toast(messageRes, duration, throttle)
}

// ================= 内部实现 =================

private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

private fun showToastImpl(context: Context, message: CharSequence, duration: Int, throttle: Long) {
    // 节流判断
    if (throttle > 0) {
        val now = SystemClock.elapsedRealtime()
        // 如果距离上次显示时间小于节流时间，直接拦截
        if (now - lastToastTime < throttle) {
            return
        }
        // 更新显示时间
        lastToastTime = now
    }

    // 线程安全显示
    if (Looper.myLooper() == Looper.getMainLooper()) {
        Toast.makeText(context.applicationContext, message, duration).show()
    } else {
        mainHandler.post {
            Toast.makeText(context.applicationContext, message, duration).show()
        }
    }
}