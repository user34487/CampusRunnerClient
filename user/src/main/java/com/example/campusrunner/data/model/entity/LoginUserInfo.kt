package com.example.campusrunner.data.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.campusrunner.data.model.response.UserResponse

@Entity(tableName = "table_login_user")
data class LoginUserInfo(
    @PrimaryKey
    val username: String,

    val userId: Long,
    val nickname: String,
    val avatarUrl: String,
    val token: String,
    val role: String,

    val coins: Int = 0,
    val isDisabled: Int = 0,

    var isCurrentLogin: Boolean = false // 是否当前登录
) {

    constructor(resp: UserResponse, token: String) : this(
        username = resp.username,
        userId = resp.id,
        nickname = resp.nickname,
        avatarUrl = resp.avatar,
        token = token,
        role = resp.role,
        coins = resp.coins,
        isDisabled = resp.isDisabled,
        isCurrentLogin = true
    )
}