package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginUserInfo
import com.example.campusrunner.data.model.entity.MineMenuModel
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.UserInfoUtil
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class SwitchViewModel : BaseViewModel() {

    val userList = MutableStateFlow<List<Any>?>(null)

    val isSwitchSuccess = MutableSharedFlow<Boolean>()

    fun getAllUsers() {
        request({
            val users = DbManager.loginUserDao().getAllUsers()
            val data = mutableListOf<Any>()
            data.addAll(users)
            data.add(MineMenuModel(0, R.drawable.ic_add, "添加新账号"))
            userList.value = data
        })
    }

    fun switchAccount(token: String) {
        val previousToken = UserInfoUtil.getToken() ?: ""
        UserInfoUtil.saveToken(token)
        request({
            NetworkClient.apiService.getUserInfo().onSuccess {
                UserInfoUtil.saveUserInfo(it.id,it.nickname,it.avatar)
                DbManager.initUserDb(it.id)
                val loginUserInfo = LoginUserInfo(it, token)
                DbManager.loginUserDao().saveLoginUser(loginUserInfo)
                isSwitchSuccess.emit(true)
            }.onFailure {
                UserInfoUtil.saveToken(previousToken)
                errorMsg.emit(it)
            }
        }, {
            UserInfoUtil.saveToken(previousToken)
        })
    }

    fun deleteAccount(name: String) {
        request({
            if (DbManager.loginUserDao().deleteUserByName(name) > 0) {
                getAllUsers()
            }
        })
    }
}