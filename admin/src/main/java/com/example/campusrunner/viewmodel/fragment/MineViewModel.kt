package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginAdminInfo
import com.example.campusrunner.data.model.entity.MineMenuModel
import com.example.campusrunner.data.model.response.AdminResponse
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.TokenUtil
import kotlinx.coroutines.flow.MutableStateFlow

class MineViewModel : BaseViewModel() {

    val adminInfo = MutableStateFlow<AdminResponse?>(null)

    fun getUserInfo() {
        val token = TokenUtil.getToken()
        if (token != null) {
            request({
                NetworkClient.apiService.getAdminInfo().onSuccess {
                    adminInfo.value = it
                    val loginAdminInfo = LoginAdminInfo(it, token)
                    DbManager.loginAdminDao().insertAdmin(loginAdminInfo)
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        }
    }

    fun logOut() {
        request({
            DbManager.loginAdminDao().logout()
        })
    }

    fun getMenuOptions(): List<MineMenuModel> {
        return listOf(
            MineMenuModel(0, R.drawable.ic_personal_info, "个人信息"),
            MineMenuModel(1, R.drawable.ic_review, "历史审核"),
            MineMenuModel(2, R.drawable.ic_contact_us, "联系我们"),
            MineMenuModel(3, R.drawable.ic_update_version, "版本更新"),
            MineMenuModel(4, R.drawable.ic_developer_option, "开发者选项"),
            MineMenuModel(5, R.drawable.ic_switch_account, "切换账号"),
            MineMenuModel(6, R.drawable.ic_log_out, "退出登录")
        )
    }
}