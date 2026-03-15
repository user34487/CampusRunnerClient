package com.example.campusrunner.util

/**
 * Token 管理工具类
 */
object TokenUtil {
    private const val KEY_TOKEN = "auth_token"

    private var memoryToken: String? = null

    /**
     * 保存 Token
     * 同时写入内存和 SP
     */
    fun saveToken(token: String) {
        memoryToken = token
        SPUtil.putString(KEY_TOKEN, token)
    }

    /**
     * 获取 Token
     * 先找内存，再找 SP
     */
    fun getToken(): String? {
        if (!memoryToken.isNullOrEmpty()) {
            return memoryToken
        }

        val spToken = SPUtil.getString(KEY_TOKEN)

        if (!spToken.isNullOrEmpty()) {
            memoryToken = spToken
        }

        return memoryToken
    }

    /**
     * 清除 Token
     */
    fun clearToken() {
        memoryToken = null
        SPUtil.remove(KEY_TOKEN)
    }

    /**
     * 判断是否有 Token
     */
    fun hasToken(): Boolean {
        return !getToken().isNullOrEmpty()
    }
}