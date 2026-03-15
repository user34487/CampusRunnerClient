package com.example.campusrunner.data.model.response

data class UserResponse(
    val id: Long,
    val username: String,
    val nickname: String,
    val avatar: String,
    val role: String,
    val coins: Int,
    val createTime: String,
    val isDisabled: Int
)