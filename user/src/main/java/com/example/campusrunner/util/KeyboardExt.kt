package com.example.campusrunner.util

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment

/**
 * 隐藏软键盘 (View 扩展)
 */
fun View.hideKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(windowToken, 0)
}

/**
 * 隐藏软键盘 (Activity 扩展)
 * 尝试隐藏当前 Activity 中获取焦点的 View 的键盘
 */
fun Activity.hideKeyboard() {
    // 找到当前焦点的 View，如果没有，就创建一个临时的
    val view = currentFocus ?: View(this)
    view.hideKeyboard()
}

/**
 * 隐藏软键盘 (Fragment 扩展)
 */
fun Fragment.hideKeyboard() {
    view?.hideKeyboard() ?: activity?.hideKeyboard()
}

/**
 * 显示软键盘 (View 扩展)
 * 注意：View 必须先 requestFocus
 */
fun View.showKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    this.requestFocus()
    imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
}