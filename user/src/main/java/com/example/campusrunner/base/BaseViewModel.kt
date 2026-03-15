package com.example.campusrunner.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

open class BaseViewModel : ViewModel() {

    val errorMsg = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    /**
     * @param block 业务逻辑 (挂起函数)
     * @param error 异常回调 (挂起函数)，接收 Exception 参数
     */
    fun request(
        block: suspend () -> Unit,
        error: suspend (Exception) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                e.printStackTrace()
                error(e)
                errorMsg.emit("请求失败: ${e.message}")
            }
        }
    }
}