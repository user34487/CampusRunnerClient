package com.example.campusrunner.ui.activity

import android.content.Intent
import android.content.res.ColorStateList
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityLoginBinding
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.activity.LoginViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.core.graphics.toColorInt
import androidx.core.widget.doAfterTextChanged
import com.example.campusrunner.data.source.remote.WebSocketManager
import com.example.campusrunner.service.ChatService
import com.example.campusrunner.util.longClick
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.WSAction

class LoginActivity : BaseActivity<ActivityLoginBinding, LoginViewModel>() {


    override fun initData() {
        val action = intent.getIntExtra("action", -1)
        mViewModel.action = when (action) {
            0 -> WSAction.START_SERVICE
            1 -> WSAction.CONNECT_WS
            2 -> WSAction.RECONNECT_WS
            else -> WSAction.START_SERVICE
        }
    }

    override fun initView() {

        when(mViewModel.action){
            WSAction.CONNECT_WS,WSAction.RECONNECT_WS->{
                mBinding.btnReturn.visibility = View.VISIBLE
            }
            else -> {
                mBinding.btnReturn.visibility = View.GONE
            }
        }

        mBinding.etAccount.doAfterTextChanged { account ->
            mViewModel.checkAccount(account.toString())
        }


        mBinding.etPassword.doAfterTextChanged { password ->
            mViewModel.checkPassword(password.toString())
        }

        mBinding.tvTitle.longClick {
            startActivity(Intent(this, DeveloperActivity::class.java))
        }

        mBinding.btnLogin.singleClick {
            mViewModel.login(
                mBinding.etAccount.text.toString(),
                mBinding.etPassword.text.toString()
            )
        }

        mBinding.btnRegister.singleClick {
            val intent = Intent(this, RegisterActivity::class.java)
            when(mViewModel.action){
                WSAction.CONNECT_WS->{
                    intent.putExtra("action",1)
                }
                WSAction.RECONNECT_WS->{
                    intent.putExtra("action",2)
                }
                else -> {
                    intent.putExtra("action",0)
                }
            }
            startActivity(intent)
        }

        mBinding.btnReturn.singleClick {
            finish()
        }
    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.canLoginBtnClick.collectLatest { canClick ->
                    mBinding.btnLogin.isEnabled = canClick
                    val color = if (canClick) {
                        "#FF228AD6".toColorInt()
                    } else {
                        "#FF85D4FF".toColorInt()
                    }
                    mBinding.btnLogin.backgroundTintList = ColorStateList.valueOf(color)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.isLoginSuccess.collectLatest {
                    if (it) {
                        when(mViewModel.action){
                            WSAction.CONNECT_WS->{
                                WebSocketManager.connect()
                            }
                            WSAction.RECONNECT_WS->{
                                WebSocketManager.reconnect()
                            }
                            else -> {
                                startService(Intent(this@LoginActivity, ChatService::class.java))
                            }
                        }

                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                }
            }
        }
    }
}