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
import com.example.campusrunner.databinding.FragmentOrderListBinding
import com.example.campusrunner.databinding.ItemOrderMineBinding
import com.example.campusrunner.ui.activity.MyOrderDetailActivity
import com.example.campusrunner.ui.dialog.FilterMenuDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.OrderListViewModel
import com.example.campusrunner.viewmodel.fragment.OrderStatus
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OrderListFragment : BaseFragment<FragmentOrderListBinding, OrderListViewModel>() {

    private lateinit var detailLauncher: ActivityResultLauncher<Intent>

    override fun initData() {
        detailLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val id = result.data?.getLongExtra("id", -1L) ?: -1L

                val temp = mBinding.rvContent.models as? List<OrderResponse>
                if (temp != null && id != -1L) {
                    val position = temp.indexOfFirst {
                        it.id == id
                    }
                    if (position != -1) {
                        if (mViewModel.status == OrderStatus.ALL) {
                            mViewModel.getOrderByIdToUpdate(id, position)
                        } else {
                            mBinding.rvContent.mutable.removeAt(position)
                            mBinding.rvContent.bindingAdapter.notifyItemRemoved(position)
                        }
                    }
                }
            }
        }
        mViewModel.getOrderList(1)
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16, true)
            }
            .setup {
                addType<OrderResponse>(R.layout.item_order_mine)

                onBind {
                    val model = getModel<OrderResponse>()
                    val binding = getBinding<ItemOrderMineBinding>()

                    binding.run {
                        tvTitle.text = model.title
                        tvCoin.text = model.price.toString()
                        Glide.with(this@OrderListFragment).load(model.images.toFirstUrl())
                            .into(ivCover)

                        when (model.status) {
                            0 -> {
                                tvTime.text = model.createTime + "提交"
                                tvStatus.text = "待审核"
                            }

                            1 -> {
                                tvTime.text = model.auditTime + "审核通过"
                                tvStatus.text = "待接单"
                            }

                            2 -> {
                                tvTime.text = model.grabTime + "被接单"
                                tvStatus.text = "待完成"
                            }

                            3 -> {
                                tvTime.text = model.deliverTime + "完成"
                                tvStatus.text = "待确认"
                            }

                            4 -> {
                                tvTime.text = model.finishTime + "确认"
                                tvStatus.text = "已完成"
                            }

                            -1 -> {
                                tvTime.text = model.auditTime + "审核不通过"
                                tvStatus.text = "审核不通过"
                            }

                            -2 -> {
                                tvTime.text = model.cancelTime + "取消"
                                tvStatus.text = "已取消"
                            }
                        }

                    }
                }

                R.id.cl_root.onClick {
                    val model = getModel<OrderResponse>()

                    val intent = Intent(requireContext(), MyOrderDetailActivity::class.java)
                    intent.putExtra("id", model.id)
                    detailLauncher.launch(intent)
                }
            }

        mBinding.btnFilter.singleClick {
            FilterMenuDialog(
                context = requireContext(),
                anchorView = it,
                list = OrderStatus.entries,
                currentItem = mViewModel.status,
                onSelected = { status ->
                    mViewModel.status = status
                    mBinding.prlContent.refresh()
                }
            ).show()
        }

        mBinding.btnReturn.singleClick {
            requireActivity().finish()
        }

        mBinding.prlContent.onRefresh {
            mViewModel.getOrderList(1)
        }

        mBinding.prlContent.onLoadMore {
            mViewModel.getOrderList(mViewModel.current + 1)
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