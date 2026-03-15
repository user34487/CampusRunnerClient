package com.example.campusrunner.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.models
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.databinding.FragmentGeneralListBinding
import com.example.campusrunner.databinding.ItemOrderAcceptBinding
import com.example.campusrunner.ui.activity.AcceptOrderDetailActivity
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.OtherOrderGrabListViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OtherOrderGrabListFragment : BaseFragment<FragmentGeneralListBinding, OtherOrderGrabListViewModel>() {

    companion object {
        private const val ARG_USER_ID = "arg_user_id"

        fun newInstance(userId: Long): OtherOrderGrabListFragment {
            return OtherOrderGrabListFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_USER_ID, userId)
                }
            }
        }
    }

    override fun initData() {

        mViewModel.id = arguments?.getLong(ARG_USER_ID, -1L) ?: -1L
        mViewModel.getOtherOrderGrabbed(1)
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16, true)
            }
            .setup {
                addType<OrderResponse>(R.layout.item_order_accept)

                onBind {
                    val model = getModel<OrderResponse>()
                    val binding = getBinding<ItemOrderAcceptBinding>()

                    binding.run {
                        tvTitle.text = model.title
                        tvNickname.text = model.publisherNickname
                        tvCoin.text = model.price.toString()
                        Glide.with(this@OtherOrderGrabListFragment).load(model.images.toFirstUrl())
                            .into(ivCover)
                        Glide.with(this@OtherOrderGrabListFragment)
                            .load(model.publisherAvatar.toFirstUrl())
                            .into(ivAvatar)

                        tvStatus.visibility = View.GONE
                    }
                }

                R.id.cl_root.onClick {
                    val model = getModel<OrderResponse>()

                    val intent = Intent(requireContext(), AcceptOrderDetailActivity::class.java)
                    intent.putExtra("id", model.id)
                    startActivity(intent)
                }

                mBinding.prlContent.onRefresh {
                    mViewModel.getOtherOrderGrabbed(1)
                }

                mBinding.prlContent.onLoadMore {
                    mViewModel.getOtherOrderGrabbed(mViewModel.current + 1)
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