package com.example.campusrunner.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.campusrunner.data.model.common.IPreviewMedia
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.databinding.ItemMediaPreviewBinding

class MediaPreviewAdapter(private val mediaList: List<IPreviewMedia>) :
    RecyclerView.Adapter<MediaPreviewAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMediaPreviewBinding) : RecyclerView.ViewHolder(binding.root)

    // 保存当前正在播放的 Player，方便释放
    var currentPlayer: ExoPlayer? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMediaPreviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = mediaList[position]

        when(model.getMediaType()){
            MediaType.IMAGE -> {
                holder.binding.pvVideo.visibility = View.GONE
                holder.binding.pvImage.visibility = View.VISIBLE
                Glide.with(holder.itemView)
                    .load(model.getMediaUrl())
                    .into(holder.binding.pvImage)
                holder.binding.pvImage.maximumScale = 5.0f
                holder.binding.pvImage.mediumScale = 2.0f
                holder.binding.pvImage.minimumScale = 0.5f
            }
            MediaType.VIDEO -> {
                holder.binding.pvVideo.visibility = View.VISIBLE
                holder.binding.pvImage.visibility = View.GONE
            }
            else -> {
                return
            }
        }
    }

    override fun getItemCount(): Int {
        return mediaList.size
    }

    // 关键：处理视频的生命周期
    // 当 Item 进入屏幕时初始化 Player，滑出时释放 Player
    override fun onViewAttachedToWindow(holder: ViewHolder) {
        val position = holder.layoutPosition
        if (position == -1) return
        val model = mediaList[position]

        if (model.getMediaType() == MediaType.VIDEO) {
            val context = holder.itemView.context
            val player = ExoPlayer.Builder(context).build()

            holder.binding.pvVideo.player = player
            player.setMediaItem(MediaItem.fromUri(model.getMediaUrl()))
            player.prepare()
            player.playWhenReady = false

            currentPlayer = player
        }
    }

    override fun onViewDetachedFromWindow(holder: ViewHolder) {
        val model = mediaList[holder.layoutPosition]
        if (model.getMediaType() == MediaType.VIDEO) {
            holder.binding.pvVideo.player?.release()
            holder.binding.pvVideo.player = null
        }
    }
}