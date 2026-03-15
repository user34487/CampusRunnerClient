package com.example.campusrunner.data.model.response

data class AdminResponse(
    val id: Long,
    val username: String,
    val password: String?,
    val nickname: String,
    val avatar: String,
    val role: String,
    val isDisabled: Int,
    val createTime: String,
)