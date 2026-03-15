package com.example.campusrunner.base

import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.example.campusrunner.ui.dialog.PushMessageDialog
import com.example.campusrunner.util.NotificationHelper
import com.example.campusrunner.util.toast
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.lang.reflect.ParameterizedType

abstract class BaseActivity<VB : ViewBinding, VM : BaseViewModel> : AppCompatActivity() {

    protected lateinit var mBinding: VB
    protected lateinit var mViewModel: VM

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initViewBinding()
        initViewModel()

        initData()
        initView()
        initObserver()
    }

    /**
     *子类按需实现：初始化视图
     */
    open fun initView() {}

    /**
     * 子类按需实现：加载数据
     */
    open fun initData() {}

    /**
     * 子类按需实现：观察 ViewModel 数据变化
     */
    open fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest {
                    toast(it)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NotificationHelper.topPopupFlow.collect {
                    PushMessageDialog.show(it)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        PushMessageDialog.attach(this)
    }

    override fun onPause() {
        super.onPause()
        PushMessageDialog.detach()
    }

    /**
     * 获取当前类泛型中的第一个参数（VB），并创建 ViewBinding 实例
     */
    @Suppress("UNCHECKED_CAST")
    private fun initViewBinding() {
        try {
            val type = javaClass.genericSuperclass
            if (type is ParameterizedType) {
                val clazz = type.actualTypeArguments[0] as Class<VB>
                val method = clazz.getMethod("inflate", LayoutInflater::class.java)
                mBinding = method.invoke(null, layoutInflater) as VB
                setContentView(mBinding.root)
            } else {
                throw IllegalArgumentException("BaseActivity需要泛型参数：VB")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw RuntimeException("Activity ViewBinding初始化失败：${e.message}")
        }
    }

    /**
     * 获取当前类泛型中的第二个参数（VM），并创建 ViewModel 实例
     */
    @Suppress("UNCHECKED_CAST")
    private fun initViewModel() {
        try {
            val type = javaClass.genericSuperclass
            if (type is ParameterizedType) {
                val modelClass = type.actualTypeArguments[1] as Class<VM>
                mViewModel = ViewModelProvider(this)[modelClass]
            } else {
                throw IllegalArgumentException("BaseActivity必须声明泛型参数：VM")
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            throw RuntimeException("Activity ViewModel初始化失败：${e.message}")
        }
    }
}