package com.example.campusrunner.ui.fragment

import android.app.Activity.RESULT_OK
import android.content.Intent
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
import com.example.campusrunner.databinding.ItemOrderCollectBinding
import com.example.campusrunner.ui.activity.OrderDetailActivity
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.OrderCollectionListViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OrderCollectionListFragment : BaseFragment<FragmentGeneralListBinding, OrderCollectionListViewModel>() {

    private lateinit var detailLauncher: ActivityResultLauncher<Intent>

    override fun initData() {
        detailLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val isGrab = result.data?.getBooleanExtra("isGrab", true) ?: true
                val collection = result.data?.getBooleanExtra("collect", true) ?: true
                val id = result.data?.getLongExtra("id", -1L) ?: -1L

                val temp = mBinding.rvContent.models as? List<OrderResponse>
                if (temp != null && id != -1L) {
                    val position = temp.indexOfFirst {
                        it.id == id
                    }
                    if (position != -1) {
                        if (isGrab) {
                            mViewModel.getOrderByIdToUpdate(id, position)
                        } else if (!collection) {
                            mBinding.rvContent.mutable.removeAt(position)
                            mBinding.rvContent.bindingAdapter.notifyItemRemoved(position)
                        }
                    }
                }
            }
        }
        mViewModel.getCollectedOrderList(1)
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16,true)
            }
            .setup {
            addType<OrderResponse>(R.layout.item_order_collect)

            onBind {
                val model = getModel<OrderResponse>()
                val binding = getBinding<ItemOrderCollectBinding>()

                binding.run {
                    tvTitle.text = model.title
                    tvNickname.text = model.publisherNickname
                    tvCoin.text = model.price.toString()
                    Glide.with(this@OrderCollectionListFragment).load(model.images.toFirstUrl())
                        .into(ivCover)
                    Glide.with(this@OrderCollectionListFragment)
                        .load(model.publisherAvatar.toFirstUrl())
                        .into(ivAvatar)

                    tvStatus.text = when (model.status) {
                        1 -> "待接单"
                        2, 3 -> "已被接单"
                        4 -> "已完成"
                        else -> ""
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
                mViewModel.getCollectedOrderList(1)
            }

            mBinding.prlContent.onLoadMore {
                mViewModel.getCollectedOrderList(mViewModel.current + 1)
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
                mViewModel.updateOrder.collectLatest {
                    val position = it.first
                    mBinding.rvContent.mutable[position] = it.second
                    mBinding.rvContent.bindingAdapter.notifyItemChanged(position)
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