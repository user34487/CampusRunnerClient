package com.example.campusrunner.data.model.entity

enum class Role {
    ADMIN,
    SUPER,
    OTHER;

    companion object{
        fun from(value: String?): Role {
            return when (value) {
                "ADMIN" -> ADMIN
                "SUPER" -> SUPER
                else -> OTHER
            }
        }
    }
}