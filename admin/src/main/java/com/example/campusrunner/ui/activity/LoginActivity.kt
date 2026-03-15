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
import com.example.campusrunner.data.model.entity.Role
import com.example.campusrunner.util.longClick
import com.example.campusrunner.util.toast

class LoginActivity : BaseActivity<ActivityLoginBinding, LoginViewModel>() {

    var isReturnBtnShown = false

    override fun initData() {
        isReturnBtnShown = intent.getBooleanExtra("return",false)
    }

    override fun initView() {

        if(isReturnBtnShown){
            mBinding.btnReturn.visibility = View.VISIBLE
            mBinding.btnReturn.singleClick {
                finish()
            }
        }else{
            mBinding.btnReturn.visibility  =View.GONE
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

    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.canLoginBtnClick.collectLatest { canClick ->
                    mBinding.btnLogin.isEnabled = canClick
                    val color = if (canClick) {
                        "#FF228AD6".toColorInt()
                    } else {
                        "#88228AD6".toColorInt()
                    }
                    mBinding.btnLogin.backgroundTintList = ColorStateList.valueOf(color)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.loginData.collectLatest {
                    if(it.isLoginSuccess){
                        val start = when(it.role){
                            Role.ADMIN,Role.SUPER -> true
                            Role.OTHER -> false
                        }

                        if(start){
                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            intent.putExtra("role",it.role.name)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }else{
                            toast("未知身份！")
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest { msg ->
                    toast(msg)
                }
            }
        }
    }
}