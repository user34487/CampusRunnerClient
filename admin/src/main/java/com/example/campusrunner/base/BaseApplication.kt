package com.example.campusrunner.base

import android.app.Application
import android.graphics.Color
import com.drake.brv.PageRefreshLayout
import com.drake.statelayout.StateConfig
import com.example.campusrunner.R
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.util.AppInfoUtil
import com.example.campusrunner.util.SPUtil
import com.scwang.smart.refresh.footer.ClassicsFooter
import com.scwang.smart.refresh.header.MaterialHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout

class BaseApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        SPUtil.init(this)
        AppInfoUtil.init(this)

        DbManager.init(this)

        StateConfig.apply {
            emptyLayout = R.layout.layout_empty
            errorLayout = R.layout.layout_error
            loadingLayout = R.layout.layout_loading
        }

        PageRefreshLayout.apply {
            refreshEnableWhenEmpty = true
            refreshEnableWhenError = true
        }

        SmartRefreshLayout.setDefaultRefreshHeaderCreator { context, layout -> MaterialHeader(this) }
        SmartRefreshLayout.setDefaultRefreshFooterCreator { context, layout -> ClassicsFooter(this) }

    }
}