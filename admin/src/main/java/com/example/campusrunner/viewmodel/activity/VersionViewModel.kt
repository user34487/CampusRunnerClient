package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.util.AppInfoUtil

class VersionViewModel : BaseViewModel() {

    fun getVersionName(): String {
        return AppInfoUtil.versionName ?: "未知版本"
    }

}