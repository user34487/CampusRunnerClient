package com.example.campusrunner.ui.activity

import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityVersionBinding
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.activity.VersionViewModel

class VersionActivity : BaseActivity<ActivityVersionBinding, VersionViewModel>(){

    override fun initView() {
        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.tvCurrentVersion.text = "当前版本：${mViewModel.getVersionName()}"
    }
}