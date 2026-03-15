package com.example.campusrunner.ui.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.campusrunner.data.model.entity.Role
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.SplashViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 启动页 activity
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    private var isMinDurationPassed = false
    private lateinit var mViewModel: SplashViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        mViewModel = ViewModelProvider(this)[SplashViewModel::class.java]

        initData()
        initObserver()

        splashScreen.setKeepOnScreenCondition {
            val isDataLoaded = mViewModel.role.value != null
            val isAnimFinished = isMinDurationPassed

            !(isDataLoaded && isAnimFinished)
        }
    }

    private fun initData() {
        mViewModel.getAdminToken()
        lifecycleScope.launch {
            delay(1200)
            isMinDurationPassed = true
        }
    }

    private fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.role.collectLatest {
                    if (it != null) {
                        when (it) {
                            Role.ADMIN, Role.SUPER -> {
                                val intent = Intent(this@SplashActivity, MainActivity::class.java)
                                intent.putExtra("role",it.name)
                                startActivity(intent)
                            }
                            Role.OTHER  -> {
                                val intent = Intent(this@SplashActivity, LoginActivity::class.java)
                                intent.putExtra("return", false)
                                startActivity(intent)
                            }
                        }
                        finish()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest {
                    toast(it)
                }
            }
        }
    }
}