package com.example.campusrunner.data.model.entity

import androidx.fragment.app.Fragment

data class HomeMenuModel(
    val id: Int,
    val iconRes: Int,
    val name: String,
    val factory: () -> Fragment
)