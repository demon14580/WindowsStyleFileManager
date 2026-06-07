package com.example.windowsstylefilemanager.ui.screens.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.windowsstylefilemanager.viewmodel.FileManagerViewModel

/**
 * 顶部工具栏，模仿 Windows 文件管理器的 Ribbon 工具栏。
 * 包含：返回/前进、复制、粘贴、删除、重命名、新建文件夹、排序、多选、视图切换等操作。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopToolbar(
    viewModel: FileManagerViewModel,
    onToggleDrawer: () -> Unit,
    onNewFolder: () -> Unit,
    onSort: () -> Unit,
    onDelete: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onToggleViewMode: () -> Unit,
    onSearch: () -> Unit
) {
    TopAppBar(
        title = { Text("文件管理器") },
        navigationIcon = {
            IconButton(onClick = onToggleDrawer) {
                Icon(Icons.Filled.Menu, contentDescription = "侧边栏")
            }
        },
        actions = {
            // 返回上级目录
            IconButton(onClick = { viewModel.navigateUp() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回上级")
            }

            // 刷新
            IconButton(onClick = { viewModel.refreshFiles() }) {
                Icon(Icons.Filled.Refresh, contentDescription = "刷新")
            }

            Spacer(Modifier.width(4.dp))

            // 多选模式下的操作
            if (viewModel.isMultiSelectMode) {
                IconButton(onClick = onSelectAll) {
                    Icon(Icons.Filled.SelectAll, contentDescription = "全选")
                }
                IconButton(onClick = onClearSelection) {
                    Icon(Icons.Filled.Deselect, contentDescription = "取消选择")
                }
                IconButton(onClick = { viewModel.copySelected() }) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "复制")
                }
                IconButton(onClick = { viewModel.cutSelected() }) {
                    Icon(Icons.Filled.ContentCut, contentDescription = "剪切")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除")
                }
            } else {
                // 粘贴（剪贴板有内容时可用）
                if (viewModel.hasClipboardContent()) {
                    IconButton(onClick = { viewModel.paste() }) {
                        Icon(Icons.Filled.ContentPaste, contentDescription = "粘贴")
                    }
                }

                // 新建文件夹
                IconButton(onClick = onNewFolder) {
                    Icon(Icons.Filled.CreateNewFolder, contentDescription = "新建文件夹")
                }

                // 多选
                IconButton(onClick = { viewModel.toggleMultiSelectMode() }) {
                    Icon(Icons.Filled.Checklist, contentDescription = "多选")
                }

                // 排序
                IconButton(onClick = onSort) {
                    Icon(Icons.Filled.Sort, contentDescription = "排序")
                }
            }

            // 搜索
            IconButton(onClick = onSearch) {
                Icon(Icons.Filled.Search, contentDescription = "搜索")
            }

            // 视图切换
            IconButton(onClick = onToggleViewMode) {
                Icon(
                    if (viewModel.isGridView) Icons.Filled.ViewList else Icons.Filled.GridView,
                    contentDescription = "切换视图"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}
