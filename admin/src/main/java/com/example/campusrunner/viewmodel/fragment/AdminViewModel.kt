package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.HomeMenuModel
import com.example.campusrunner.ui.fragment.OrderListFragment
import com.example.campusrunner.ui.fragment.PostListFragment
import com.example.campusrunner.ui.fragment.ReviewFragment

class AdminViewModel : BaseViewModel() {

    fun getMenuList(): List<HomeMenuModel> {
        return listOf(
            HomeMenuModel(0, R.drawable.ic_review, "审核列表", ::ReviewFragment),
            HomeMenuModel(1, R.drawable.ic_order, "订单列表", ::OrderListFragment),
            HomeMenuModel(2, R.drawable.ic_post, "帖子列表", ::PostListFragment)
        )
    }

}