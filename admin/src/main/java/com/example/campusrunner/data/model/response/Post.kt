package com.example.campusrunner.data.model.response

data class Post(
    val id: Long,
    val title: String,
    val content: String,
    val media: String?,
    val price: Int,
    val publisherId: Long,
    val auditorId: Long?,
    val status: Int,
    val viewCount: Int,
    val likeCount: Int,
    val collectCount: Int,
    val commentCount: Int,
    val createTime: String,
    val auditTime: String?,
    val removeTime: String?,
    val publisherNickname: String?,
    val publisherAvatar: String?,
    val isCollected: Boolean,
    val isLiked: Boolean
)
