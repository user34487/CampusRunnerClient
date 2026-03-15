package com.example.campusrunner.ui.activity

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.entity.Role
import com.example.campusrunner.databinding.ActivityMainBinding
import com.example.campusrunner.ui.adapter.AdminAdapter
import com.example.campusrunner.ui.adapter.SuperAdapter
import com.example.campusrunner.viewmodel.activity.MainViewModel

class MainActivity : BaseActivity<ActivityMainBinding, MainViewModel>() {

    private var role = Role.OTHER

    override fun initData() {
        val name = intent.getStringExtra("role")

        role = Role.from(name)
    }

    override fun initView() {

        if(role == Role.OTHER){
            mBinding.slRoot.showError()
        }else{
            val mainAdapter = if(role  == Role.SUPER) SuperAdapter(this) else AdminAdapter(this)

            mBinding.vpContent.apply {
                adapter = mainAdapter
                isUserInputEnabled = false
                offscreenPageLimit = 1
            }

            mBinding.bottomNav.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_home -> switchFragment(0)
                    R.id.nav_mine -> switchFragment(1)
                }
                true
            }
        }
    }

    private fun switchFragment(index: Int) {
        mBinding.vpContent.setCurrentItem(index, false)
    }

}