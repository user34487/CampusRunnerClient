package com.example.campusrunner.ui.activity

import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityContactBinding
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.activity.ContactViewModel

class ContactActivity : BaseActivity<ActivityContactBinding, ContactViewModel>() {

    override fun initView() {
        mBinding.btnReturn.singleClick {
            finish()
        }
    }

}