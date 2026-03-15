package com.example.campusrunner.ui.activity

import android.content.Intent
import android.view.View
import com.example.campusrunner.R
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.models
import com.drake.brv.utils.setup
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.entity.LoginAdminInfo
import com.example.campusrunner.data.model.entity.MineMenuModel
import com.example.campusrunner.data.model.entity.Role
import com.example.campusrunner.databinding.ActivitySwitchBinding
import com.example.campusrunner.databinding.ItemUserAccountBinding
import com.example.campusrunner.ui.dialog.GeneralDialog
import com.example.campusrunner.util.UrlUtil
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.SwitchViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SwitchActivity : BaseActivity<ActivitySwitchBinding, SwitchViewModel>() {

    override fun initData() {
        mViewModel.getAllUsers()
    }

    override fun initView() {
        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.rvAccount.linear()
            .divider(R.drawable.shape_width0_0_corner0_ffeeeeee_size_height1)
            .setup {
                addType<LoginAdminInfo>(R.layout.item_user_account)
                addType<MineMenuModel>(R.layout.item_user_account)

                onBind {
                    val binding = getBinding<ItemUserAccountBinding>()
                    val model = getModel<Any>()

                    if (model is LoginAdminInfo) {
                        if (model.isCurrentLogin) {
                            binding.ivCurrentLogin.visibility = View.VISIBLE
                        } else {
                            binding.ivCurrentLogin.visibility = View.GONE
                        }

                        Glide.with(this@SwitchActivity)
                            .load(UrlUtil.getUrl() + model.avatarUrl)
                            .circleCrop()
                            .into(binding.ivAvatar)

                        binding.tvNickname.text = model.nickname

                        if (modelPosition == 0) {
                            binding.clRoot.setBackgroundResource(R.drawable.shape_width0_0_top_corner16_ffffffff)
                        } else {
                            binding.clRoot.setBackgroundResource(R.drawable.shape_width0_0_corner0_ffffffff)
                        }
                    } else if (model is MineMenuModel) {
                        binding.ivCurrentLogin.visibility = View.GONE
                        binding.ivAvatar.setImageResource(model.iconRes)
                        binding.tvNickname.text = model.text
                        binding.clRoot.setBackgroundResource(R.drawable.shape_width0_0_bottom_corner16_ffffffff)
                    }
                }

                onClick(R.id.cl_root) {
                    val model = getModel<Any>()

                    if (model is LoginAdminInfo) {
                        if (!model.isCurrentLogin) {
                            mViewModel.switchAccount(model.token)
                        }
                    } else if (model is MineMenuModel) {
                        val intent = Intent(this@SwitchActivity, LoginActivity::class.java)
                        intent.putExtra("return", true)
                        startActivity(intent)
                    }
                }

                onLongClick(R.id.cl_root) {
                    val model = getModel<Any>()

                    if (model is LoginAdminInfo) {
                        if (!model.isCurrentLogin) {
                            GeneralDialog(
                                context = this@SwitchActivity,
                                title = "确认删除",
                                onConfirm = {
                                    mViewModel.deleteAccount(model.username)
                                }
                            ).show()
                        }
                    }
                }
            }
    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.userList.collectLatest {
                    mBinding.rvAccount.models = it
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest {
                    toast(it)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.switchData.collectLatest {
                    if (it.isSwitchSuccess) {
                        val start = when (it.role) {
                            Role.ADMIN, Role.SUPER -> true
                            Role.OTHER -> false
                        }

                        if (start) {
                            val intent = Intent(this@SwitchActivity, MainActivity::class.java)
                            intent.putExtra("role", it.role.name)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        } else {
                            toast("未知身份！")
                        }
                    }
                }
            }
        }
    }
}