package com.example.windowsstylefilemanager.ui.screens.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 地址栏组件，以面包屑形式展示当前路径并支持逐级跳转。
 * 样式模仿 Windows 文件管理器的地址栏。
 */
@Composable
fun AddressBar(
    currentPath: String,
    onNavigateToIndex: (Int) -> Unit,
    onNavigateUp: () -> Unit
) {
    val pathParts = currentPath.split("/").filter { it.isNotEmpty() }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 返回上级按钮
            IconButton(
                onClick = onNavigateUp,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "上级目录",
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(4.dp))

            // 根路径
            Text(
                text = "/",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable { onNavigateToIndex(-1) }
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            )

            // 逐级路径段
            pathParts.forEachIndexed { index, part ->
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val isLast = index == pathParts.size - 1
                Text(
                    text = part,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isLast) FontWeight.Bold else FontWeight.Normal,
                    color = if (isLast)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable(enabled = !isLast) { onNavigateToIndex(index) }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                )
            }
        }
    }
}
