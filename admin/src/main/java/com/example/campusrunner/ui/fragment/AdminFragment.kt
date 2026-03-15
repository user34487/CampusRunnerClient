package com.example.campusrunner.ui.fragment

import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.data.model.entity.HomeMenuModel
import com.example.campusrunner.databinding.FragmentAdminBinding
import com.example.campusrunner.databinding.ItemMenuBinding
import com.example.campusrunner.viewmodel.fragment.AdminViewModel

class AdminFragment : BaseFragment<FragmentAdminBinding, AdminViewModel>() {

    private val fragmentCache = mutableMapOf<Int, Fragment>()

    override fun initView() {

        mBinding.rvMenu.linear()
            .divider(R.drawable.shape_width0_0_corner0_ffeeeeee_size_height1)
            .setup {
                addType<HomeMenuModel>(R.layout.item_menu)

                onBind {
                    val binding = getBinding<ItemMenuBinding>()
                    val model = getModel<HomeMenuModel>()

                    binding.ivMenu.setImageResource(model.iconRes)
                    binding.tvMenu.text = model.name
                }

                onClick(R.id.cl_root) {
                    val model = getModel<HomeMenuModel>()
                    handleMenuClick(model)
                }
            }.models = mViewModel.getMenuList()

        val firstMenu = mViewModel.getMenuList().first()
        handleMenuClick(firstMenu)

        mBinding.ivMenu.setOnClickListener {
            mBinding.dlRoot.openDrawer(GravityCompat.START)
        }
    }

    private fun handleMenuClick(menu: HomeMenuModel) {
        mBinding.tvTitle.text = menu.name

        val tag = menu.id
        var fragment = fragmentCache[tag]

        if (fragment == null) {
            fragment = menu.factory.invoke()
            fragmentCache[tag] = fragment
        }

        childFragmentManager.beginTransaction()
            .replace(R.id.fv_content, fragment)
            .commitAllowingStateLoss()

        mBinding.dlRoot.closeDrawer(GravityCompat.START)
    }
}