package com.example.campusrunner.ui.fragment

import android.content.Intent
import android.view.View
import com.example.campusrunner.R
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.models
import com.drake.brv.utils.setup
import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.data.model.entity.ChatSession
import com.example.campusrunner.databinding.FragmentMessageBinding
import com.example.campusrunner.databinding.ItemMediaPreviewBinding
import com.example.campusrunner.databinding.ItemMessagePreviewBinding
import com.example.campusrunner.ui.activity.ChatActivity
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.viewmodel.fragment.MessageViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MessageFragment : BaseFragment<FragmentMessageBinding, MessageViewModel>() {

    override fun initData() {
        mViewModel.setSessions()
    }

    override fun initView() {
        mBinding.rvContent.linear()
            .divider {
                setDrawable(R.drawable.shape_width0_0_corner0_ffeeeeee_size_height1)
            }
            .setup {
                addType<ChatSession>(R.layout.item_message_preview)

                onBind {
                    val model = getModel<ChatSession>()
                    val binding = getBinding<ItemMessagePreviewBinding>()

                    if (model.unreadCount > 0) {
                        binding.tvCount.visibility = View.VISIBLE
                        binding.tvCount.text = model.unreadCount.toString()
                    } else {
                        binding.tvCount.visibility = View.GONE
                    }

                    Glide.with(requireContext())
                        .load(model.targetAvatar.toFullUrl())
                        .error(R.mipmap.ic_logo_round)
                        .circleCrop()
                        .into(binding.ivAvatar)

                    binding.tvNickname.text = model.targetName ?: "未知用户"
                    binding.tvMessage.text = model.lastMsgContent
                    binding.tvTime.text = model.lastMsgTime.replace(" ", "\n")
                }

                R.id.cl_root.onClick {
                    val model = getModel<ChatSession>()

                    val intent = Intent(requireContext(), ChatActivity::class.java)
                    intent.putExtra("id", model.targetId)
                    intent.putExtra("name", model.targetName)
                    startActivity(intent)
                }
            }
    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.sessions.collectLatest {
                    mBinding.rvContent.models = it
                }
            }
        }
    }

}