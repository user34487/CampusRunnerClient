package com.example.campusrunner.ui.activity

import android.content.Intent
import android.content.res.ColorStateList
import androidx.core.graphics.toColorInt
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.source.remote.WebSocketManager
import com.example.campusrunner.databinding.ActivityRegisterBinding
import com.example.campusrunner.service.ChatService
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.RegisterViewModel
import com.example.campusrunner.viewmodel.activity.WSAction
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RegisterActivity : BaseActivity<ActivityRegisterBinding, RegisterViewModel>() {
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
        mBinding.etAccount.doAfterTextChanged { account ->
            mViewModel.checkAccount(account.toString())
        }

        mBinding.etPassword1.doAfterTextChanged { password ->
            mViewModel.checkFirstPassword(password.toString())
        }

        mBinding.etPassword2.doAfterTextChanged { password ->
            mViewModel.checkSecondPassword(password.toString())
        }

        mBinding.btnRegister.singleClick {
            mViewModel.register(
                mBinding.etAccount.text.toString(),
                mBinding.etPassword1.text.toString(),
                mBinding.etPassword2.text.toString()
            )
        }

        mBinding.btnReturn.singleClick {
            finish()
        }
    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.isRegisterSuccess.collectLatest {
                    if (it) {
                        when (mViewModel.action) {
                            WSAction.CONNECT_WS -> {
                                WebSocketManager.connect()
                            }

                            WSAction.RECONNECT_WS -> {
                                WebSocketManager.reconnect()
                            }

                            else -> {
                                startService(Intent(this@RegisterActivity, ChatService::class.java))
                            }
                        }

                        val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                        startActivity(intent)
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.canRegisterBtnClick.collectLatest { canClick ->
                    mBinding.btnRegister.isEnabled = canClick
                    val color = if (canClick) {
                        "#FF228AD6".toColorInt()
                    } else {
                        "#FF85D4FF".toColorInt()
                    }
                    mBinding.btnRegister.backgroundTintList = ColorStateList.valueOf(color)
                }
            }
        }
    }
}