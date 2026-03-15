package com.example.campusrunner.base

data class BaseResponse<T>(
    val code: Int,
    val msg: String,
    val data: T?
) {
    /**
     * 请求成功回调
     */
    inline fun onSuccess(action: (T) -> Unit): BaseResponse<T> {
        if (code == 200) {
            data?.let {
                action(it)
            }
        }
        return this
    }

    /**
     * 请求失败回调
     */
    inline fun onFailure(action: (String) -> Unit): BaseResponse<T> {
        if (code != 200) {
            action(msg)
        }
        return this
    }
}