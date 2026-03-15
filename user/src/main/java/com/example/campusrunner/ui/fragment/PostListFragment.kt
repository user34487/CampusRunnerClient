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
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.databinding.FragmentPostListBinding
import com.example.campusrunner.databinding.ItemPostMineBinding
import com.example.campusrunner.ui.dialog.FilterMenuDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFirstUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.ui.activity.MyPostDetailActivity
import com.example.campusrunner.viewmodel.fragment.PostListViewModel
import com.example.campusrunner.viewmodel.fragment.PostStatus
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PostListFragment : BaseFragment<FragmentPostListBinding, PostListViewModel>() {

    private lateinit var detailLauncher: ActivityResultLauncher<Intent>

    override fun initData() {
        detailLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val id = result.data?.getLongExtra("id", -1L) ?: -1L

                val temp = mBinding.rvContent.models as? List<PostResponse>
                if (temp != null && id != -1L) {
                    val position = temp.indexOfFirst {
                        it.id == id
                    }
                    if (position != -1) {
                        if (mViewModel.status == PostStatus.ALL) {
                            mViewModel.getPostByIdToUpdate(id, position)
                        } else {
                            mBinding.rvContent.mutable.removeAt(position)
                            mBinding.rvContent.bindingAdapter.notifyItemRemoved(position)
                        }
                    }
                }
            }
        }
        mViewModel.getPostList(1)
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                startVisible = true
                endVisible = true
                setDivider(16,true)
            }
            .setup {
                addType<PostResponse>(R.layout.item_post_mine)

                onBind {
                    val model = getModel<PostResponse>()
                    val binding = getBinding<ItemPostMineBinding>()

                    binding.run {
                        tvTitle.text = model.title
                        tvView.text = model.viewCount.toString()
                        tvLike.text = model.likeCount.toString()
                        tvCollect.text = model.collectCount.toString()
                        tvComment.text = model.commentCount.toString()
                        if(model.media!=null) {
                            Glide.with(this@PostListFragment).load(model.media.toFirstUrl()).centerCrop().into(ivCover)
                        }else{
                            ivCover.setImageResource(R.drawable.ic_no_image)
                        }

                        when (model.status) {
                            0 -> {
                                tvTime.text = model.createTime + "提交"
                                tvStatus.text = "待审核"
                            }

                            1 -> {
                                tvTime.text = model.auditTime + "审核通过"
                                tvStatus.text = "已发布"
                            }

                            -1 -> {
                                tvTime.text = model.auditTime + "审核不通过"
                                tvStatus.text = "审核不通过"
                            }

                            -2 -> {
                                tvTime.text = model.removeTime + "下架"
                                tvStatus.text = "已下架"
                            }
                        }
                    }
                }

                R.id.cl_root.onClick {
                    val model = getModel<PostResponse>()

                    val intent = Intent(requireContext(), MyPostDetailActivity::class.java)
                    intent.putExtra("id", model.id)
                    detailLauncher.launch(intent)
                }
            }

        mBinding.btnFilter.singleClick {
            FilterMenuDialog(
                context = requireContext(),
                anchorView = it,
                list = PostStatus.entries,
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
            mViewModel.getPostList(1)
        }

        mBinding.prlContent.onLoadMore {
            mViewModel.getPostList(mViewModel.current + 1)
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