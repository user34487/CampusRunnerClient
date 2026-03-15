package com.example.campusrunner.data.model.entity

import androidx.annotation.DrawableRes

data class MineMenuModel(
    val id: Int,
    @DrawableRes
    val iconRes: Int,
    val text: String
)
