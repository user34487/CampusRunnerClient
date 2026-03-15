package com.example.campusrunner.util

object UrlUtil {
    private const val KEY_URL = "base_url"

    private const val KEY_WS = "web_socket"

    private var memoryUrl: String? = null

    private var memoryWs: String? = null

    /**
     * 保存 BaseURL
     * 同时写入内存和 SP
     */
    fun saveUrl(url: String) {
        memoryUrl = url
        SPUtil.putString(KEY_URL, url)
    }

    /**
     * 获取 BaseURL
     * 先找内存，再找 SP
     */
    fun getUrl(): String {
        memoryUrl?.let { return it }

        val spUrl = SPUtil.getString(KEY_URL)

        if (spUrl != null) {
            memoryUrl = spUrl
        }

        return memoryUrl ?: ""
    }

    /**
     * 清除 BaseURL
     */
    fun clearUrl() {
        memoryUrl = null
        SPUtil.remove(KEY_URL)
    }

    fun saveWs(ws: String) {
        memoryWs = ws
        SPUtil.putString(KEY_WS, ws)
    }

    fun getWs(): String {
        memoryWs?.let { return it }

        val spWs = SPUtil.getString(KEY_WS)

        if (spWs != null) {
            memoryWs = spWs
        }

        return memoryWs ?: ""
    }

    fun clearWs() {
        memoryWs = null
        SPUtil.remove(KEY_WS)
    }
}