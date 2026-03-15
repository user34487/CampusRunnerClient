package com.example.campusrunner.data.model.entity

enum class RequestStatus {
    TRUE, FALSE, ERROR
}

data class RequestEvent(
    val isSuccess: RequestStatus,
    val message: String
)
