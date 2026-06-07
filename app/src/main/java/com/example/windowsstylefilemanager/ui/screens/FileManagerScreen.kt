package com.example.windowsstylefilemanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.windowsstylefilemanager.ui.screens.components.*
import com.example.windowsstylefilemanager.viewmodel.FileManagerViewModel

/**
 * 文件管理器主界面。
 * 布局模仿 Windows 文件管理器：
 *  - 顶部工具栏（操作按钮）
 *  - 地址栏（面包屑导航）
 *  - 左侧导航面板（ModalNavigationDrawer 实现）
 *  - 右侧文件列表区域（列表 / 网格切换）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileManagerScreen(viewModel: FileManagerViewModel) {

    // ---- 对话框状态 ----
    var showSortDialog by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<String?>(null) }
    var showPropertiesDialog by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // 新建文件夹对话框
    if (showNewFolderDialog) {
        RenameDialog(
            title = "新建文件夹",
            initialName = "新建文件夹",
            onConfirm = { name ->
                viewModel.createFolder(name)
                showNewFolderDialog = false
            },
            onDismiss = { showNewFolderDialog = false }
        )
    }

    // 重命名对话框
    showRenameDialog?.let { path ->
        val fileName = java.io.File(path).name
        RenameDialog(
            title = "重命名",
            initialName = fileName,
            onConfirm = { newName ->
                viewModel.rename(path, newName)
                showRenameDialog = null
            },
            onDismiss = { showRenameDialog = null }
        )
    }

    // 排序对话框
    if (showSortDialog) {
        SortDialog(
            currentSortBy = viewModel.sortBy,
            currentAscending = viewModel.sortAscending,
            onSortSelected = { sortBy ->
                viewModel.setSortBy(sortBy)
                showSortDialog = false
            },
            onDismiss = { showSortDialog = false }
        )
    }

    // 删除确认对话框
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("确认删除") },
            text = {
                Text(
                    if (viewModel.selectedPaths.isNotEmpty())
                        "确定要删除选中的 ${viewModel.selectedPaths.size} 个项目吗？\n此操作不可撤销。"
                    else
                        "确定要删除此项目吗？\n此操作不可撤销。"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSelected()
                        showDeleteConfirmDialog = false
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 文件属性对话框
    showPropertiesDialog?.let { path ->
        FilePropertiesDialog(
            path = path,
            onDismiss = { showPropertiesDialog = null }
        )
    }

    // ---- 错误 Snackbar ----
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    // ---- 侧边栏 ----
    ModalNavigationDrawer(
        drawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
        drawerContent = {
            ModalDrawerSheet {
                SideDrawer(
                    currentPath = viewModel.currentPath,
                    onNavigate = { path ->
                        viewModel.navigateTo(path)
                        viewModel.closeDrawer()
                    },
                    onClose = { viewModel.closeDrawer() }
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    // 顶部工具栏
                    TopToolbar(
                        viewModel = viewModel,
                        onToggleDrawer = { viewModel.toggleDrawer() },
                        onNewFolder = { showNewFolderDialog = true },
                        onSort = { showSortDialog = true },
                        onDelete = { showDeleteConfirmDialog = true },
                        onSelectAll = { viewModel.selectAll() },
                        onClearSelection = { viewModel.clearSelection() },
                        onToggleViewMode = { viewModel.toggleViewMode() },
                        onSearch = { viewModel.enterSearchMode() }
                    )
                    // 地址栏 / 搜索栏
                    if (viewModel.isSearchMode) {
                        SearchBar(
                            query = viewModel.searchQuery,
                            onQueryChange = { viewModel.search(it) },
                            onClose = { viewModel.exitSearchMode() }
                        )
                    } else {
                        AddressBar(
                            currentPath = viewModel.currentPath,
                            onNavigateToIndex = { viewModel.navigateToBreadcrumbIndex(it) },
                            onNavigateUp = { viewModel.navigateUp() }
                        )
                    }
                    // 多选模式指示条
                    if (viewModel.isMultiSelectMode) {
                        SelectionBar(
                            selectedCount = viewModel.selectedPaths.size,
                            totalCount = viewModel.fileList.size,
                            onClear = { viewModel.clearSelection() }
                        )
                    }
                }
            }
        ) { innerPadding ->
            // 文件列表区域
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when {
                    viewModel.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    viewModel.fileList.isEmpty() && !viewModel.isLoading -> {
                        Text(
                            text = "此文件夹为空",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    viewModel.isGridView -> {
                        FileGridContent(
                            files = viewModel.fileList,
                            selectedPaths = viewModel.selectedPaths,
                            isMultiSelectMode = viewModel.isMultiSelectMode,
                            onItemClick = { item ->
                                if (viewModel.isMultiSelectMode) {
                                    viewModel.toggleSelection(item.path)
                                } else if (item.isDirectory) {
                                    viewModel.navigateTo(item.path)
                                }
                            },
                            onItemLongClick = { item ->
                                viewModel.toggleMultiSelectMode()
                                viewModel.toggleSelection(item.path)
                            },
                            onRename = { showRenameDialog = it.path },
                            onProperties = { showPropertiesDialog = it.path },
                            onDelete = { path ->
                                viewModel.deleteSingle(path)
                            }
                        )
                    }
                    else -> {
                        FileListContent(
                            files = viewModel.fileList,
                            selectedPaths = viewModel.selectedPaths,
                            isMultiSelectMode = viewModel.isMultiSelectMode,
                            sortBy = viewModel.sortBy,
                            sortAscending = viewModel.sortAscending,
                            onItemClick = { item ->
                                if (viewModel.isMultiSelectMode) {
                                    viewModel.toggleSelection(item.path)
                                } else if (item.isDirectory) {
                                    viewModel.navigateTo(item.path)
                                }
                            },
                            onItemLongClick = { item ->
                                viewModel.toggleMultiSelectMode()
                                viewModel.toggleSelection(item.path)
                            },
                            onRename = { showRenameDialog = it.path },
                            onProperties = { showPropertiesDialog = it.path },
                            onDelete = { path ->
                                viewModel.deleteSingle(path)
                            }
                        )
                    }
                }
            }
        }
    }
}
