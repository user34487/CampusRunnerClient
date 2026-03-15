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
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.databinding.FragmentGeneralListBinding
import com.example.campusrunner.databinding.ItemPostOtherBinding
import com.example.campusrunner.ui.activity.PostDetailActivity
import com.example.campusrunner.util.toUrls
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.fragment.OtherPostListViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OtherPostListFragment : BaseFragment<FragmentGeneralListBinding, OtherPostListViewModel>() {

    companion object {
        private const val ARG_USER_ID = "arg_user_id"

        fun newInstance(userId: Long): OtherPostListFragment {
            return OtherPostListFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_USER_ID, userId)
                }
            }
        }
    }

    override fun initData() {

        mViewModel.id = arguments?.getLong(ARG_USER_ID, -1L) ?: -1L
        mViewModel.getOtherPost(1)
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16, true)
            }
            .setup {
                addType<PostResponse>(R.layout.item_post_other)

                onBind {
                    val model = getModel<PostResponse>()
                    val binding = getBinding<ItemPostOtherBinding>()

                    binding.run {
                        tvContent.text = model.content

                        val imageViews = listOf(ivMedia1, ivMedia2, ivMedia3)
                        val medias = model.media.toUrls()
                        val size = medias.size
                        if (size > 3) {
                            for (i in 0..<3) {
                                Glide.with(this@OtherPostListFragment).load(medias[i])
                                    .into(imageViews[i])
                            }
                            tvRemain.text = "剩余${size - 3}项"
                        } else if (size in 1..3) {
                            for (i in 0..<size) {
                                Glide.with(this@OtherPostListFragment).load(medias[i])
                                    .into(imageViews[i])
                            }
                            for (i in size..<3) {
                                imageViews[i].visibility = View.GONE
                            }
                            tvRemain.visibility = View.GONE
                        } else {
                            llMedia.visibility = View.GONE
                        }

                        tvLike.text = model.likeCount.toString()
                        tvComment.text = model.commentCount.toString()
                    }
                }

                R.id.ll_root.onClick {
                    val model = getModel<PostResponse>()

                    val intent = Intent(requireContext(), PostDetailActivity::class.java)
                    intent.putExtra("id", model.id)
                    startActivity(intent)
                }

                mBinding.prlContent.onRefresh {
                    mViewModel.getOtherPost(1)
                }

                mBinding.prlContent.onLoadMore {
                    mViewModel.getOtherPost(mViewModel.current + 1)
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