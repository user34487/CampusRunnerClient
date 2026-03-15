package com.example.campusrunner.ui.activity

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityPostListBinding
import com.example.campusrunner.ui.adapter.PostListAdapter
import com.example.campusrunner.viewmodel.activity.PostListViewModel

class PostListActivity : BaseActivity<ActivityPostListBinding, PostListViewModel>() {
    override fun initView() {

        mBinding.vpContent.apply {
            adapter = PostListAdapter(this@PostListActivity)
            isUserInputEnabled = false
            offscreenPageLimit = 1
        }

        mBinding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_task -> switchFragment(0)
                R.id.nav_post -> switchFragment(1)
            }
            true
        }
    }

    private fun switchFragment(index: Int) {
        mBinding.vpContent.setCurrentItem(index, false)
    }
}