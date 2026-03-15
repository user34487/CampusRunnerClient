package com.example.campusrunner.ui.fragment

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.bindingAdapter
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.models
import com.drake.brv.utils.mutable
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.databinding.FragmentGeneralListBinding
import com.example.campusrunner.databinding.ItemOrderOtherBinding
import com.example.campusrunner.ui.activity.OrderDetailActivity
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.OtherOrderPostListViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OtherOrderPostListFragment :
    BaseFragment<FragmentGeneralListBinding, OtherOrderPostListViewModel>() {

    companion object {
        private const val ARG_USER_ID = "arg_user_id"

        fun newInstance(userId: Long): OtherOrderPostListFragment {
            return OtherOrderPostListFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_USER_ID, userId)
                }
            }
        }
    }

    private lateinit var detailLauncher: ActivityResultLauncher<Intent>

    override fun initData() {
        detailLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val isGrab = result.data?.getBooleanExtra("isGrab", true) ?: true
                if (isGrab) {
                    val id = result.data?.getLongExtra("id", -1L) ?: -1L
                    val temp = mBinding.rvContent.models as? List<OrderResponse>
                    if (temp != null && id != -1L) {
                        val position = temp.indexOfFirst {
                            it.id == id
                        }
                        if (position != -1) {
                            mBinding.rvContent.mutable.removeAt(position)
                            mBinding.rvContent.bindingAdapter.notifyItemRemoved(position)
                        }
                    }
                }


            }
        }

        mViewModel.id = arguments?.getLong(ARG_USER_ID, -1L) ?: -1L
        mViewModel.getOtherOrderPost(1)
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16, true)
            }
            .setup {
                addType<OrderResponse>(R.layout.item_order_other)

                onBind {
                    val model = getModel<OrderResponse>()
                    val binding = getBinding<ItemOrderOtherBinding>()

                    binding.run {
                        tvTitle.text = model.title
                        tvCoin.text = model.price.toString()
                        Glide.with(this@OtherOrderPostListFragment).load(model.images.toFirstUrl())
                            .into(ivCover)

                        tvStatus.text = when (model.status) {
                            1 -> "待接单"
                            4 -> "已完成"
                            else -> "异常"
                        }
                    }
                }

                R.id.cl_root.onClick {
                    val model = getModel<OrderResponse>()

                    val intent = Intent(requireContext(), OrderDetailActivity::class.java)
                    intent.putExtra("id", model.id)
                    detailLauncher.launch(intent)
                }

                mBinding.prlContent.onRefresh {
                    mViewModel.getOtherOrderPost(1)
                }

                mBinding.prlContent.onLoadMore {
                    mViewModel.getOtherOrderPost(mViewModel.current + 1)
                }
            }
    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.records.collectLatest {
                    mBinding.rvContent.models = it
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.loadEvent.collectLatest {
                    if (it) {
                        if (mViewModel.total == 0) {
                            mBinding.prlContent.showEmpty()
                        } else if (mViewModel.total == 1) {
                            mBinding.prlContent.showContent(false)
                        } else {
                            if (mViewModel.current < mViewModel.total) {
                                mBinding.prlContent.showContent(true)
                            } else {
                                mBinding.prlContent.showContent(false)
                            }
                        }
                    } else {
                        mBinding.prlContent.showError()
                    }
                }
            }
        }
    }
}