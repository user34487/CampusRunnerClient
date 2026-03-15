package com.example.campusrunner.ui.fragment

import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.databinding.FragmentReviewBinding
import com.example.campusrunner.ui.adapter.ReviewAdapter
import com.example.campusrunner.viewmodel.fragment.ReviewViewModel
import com.google.android.material.tabs.TabLayoutMediator

class ReviewFragment : BaseFragment<FragmentReviewBinding, ReviewViewModel>() {

    private val titles = listOf("订单", "帖子")

    override fun initView() {

        mBinding.vpContent.adapter = ReviewAdapter(this)
        mBinding.vpContent.offscreenPageLimit = 1

        TabLayoutMediator(mBinding.tabLayout, mBinding.vpContent) { tab, position ->
            tab.text = titles[position]
        }.attach()
    }
}