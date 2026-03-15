package com.example.campusrunner.ui.activity

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityMainBinding
import com.example.campusrunner.ui.adapter.MainAdapter
import com.example.campusrunner.viewmodel.activity.MainViewModel

class MainActivity : BaseActivity<ActivityMainBinding, MainViewModel>() {

    override fun initView() {

        mBinding.vpContent.apply {
            adapter = MainAdapter(this@MainActivity)
            isUserInputEnabled = false
            offscreenPageLimit = 4
        }

        mBinding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> switchFragment(0)
                R.id.nav_forum -> switchFragment(1)
                R.id.nav_post -> switchFragment(2)
                R.id.nav_message -> switchFragment(3)
                R.id.nav_mine -> switchFragment(4)
            }
            true
        }
    }

    override fun onResume() {
        super.onResume()
        mViewModel.getUserInfo()
    }

    private fun switchFragment(index: Int) {
        mBinding.vpContent.setCurrentItem(index, false)
    }
}