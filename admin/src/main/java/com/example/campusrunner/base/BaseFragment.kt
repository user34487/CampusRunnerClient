package com.example.campusrunner.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.viewbinding.ViewBinding
import java.lang.reflect.ParameterizedType

abstract class BaseFragment<VB : ViewBinding, VM : ViewModel> : Fragment() {

    private var _binding: VB? = null

    protected val mBinding get() = _binding!!

    protected lateinit var mViewModel: VM

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        initViewBinding(inflater,container)
        initViewModel()
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initData()
        initView()
        initObserver()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    open fun initView() {}
    open fun initData() {}
    open fun initObserver() {}

    @Suppress("UNCHECKED_CAST")
    private fun initViewBinding(inflater: LayoutInflater, container: ViewGroup?){
        try {
            val type = javaClass.genericSuperclass
            if (type is ParameterizedType) {
                val clazz = type.actualTypeArguments[0] as Class<VB>
                val method = clazz.getMethod(
                    "inflate",
                    LayoutInflater::class.java,
                    ViewGroup::class.java,
                    Boolean::class.javaPrimitiveType
                )
                _binding = method.invoke(null, inflater, container, false) as VB
            } else {
                throw IllegalArgumentException("BaseFragment 必须声明泛型参数：VB")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw RuntimeException("BaseFragment ViewBinding初始化失败：${e.message}")
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun initViewModel() {
        try {
            val type = javaClass.genericSuperclass
            if (type is ParameterizedType) {
                val modelClass = type.actualTypeArguments[1] as Class<VM>
                mViewModel = ViewModelProvider(this)[modelClass]
            }else {
                throw IllegalArgumentException("BaseFragment 必须声明泛型参数：VM")
            }
        }catch (e: Exception) {
            e.printStackTrace()
            throw RuntimeException("BaseFragment ViewModel初始化失败：${e.message}")
        }
    }
}