package com.example.campusrunner.ui.activity

import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityDeveloperBinding
import com.example.campusrunner.util.UrlUtil
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.DeveloperViewModel

class DeveloperActivity : BaseActivity<ActivityDeveloperBinding, DeveloperViewModel>() {
    override fun initView() {
        val originalURL = UrlUtil.getUrl()
        val originalWS = UrlUtil.getWs()
        mBinding.etUrl.setText(originalURL)
        mBinding.etWs.setText(originalWS)

        mBinding.btnSave1.singleClick {
            UrlUtil.saveUrl(mBinding.etUrl.text.toString())
            toast("保存成功")
        }

        mBinding.btnSave2.singleClick {
            UrlUtil.saveWs(mBinding.etWs.text.toString())
            toast("保存成功")
        }

        mBinding.btnReturn.singleClick {
            finish()
        }
    }
}