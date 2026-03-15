package com.example.campusrunner.ui.activity

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.bindingAdapter
import com.drake.brv.utils.grid
import com.drake.brv.utils.models
import com.drake.brv.utils.mutable
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.databinding.ActivitySearchOrderBinding
import com.example.campusrunner.databinding.ItemOrderBinding
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toNoSecond
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.SearchOrderViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SearchOrderActivity : BaseActivity<ActivitySearchOrderBinding, SearchOrderViewModel>() {

    private lateinit var detailLauncher: ActivityResultLauncher<Intent>

    override fun initData() {
        detailLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val isGrab = result.data?.getBooleanExtra("isGrab", true) ?: true
            if (isGrab) {
                if (result.resultCode == RESULT_OK) {
                    val id = result.data?.getLongExtra("id", -1L) ?: -1L

                    val currentList = mBinding.rvContent.models as? List<OrderResponse>

                    if (currentList != null && id != -1L) {

                        val position = currentList.indexOfFirst { it.id == id }

                        if (position != -1) {
                            mBinding.rvContent.mutable.removeAt(position)
                            mBinding.rvContent.bindingAdapter.notifyItemRemoved(position)
                        }
                    }
                }
            }
        }
    }

    override fun initView() {
        mBinding.prlContent.showEmpty()

        mBinding.rvContent.grid(2).setup {
            addType<OrderResponse>(R.layout.item_order)

            onBind {
                val model = getModel<OrderResponse>()
                val binding = getBinding<ItemOrderBinding>()

                binding.run {
                    tvContent.text = model.content
                    tvCoin.text = model.price.toString()
                    tvNickname.text = model.publisherNickname
                    tvTime.text = model.auditTime.toNoSecond() + "发布"

                    Glide.with(this@SearchOrderActivity).load(model.images.toFirstUrl())
                        .into(ivCover)
                    Glide.with(this@SearchOrderActivity).load(model.publisherAvatar.toFullUrl())
                        .into(ivAvatar)
                }
            }

            R.id.cl_root.onClick {
                val model = getModel<OrderResponse>()

                val intent = Intent(this@SearchOrderActivity, OrderDetailActivity::class.java)
                intent.putExtra("id", model.id)
                detailLauncher.launch(intent)
            }
        }

        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.btnSearch.singleClick {
            val k = mBinding.etKeyword.text.toString()
            if (k.isNotBlank()) {
                mViewModel.keyword = k
                mBinding.prlContent.refresh()
            }
        }

        mBinding.prlContent.onRefresh {
            mViewModel.getHomeByKeyword(1)
        }

        mBinding.prlContent.onLoadMore {
            mViewModel.getHomeByKeyword(mViewModel.current + 1)
        }
    }

    override fun initObserver() {
        super.initObserver()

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