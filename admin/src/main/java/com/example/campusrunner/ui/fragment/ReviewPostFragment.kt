package com.example.campusrunner.ui.fragment

import android.app.Activity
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
import com.example.campusrunner.data.model.response.Post
import com.example.campusrunner.databinding.FragmentReviewPostBinding
import com.example.campusrunner.databinding.ItemPostBinding
import com.example.campusrunner.ui.activity.ReviewPostDetailActivity
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.ReviewPostViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReviewPostFragment : BaseFragment<FragmentReviewPostBinding, ReviewPostViewModel>() {
    private lateinit var detailLauncher: ActivityResultLauncher<Intent>

    override fun initData() {
        detailLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val id = result.data?.getLongExtra("id", -1L) ?: -1L

                val currentList = mBinding.rvContent.models as? List<Post>

                if (currentList != null && id != -1L) {

                    val position = currentList.indexOfFirst { it.id == id }

                    if (position != -1) {
                        mBinding.rvContent.mutable.removeAt(position)
                        mBinding.rvContent.bindingAdapter.notifyItemRemoved(position)
                    }
                }
            }
        }

        mViewModel.getPostUnreviewed(1)
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16, true)
            }
            .setup {
                addType<Post>(R.layout.item_post)

                onBind {
                    val binding = getBinding<ItemPostBinding>()
                    val model = getModel<Post>()

                    binding.run {
                        if (model.media != null) {
                            Glide.with(requireContext()).load(model.media.toFirstUrl()).centerCrop()
                                .into(ivCover)
                        } else {
                            ivCover.setImageResource(R.drawable.ic_no_image)
                        }
                        tvTitle.text = model.title
                        tvId.text = model.id.toString()
                        tvTime.text = model.createTime
                    }
                }

                R.id.cl_root.onClick {
                    val model = getModel<Post>()

                    val intent = Intent(requireContext(), ReviewPostDetailActivity::class.java)
                    intent.putExtra("id", model.id)
                    detailLauncher.launch(intent)
                }
            }

        mBinding.prlContent.onRefresh {
            mViewModel.getPostUnreviewed(1)
        }

        mBinding.prlContent.onLoadMore {
            mViewModel.getPostUnreviewed(mViewModel.current + 1)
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

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest {
                    toast(it)
                }
            }
        }
    }
}