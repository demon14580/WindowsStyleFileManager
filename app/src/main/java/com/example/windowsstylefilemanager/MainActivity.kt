package com.example.windowsstylefilemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.windowsstylefilemanager.ui.screens.FileManagerScreen
import com.example.windowsstylefilemanager.ui.theme.WindowsStyleFileManagerTheme
import com.example.windowsstylefilemanager.util.PermissionHelper
import com.example.windowsstylefilemanager.viewmodel.FileManagerViewModel

/**
 * 主 Activity，文件管理器入口。
 * 启动时检查存储权限，未授权则引导用户开启。
 */
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            // 如果普通权限未通过，尝试引导到 MANAGE_EXTERNAL_STORAGE 设置页
            if (!PermissionHelper.hasStoragePermission(this)) {
                PermissionHelper.openManageStorageSettings(this)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 检查并请求存储权限
        if (!PermissionHelper.hasStoragePermission(this)) {
            requestPermissions()
        }

        setContent {
            val darkTheme = isSystemInDarkTheme()
            WindowsStyleFileManagerTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: FileManagerViewModel = viewModel()
                    FileManagerScreen(viewModel = viewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 从设置页返回后刷新权限状态
    }

    private fun requestPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            PermissionHelper.openManageStorageSettings(this)
        } else {
            requestPermissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        }
    }
}
