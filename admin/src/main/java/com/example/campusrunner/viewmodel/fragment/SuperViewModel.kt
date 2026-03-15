package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.HomeMenuModel
import com.example.campusrunner.ui.fragment.RegisterFragment
import com.example.campusrunner.ui.fragment.ReviewerListFragment
import com.example.campusrunner.ui.fragment.UserListFragment

class SuperViewModel : BaseViewModel(){

    fun getMenuList(): List<HomeMenuModel> {
        return listOf(
            HomeMenuModel(0, R.drawable.ic_register, "注册账号", ::RegisterFragment),
            HomeMenuModel(1, R.drawable.ic_review, "审核员列表", ::ReviewerListFragment),
            HomeMenuModel(2, R.drawable.ic_user, "用户列表", ::UserListFragment)
        )
    }

}