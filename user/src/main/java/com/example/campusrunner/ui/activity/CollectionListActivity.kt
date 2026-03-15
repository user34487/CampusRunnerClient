package com.example.campusrunner.ui.activity

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityCollectionListBinding
import com.example.campusrunner.ui.adapter.CollectionListAdapter
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.activity.CollectionListViewModel

class CollectionListActivity :
    BaseActivity<ActivityCollectionListBinding, CollectionListViewModel>() {

    override fun initView() {

        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.vpContent.apply {
            adapter = CollectionListAdapter(this@CollectionListActivity)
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