package com.example.campusrunner.ui.activity

import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityUserInfoBinding
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.activity.UserInfoViewModel

class UserInfoActivity : BaseActivity<ActivityUserInfoBinding, UserInfoViewModel>(){

    override fun initView() {
        mBinding.btnReturn.singleClick {
            finish()
        }
    }
}