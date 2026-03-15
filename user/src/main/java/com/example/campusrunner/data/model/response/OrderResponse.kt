package com.example.campusrunner.data.model.response

data class OrderResponse(
    val id: Long,
    val title: String,
    val content: String,
    val images: String,
    val price: Int,
    val publisherId: Long,
    val executorId: Long?,
    val auditorId: Long?,
    val status: Int,
    val createTime: String,
    val auditTime: String?,
    val grabTime: String?,
    val deliverTime: String?,
    val cancelTime: String?,
    val finishTime: String?,
    val publisherNickname: String?,
    val publisherAvatar: String?,
    val executorNickname: String?,
    val executorAvatar: String?,
    val isCollected: Boolean
)
