package com.example.campusrunner.util

import kotlin.Long

/**
 * Token 管理工具类
 */
object UserInfoUtil {
    private const val KEY_TOKEN = "auth_token"
    private var memoryToken: String? = null

    private const val KEY_USER_ID = "auth_user_id"
    private var memoryUserId: Long = -1L

    private const val KEY_USER_NAME = "auth_user_name"
    private var memoryUserName: String? = null

    private const val KEY_USER_AVATAR = "auth_user_avatar"
    private var memoryUserAvatar: String? = null

    fun saveToken(token: String) {
        memoryToken = token
        SPUtil.putString(KEY_TOKEN, token)
    }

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

    fun clearToken() {
        memoryToken = null
        SPUtil.remove(KEY_TOKEN)
    }

    fun saveUserId(id: Long) {
        memoryUserId = id
        SPUtil.putLong(KEY_USER_ID, id)
    }

    fun saveUserInfo(id: Long, name: String, avatar: String) {
        memoryUserId = id
        SPUtil.putLong(KEY_USER_ID, id)
        memoryUserName = name
        SPUtil.putString(KEY_USER_NAME, name)
        memoryUserAvatar = avatar
        SPUtil.putString(KEY_USER_AVATAR, avatar)
    }

    fun getUserName(): String? {
        if (!memoryUserName.isNullOrEmpty()) {
            return memoryUserName
        }

        val spUserName = SPUtil.getString(KEY_USER_NAME)

        if (!spUserName.isNullOrEmpty()) {
            memoryUserName = spUserName
        }

        return memoryUserName
    }

    fun getUserAvatar(): String? {
        if (!memoryUserAvatar.isNullOrEmpty()) {
            return memoryUserAvatar
        }

        val spUserAvatar = SPUtil.getString(KEY_USER_AVATAR)

        if (!spUserAvatar.isNullOrEmpty()) {
            memoryUserAvatar = spUserAvatar
        }

        return memoryUserAvatar
    }

    fun getUserId(): Long {
        if (memoryUserId != -1L) {
            return memoryUserId
        }
        val spId = SPUtil.getLong(KEY_USER_ID, -1L)
        if (spId != -1L) {
            memoryUserId = spId
        }
        return memoryUserId
    }

    fun clearUserInfo() {
        memoryUserId = -1L
        memoryUserName = null
        memoryUserAvatar = null
        SPUtil.remove(KEY_USER_ID)
        SPUtil.remove(KEY_USER_NAME)
        SPUtil.remove(KEY_USER_AVATAR)
    }
}