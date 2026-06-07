package com.example.windowsstylefilemanager.ui.screens.components

import android.os.Environment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 侧边栏导航面板，模仿 Windows 文件管理器的左侧导航树。
 * 提供常用目录快捷入口。
 */
@Composable
fun SideDrawer(
    currentPath: String,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
    ) {
        // 标题
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Computer,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "快速访问",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))

        Spacer(Modifier.height(8.dp))

        // 快捷入口列表
        val shortcuts = getShortcuts()

        shortcuts.forEach { (label, path, icon) ->
            val isSelected = currentPath == path

            Surface(
                color = if (isSelected)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                else
                    MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(path) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // 底部关闭按钮
        HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
        TextButton(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text("收起侧边栏")
        }
    }
}

/**
 * 返回侧边栏快捷入口数据。
 * 三元组: (显示名称, 路径, 图标)
 */
private fun getShortcuts(): List<Triple<String, String, androidx.compose.ui.graphics.vector.ImageVector>> {
    val storage = Environment.getExternalStorageDirectory().absolutePath

    return listOf(
        Triple("内部存储", storage, Icons.Filled.Storage),
        Triple("下载", "$storage/Download", Icons.Filled.Download),
        Triple("文档", "$storage/Documents", Icons.Filled.Description),
        Triple("图片", "$storage/Pictures", Icons.Filled.Image),
        Triple("音乐", "$storage/Music", Icons.Filled.MusicNote),
        Triple("视频", "$storage/Movies", Icons.Filled.Movie),
        Triple("DCIM (相册)", "$storage/DCIM", Icons.Filled.PhotoCamera),
        Triple("Android 数据", "$storage/Android", Icons.Filled.Android),
    )
}
