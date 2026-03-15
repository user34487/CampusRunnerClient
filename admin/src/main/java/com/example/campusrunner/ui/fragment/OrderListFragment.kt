package com.example.campusrunner.ui.fragment

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.PopupMenu
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.animation.addListener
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
import com.example.campusrunner.data.model.response.Order
import com.example.campusrunner.databinding.FragmentOrderListBinding
import com.example.campusrunner.databinding.ItemOrderAllBinding
import com.example.campusrunner.ui.activity.OrderDetailActivity
import com.example.campusrunner.util.hideKeyboard
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.OrderListViewModel
import com.example.campusrunner.viewmodel.fragment.OrderStatus
import com.example.campusrunner.viewmodel.fragment.UserType
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

class OrderListFragment : BaseFragment<FragmentOrderListBinding, OrderListViewModel>() {

    private var headerHeight = 0
    private var currentMarginTop = 0

    private var lastRawY = 0f
    private var isDragging = false
    private val touchSlop = 10f

    private lateinit var detailLauncher: ActivityResultLauncher<Intent>

    override fun initData() {
        detailLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val id = result.data?.getLongExtra("id", -1L) ?: -1L

                val temp = mBinding.rvContent.models as? List<Order>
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
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun initView() {
        mBinding.prlContent.showEmpty()

        mBinding.clTopBar.post {
            headerHeight = mBinding.clTopBar.height
            if (!mViewModel.isExpanded) {
                updateHeaderMargin(-headerHeight)
                mBinding.btnControl.text = "展开"
            } else {
                updateHeaderMargin(0)
                mBinding.btnControl.text = "收起"
            }
        }

        mBinding.btnControl.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastRawY = event.rawY
                    isDragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dy = event.rawY - lastRawY

                    if (!isDragging && abs(dy) > touchSlop) {
                        isDragging = true
                    }

                    if (isDragging) {
                        // 计算目标 margin
                        val target = (currentMarginTop + dy).toInt()
                        updateHeaderMargin(target)

                        lastRawY = event.rawY
                    }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (!isDragging) {
                        // === 点击事件 ===
                        // 如果当前是展开(0)，就收起(-height)；否则展开
                        // 允许一定的误差容忍 (比如 -10 也算展开)
                        val target = if (currentMarginTop > -headerHeight / 2) -headerHeight else 0
                        animateHeaderMargin(target)
                    } else {
                        // === 拖拽结束，自动吸附 ===
                        // 拉过一半就收起，否则回弹
                        val target = if (currentMarginTop < -headerHeight / 2) -headerHeight else 0
                        animateHeaderMargin(target)
                    }
                    isDragging = false
                    true
                }

                else -> false
            }
        }

        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16, true)
            }
            .setup {
                addType<Order>(R.layout.item_order_all)

                onBind {
                    val binding = getBinding<ItemOrderAllBinding>()
                    val model = getModel<Order>()

                    binding.run {
                        Glide.with(requireContext()).load(model.images.toFirstUrl()).into(ivCover)
                        tvTitle.text = model.title
                        tvId.text = model.id.toString()
                        tvPrice.text = model.price.toString()
                        when (model.status) {
                            0 -> {
                                tvStatus.text = "待审核"
                                tvTime.text = model.createTime
                            }

                            1 -> {
                                tvStatus.text = "待接单"
                                tvTime.text = model.auditTime
                            }

                            2 -> {
                                tvStatus.text = "待完成"
                                tvTime.text = model.grabTime
                            }

                            3 -> {
                                tvStatus.text = "待确认"
                                tvTime.text = model.deliverTime
                            }

                            4 -> {
                                tvStatus.text = "已完成"
                                tvTime.text = model.finishTime
                            }

                            -1 -> {
                                tvStatus.text = "审核不通过"
                                tvTime.text = model.auditTime
                            }

                            -2 -> {
                                tvStatus.text = "已取消"
                                tvTime.text = model.cancelTime
                            }

                        }
                    }
                }

                R.id.cl_root.onClick {
                    val model = getModel<Order>()

                    val intent = Intent(requireContext(), OrderDetailActivity::class.java)
                    intent.putExtra("id", model.id)
                    intent.putExtra("review", false)
                    detailLauncher.launch(intent)
                }
            }

        mBinding.prlContent.onRefresh {
            if (mViewModel.isRange) {
                mViewModel.getOrder(1)
            } else {
                mViewModel.getOrderById()
            }
        }

        mBinding.prlContent.onLoadMore {
            if (mViewModel.isRange) {
                mViewModel.getOrder(mViewModel.current + 1)
            }
        }

        mBinding.btnPreciseSearch.singleClick {
            val id = mBinding.etOrderId.text.toString()
            hideKeyboard()
            if (id.isNotBlank()) {
                mViewModel.orderId = id.toLong()
                mViewModel.isRange = false
                mBinding.prlContent.refresh()
            } else {
                mViewModel.orderId = null
                toast("订单编号不能为空")
            }
        }

        mBinding.tvOrderTypeSelect.singleClick {
            showStatusMenu(it)
        }

        mBinding.tvUserTypeSelect.singleClick {
            showTypeMenu(it)
        }

        mBinding.btnRangeSearch.singleClick {
            val id = mBinding.etUserId.text.toString()
            hideKeyboard()
            if (id.isNotBlank()) {
                mViewModel.userId = id.toLong()
            } else {
                mViewModel.userId = null
            }
            mViewModel.isRange = true
            mBinding.prlContent.refresh()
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

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest {
                    toast(it)
                }
            }
        }
    }

    private fun showStatusMenu(anchor: View) {
        val popup = PopupMenu(requireContext(), anchor)
        popup.menuInflater.inflate(R.menu.menu_order_status, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            mBinding.tvOrderTypeSelect.text = item.title

            val status = when (item.itemId) {
                R.id.status_all -> OrderStatus.ALL
                R.id.status_reviewing -> OrderStatus.REVIEWING
                R.id.status_waiting -> OrderStatus.WAITING
                R.id.status_performing -> OrderStatus.PERFORMING
                R.id.status_completed -> OrderStatus.COMPLETED
                R.id.status_rejected -> OrderStatus.REJECTED
                R.id.status_canceled -> OrderStatus.CANCELED
                else -> OrderStatus.ALL
            }
            mViewModel.status = status

            true
        }
        popup.show()
    }

    private fun showTypeMenu(anchor: View) {
        val popup = PopupMenu(requireContext(), anchor)
        popup.menuInflater.inflate(R.menu.menu_user_type, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            mBinding.tvUserTypeSelect.text = item.title
            val type = when (item.itemId) {
                R.id.user_all -> UserType.ALL
                R.id.user_publisher -> UserType.PUBLISHER
                R.id.user_executor -> UserType.EXECUTOR
                else -> UserType.ALL
            }
            mViewModel.userType = type

            true
        }
        popup.show()
    }

    private fun updateHeaderMargin(margin: Int) {
        if (headerHeight == 0) return

        // 限制范围：最小 -headerHeight (完全收起)，最大 0 (完全展开)
        val safeMargin = margin.coerceIn(-headerHeight, 0)

        // 获取 Params (注意：强转为 ConstraintLayout.LayoutParams)
        val params = mBinding.clTopBar.layoutParams as? ConstraintLayout.LayoutParams

        if (params != null && params.topMargin != safeMargin) {
            params.topMargin = safeMargin
            mBinding.clTopBar.layoutParams = params

            // 更新记录
            currentMarginTop = safeMargin

            // 实时更新按钮文字/图标 (可选)
            // mBinding.btnControl.text = if (safeMargin == 0) "收起" else "展开"
        }
    }

    private fun animateHeaderMargin(targetMargin: Int) {
        val animator = ValueAnimator.ofInt(currentMarginTop, targetMargin)
        animator.duration = 500
        animator.interpolator = DecelerateInterpolator()

        animator.addUpdateListener {
            updateHeaderMargin(it.animatedValue as Int)
        }

        animator.addListener(onEnd = {
            // 动画结束，更新按钮状态
            val isOpen = targetMargin == 0
            mViewModel.isExpanded = isOpen // 保存状态
            mBinding.btnControl.text = if (targetMargin == 0) "收起" else "展开"
        })

        animator.start()
    }
}