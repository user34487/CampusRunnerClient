package com.example.campusrunner.data.model.entity

enum class AuditStatus {
    TRUE, FALSE, ERROR
}

data class AuditEvent(
    val isAuditSuccess: AuditStatus,
    val message: String
)