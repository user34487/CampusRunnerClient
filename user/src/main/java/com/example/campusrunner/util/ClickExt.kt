package com.example.campusrunner.util

import android.os.SystemClock
import android.view.View
import com.example.campusrunner.R

/**
 * 全局防抖点击扩展函数
 * @param interval 防抖时间，默认 1000 毫秒
 * @param block 点击回调
 */
fun View.singleClick(interval: Long = 1000L, block: (View) -> Unit) {
    setOnClickListener {
        val currentTime = SystemClock.elapsedRealtime()
        // 获取上次点击时间
        val lastClickTime = (it.getTag(R.id.id_trigger_time) as? Long) ?: 0L

        if (currentTime - lastClickTime > interval) {
            // 记录当前时间
            it.setTag(R.id.id_trigger_time, currentTime)
            // 执行回调
            block(it)
        }
    }
}

/**
 * 全局长按扩展函数
 *
 * @param consume 是否消费事件
 *        true (默认): 长按触发后，松手不会触发 onClick
 *        false: 长按触发后，松手还会触发 onClick
 * @param block 回调函数
 */
fun View.longClick(consume: Boolean = true, block: (View) -> Unit) {
    setOnLongClickListener {
        block(it)
        // 返回 true 表示事件已消费，不再向下传递（即不触发 onClick）
        // 返回 false 表示事件未消费，松手后会继续触发 onClick
        consume
    }
}