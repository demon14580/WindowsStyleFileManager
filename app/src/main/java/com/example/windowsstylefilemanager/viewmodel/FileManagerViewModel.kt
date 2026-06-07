package com.example.windowsstylefilemanager.viewmodel

import android.content.Context
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.windowsstylefilemanager.data.FileRepository
import com.example.windowsstylefilemanager.model.FileItemData
import kotlinx.coroutines.launch

/**
 * 文件管理器主 ViewModel。
 * 管理当前目录、文件列表、排序、多选、剪贴板、搜索、视图模式等全部 UI 状态。
 */
class FileManagerViewModel : ViewModel() {

    private val repository = FileRepository()

    // ---- 导航状态 ----

    /** 当前浏览的目录路径 */
    var currentPath by mutableStateOf(Environment.getExternalStorageDirectory().absolutePath)
        private set

    /** 导航历史栈（面包屑用） */
    private val pathHistory = mutableListOf<String>()

    // ---- 文件列表 ----

    /** 当前目录下的文件/文件夹列表 */
    val fileList = mutableStateListOf<FileItemData>()

    /** 是否正在加载 */
    var isLoading by mutableStateOf(false)
        private set

    /** 错误消息 */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // ---- 排序 ----

    /** 排序方式：name / size / date */
    var sortBy by mutableStateOf("name")
        private set

    /** 是否升序排列 */
    var sortAscending by mutableStateOf(true)
        private set

    // ---- 视图模式 ----

    /** true = 网格视图，false = 列表视图 */
    var isGridView by mutableStateOf(false)
        private set

    // ---- 搜索 ----

    /** 是否处于搜索模式 */
    var isSearchMode by mutableStateOf(false)
        private set

    /** 搜索关键词 */
    var searchQuery by mutableStateOf("")
        private set

    // ---- 多选 ----

    /** 是否处于多选模式 */
    var isMultiSelectMode by mutableStateOf(false)
        private set

    /** 已选中的文件路径集合 */
    val selectedPaths = mutableStateListOf<String>()

    /** 选中文件数量 */
    val selectedCount by mutableIntStateOf(0)
        private set

    // ---- 剪贴板 ----

    /** 剪贴板中的文件路径列表 */
    private val clipboardPaths = mutableListOf<String>()

    /** 剪贴板操作类型：true = 剪切，false = 复制 */
    private var isCutOperation = false

    // ---- 侧边栏 ----

    /** 侧边栏是否展开 */
    var isDrawerOpen by mutableStateOf(false)
        private set

    // ---- 初始化 ----

    init {
        refreshFiles()
    }

    // ---- 导航操作 ----

    /** 刷新当前目录文件列表 */
    fun refreshFiles() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val files = repository.listFiles(currentPath, sortBy, sortAscending)
                fileList.clear()
                fileList.addAll(files)
            } catch (e: Exception) {
                errorMessage = "无法访问目录: ${e.message}"
                fileList.clear()
            } finally {
                isLoading = false
            }
        }
    }

    /** 进入子目录 */
    fun navigateTo(path: String) {
        pathHistory.add(currentPath)
        currentPath = path
        clearSelection()
        refreshFiles()
    }

    /** 返回上级目录 */
    fun navigateUp(): Boolean {
        val parent = java.io.File(currentPath).parent ?: return false
        pathHistory.add(currentPath)
        currentPath = parent
        clearSelection()
        refreshFiles()
        return true
    }

    /** 跳转到面包屑中的第 index 级路径 */
    fun navigateToBreadcrumbIndex(index: Int) {
        val parts = currentPath.split("/").filter { it.isNotEmpty() }
        if (index < 0 || index >= parts.size) return
        val targetPath = "/" + parts.take(index + 1).joinToString("/")
        if (targetPath != currentPath) {
            pathHistory.add(currentPath)
            currentPath = targetPath
            clearSelection()
            refreshFiles()
        }
    }

    // ---- 排序 ----

    /** 切换排序方式 */
    fun setSortBy(newSortBy: String) {
        if (sortBy == newSortBy) {
            sortAscending = !sortAscending
        } else {
            sortBy = newSortBy
            sortAscending = true
        }
        refreshFiles()
    }

    // ---- 视图模式 ----

    /** 切换列表 / 网格视图 */
    fun toggleViewMode() {
        isGridView = !isGridView
    }

    // ---- 搜索 ----

    /** 进入搜索模式 */
    fun enterSearchMode() {
        isSearchMode = true
    }

    /** 退出搜索模式 */
    fun exitSearchMode() {
        isSearchMode = false
        searchQuery = ""
        refreshFiles()
    }

    /** 执行搜索 */
    fun search(query: String) {
        searchQuery = query
        if (query.isBlank()) {
            refreshFiles()
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val results = repository.searchFiles(currentPath, query)
                fileList.clear()
                fileList.addAll(results)
            } catch (e: Exception) {
                errorMessage = "搜索失败: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // ---- 多选 ----

    /** 进入 / 退出多选模式 */
    fun toggleMultiSelectMode() {
        isMultiSelectMode = !isMultiSelectMode
        if (!isMultiSelectMode) clearSelection()
    }

    /** 切换单个文件的选中状态 */
    fun toggleSelection(path: String) {
        if (path in selectedPaths) {
            selectedPaths.remove(path)
        } else {
            selectedPaths.add(path)
        }
    }

    /** 全选 */
    fun selectAll() {
        selectedPaths.clear()
        selectedPaths.addAll(fileList.map { it.path })
    }

    /** 取消全选 */
    fun clearSelection() {
        selectedPaths.clear()
        isMultiSelectMode = false
    }

    // ---- 文件操作 ----

    /** 创建新文件夹 */
    fun createFolder(name: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                val success = repository.createDirectory(currentPath, name)
                if (!success) {
                    errorMessage = "创建文件夹失败（可能已存在同名文件夹）"
                }
                refreshFiles()
            } catch (e: Exception) {
                errorMessage = "创建失败: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** 重命名 */
    fun rename(oldPath: String, newName: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                val success = repository.rename(oldPath, newName)
                if (!success) {
                    errorMessage = "重命名失败（可能已存在同名文件）"
                }
                refreshFiles()
            } catch (e: Exception) {
                errorMessage = "重命名失败: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** 删除选中文件 */
    fun deleteSelected() {
        viewModelScope.launch {
            isLoading = true
            try {
                val paths = if (isMultiSelectMode) selectedPaths.toList() else emptyList()
                paths.forEach { repository.delete(it) }
                clearSelection()
                refreshFiles()
            } catch (e: Exception) {
                errorMessage = "删除失败: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** 删除单个文件 */
    fun deleteSingle(path: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                repository.delete(path)
                refreshFiles()
            } catch (e: Exception) {
                errorMessage = "删除失败: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** 复制选中文件到剪贴板 */
    fun copySelected() {
        clipboardPaths.clear()
        clipboardPaths.addAll(selectedPaths)
        isCutOperation = false
        clearSelection()
    }

    /** 剪切选中文件到剪贴板 */
    fun cutSelected() {
        clipboardPaths.clear()
        clipboardPaths.addAll(selectedPaths)
        isCutOperation = true
        clearSelection()
    }

    /** 粘贴剪贴板中的文件 */
    fun paste() {
        if (clipboardPaths.isEmpty()) return
        viewModelScope.launch {
            isLoading = true
            try {
                clipboardPaths.forEach { sourcePath ->
                    if (isCutOperation) {
                        repository.move(sourcePath, currentPath)
                    } else {
                        repository.copy(sourcePath, currentPath)
                    }
                }
                clipboardPaths.clear()
                refreshFiles()
            } catch (e: Exception) {
                errorMessage = "粘贴失败: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** 剪贴板是否有内容 */
    fun hasClipboardContent(): Boolean = clipboardPaths.isNotEmpty()

    // ---- 侧边栏 ----

    /** 打开 / 关闭侧边栏 */
    fun toggleDrawer() {
        isDrawerOpen = !isDrawerOpen
    }

    fun closeDrawer() {
        isDrawerOpen = false
    }

    // ---- 错误处理 ----

    /** 清除错误消息 */
    fun clearError() {
        errorMessage = null
    }
}
