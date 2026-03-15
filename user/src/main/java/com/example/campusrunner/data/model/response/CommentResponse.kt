package com.example.campusrunner.data.model.response

data class CommentResponse(
    val id: Long,
    val postId: Long,
    val userId: Long,
    val content: String,
    val createTime: String,
    val userNickname: String,
    val userAvatar: String,
    val isMe: Boolean?,
    val isOwner: Boolean?
)