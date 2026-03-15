package com.example.campusrunner.ui.fragment

import android.content.Intent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.data.model.entity.MineMenuModel
import com.example.campusrunner.databinding.FragmentMineBinding
import com.example.campusrunner.databinding.ItemMenuBinding
import com.example.campusrunner.ui.activity.ContactActivity
import com.example.campusrunner.ui.activity.DeveloperActivity
import com.example.campusrunner.ui.activity.LoginActivity
import com.example.campusrunner.ui.activity.SwitchActivity
import com.example.campusrunner.ui.activity.VersionActivity
import com.example.campusrunner.util.UrlUtil
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.MineViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MineFragment : BaseFragment<FragmentMineBinding, MineViewModel>(){

    override fun initData() {
        mViewModel.getUserInfo()
    }

    override fun initView() {
        mBinding.rvMenu.linear()
            .divider(R.drawable.shape_width0_0_corner0_ffeeeeee_size_height1)
            .setup {
                addType<MineMenuModel>(R.layout.item_menu)

                onBind {
                    val binding = getBinding<ItemMenuBinding>()
                    val model = getModel<MineMenuModel>()

                    when (modelPosition) {
                        0 -> {
                            binding.clRoot.setBackgroundResource(R.drawable.shape_width0_0_top_corner16_ffffffff)
                        }

                        modelCount - 1 -> {
                            binding.clRoot.setBackgroundResource(R.drawable.shape_width0_0_bottom_corner16_ffffffff)
                        }

                        else -> {
                            binding.clRoot.setBackgroundResource(R.drawable.shape_width0_0_corner0_ffffffff)
                        }
                    }

                    binding.ivMenu.setImageResource(model.iconRes)
                    binding.tvMenu.text = model.text
                }

                onClick(R.id.cl_root) {
                    val model = getModel<MineMenuModel>()

                    onMenuClick(model.id)
                }
            }.models = mViewModel.getMenuOptions()
    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.adminInfo.collectLatest { info ->
                    if (info != null) {
                        mBinding.run {
                            Glide.with(this@MineFragment)
                                .load(UrlUtil.getUrl() + info.avatar)
                                .circleCrop()
                                .into(ivAvatar)
                            tvNickname.text = info.nickname
                            tvId.text = info.id.toString()
                        }
                    }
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
    }

    private fun onMenuClick(id: Int) {
        when (id) {
            0 -> {

            }

            1 -> {

            }

            2 -> {
                startActivity(Intent(requireContext(), ContactActivity::class.java))
            }

            3 -> {
                startActivity(Intent(requireContext(), VersionActivity::class.java))
            }

            4 -> {
                startActivity(Intent(requireContext(), DeveloperActivity::class.java))
            }

            5 -> {
                startActivity(Intent(requireContext(), SwitchActivity::class.java))
            }

            6 -> {
                mViewModel.logOut()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.putExtra("return", false)
                startActivity(intent)
                requireActivity().finish()
            }
        }
    }

}