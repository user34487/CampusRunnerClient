package com.example.campusrunner.ui.activity

import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.common.IPreviewMedia
import com.example.campusrunner.databinding.ActivityMediaPreviewBinding
import com.example.campusrunner.ui.adapter.MediaPreviewAdapter
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.activity.MediaPreviewViewModel

class MediaPreviewActivity : BaseActivity<ActivityMediaPreviewBinding, MediaPreviewViewModel>() {

    // 需要传入两个参数：整个列表，和当前点击的位置
    // 由于 Uri 不能直接序列化传太多，建议传一个全局单例的 DataHolder，或者如果是本地 Uri，传 String 列表

    override fun initView() {
        // 假设我们通过 intent 拿到了 list 和 position
        val position = intent.getIntExtra("position", 0)
        // 简单演示：真实场景建议用单例传大列表，Intent 传大列表会崩
        val list = MediaDataHolder.previewList

        val adapter = MediaPreviewAdapter(list)
        mBinding.vpPreview.adapter = adapter
        mBinding.vpPreview.setCurrentItem(position, false)

        mBinding.ivClose.singleClick {
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        (mBinding.vpPreview.adapter as? MediaPreviewAdapter)?.currentPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        // 确保所有 Player 释放
        (mBinding.vpPreview.adapter as? MediaPreviewAdapter)?.currentPlayer?.release()
        MediaDataHolder.previewList = emptyList() // 清理引用
    }
}

// 临时数据持有者 (解决 Intent 传大图列表崩溃问题)
object MediaDataHolder {
    var previewList: List<IPreviewMedia> = emptyList()
}