package com.example.campusrunner.ui.fragment

import android.content.res.ColorStateList
import androidx.core.graphics.toColorInt
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.databinding.FragmentRegisterBinding
import com.example.campusrunner.ui.dialog.ConfirmDialog
import com.example.campusrunner.ui.dialog.GeneralDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.RegisterViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RegisterFragment : BaseFragment<FragmentRegisterBinding, RegisterViewModel>() {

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
    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest { msg ->
                    toast(msg)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.isRegisterSuccess.collectLatest {
                    if (it) {
                        ConfirmDialog(
                            context = requireContext(),
                            title = "账号创建成功，请妥善保存"
                        ).show()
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