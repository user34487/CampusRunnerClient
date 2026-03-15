package com.example.campusrunner.ui.dialog

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.core.graphics.drawable.toDrawable
import androidx.recyclerview.widget.RecyclerView
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.data.model.common.IFilterItem
import com.example.campusrunner.databinding.ItemFilterMenuBinding
import com.example.campusrunner.util.dp

class FilterMenuDialog<T : IFilterItem>(
    context: Context,
    val anchorView: View,
    val list: List<T>,
    val currentItem: T,
    val onSelected: (T) -> Unit
) : PopupWindow(context) {

    private val rv = RecyclerView(context)

    init {
        contentView = rv
        width = 160.dp
        height = ViewGroup.LayoutParams.WRAP_CONTENT
        isFocusable = true
        setBackgroundDrawable(Color.WHITE.toDrawable())
        elevation = 20f

        initRecyclerView()
    }

    private fun initRecyclerView() {

        rv.linear().divider {
            setDivider(8,true)
            startVisible = true
            endVisible = true
        }.setup {
            addType<IFilterItem>(R.layout.item_filter_menu)

            onBind {
                val binding = getBinding<ItemFilterMenuBinding>()
                val model = getModel<T>()

                binding.tvStatus.text = model.getDisplayText()

                binding.ivSelected.visibility = if (model == currentItem) View.VISIBLE else View.GONE
            }

            onClick(R.id.cl_root) {
                val model = getModel<T>()
                onSelected(model)
                dismiss()
            }
        }.models = list
    }

    fun show() {
        showAsDropDown(anchorView, 0, 10)
    }
}