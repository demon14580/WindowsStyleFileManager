package com.example.windowsstylefilemanager.data

import com.example.windowsstylefilemanager.model.FileItemData
import com.example.windowsstylefilemanager.model.FileType
import com.example.windowsstylefilemanager.util.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 文件数据仓库，封装所有文件系统操作。
 * 所有操作在 IO 线程执行，避免阻塞 UI。
 */
class FileRepository {

    /**
     * 列出指定路径下的所有文件和文件夹（不包含隐藏文件）。
     *
     * @param path      目录路径
     * @param sortBy    排序方式："name" / "size" / "date"
     * @param ascending 是否升序
     * @return 排序后的 FileItemData 列表，文件夹在前、文件在后
     */
    suspend fun listFiles(
        path: String,
        sortBy: String = "name",
        ascending: Boolean = true
    ): List<FileItemData> = withContext(Dispatchers.IO) {
        val dir = File(path)
        if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()

        val files = dir.listFiles() ?: return@withContext emptyList()

        val items = files
            .filter { !it.isHidden }
            .map { file ->
                FileItemData(
                    name = file.name,
                    path = file.absolutePath,
                    isDirectory = file.isDirectory,
                    size = if (file.isFile) file.length() else 0L,
                    lastModified = file.lastModified(),
                    fileType = FileUtils.getFileType(file),
                    extension = if (file.isFile) file.extension.lowercase() else "",
                    isHidden = file.isHidden
                )
            }

        items.sortedWith(createComparator(sortBy, ascending))
    }

    /**
     * 搜索文件。
     *
     * @param rootPath  搜索根目录
     * @param query     搜索关键词（匹配文件名）
     * @return 匹配的 FileItemData 列表
     */
    suspend fun searchFiles(rootPath: String, query: String): List<FileItemData> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) return@withContext emptyList()
            val result = mutableListOf<FileItemData>()
            searchRecursive(File(rootPath), query.lowercase(), result)
            result
        }

    private fun searchRecursive(dir: File, query: String, result: MutableList<FileItemData>) {
        val files = dir.listFiles() ?: return
        for (file in files) {
            if (file.isHidden) continue
            if (file.name.lowercase().contains(query)) {
                result.add(
                    FileItemData(
                        name = file.name,
                        path = file.absolutePath,
                        isDirectory = file.isDirectory,
                        size = if (file.isFile) file.length() else 0L,
                        lastModified = file.lastModified(),
                        fileType = FileUtils.getFileType(file),
                        extension = if (file.isFile) file.extension.lowercase() else ""
                    )
                )
            }
            // 限制搜索深度和结果数量，防止 ANR
            if (file.isDirectory && result.size < 200) {
                try {
                    searchRecursive(file, query, result)
                } catch (_: Exception) {
                    // 跳过无权限的目录
                }
            }
        }
    }

    /**
     * 创建新文件夹。
     *
     * @param parentPath 父目录路径
     * @param name       文件夹名称
     * @return 创建是否成功
     */
    suspend fun createDirectory(parentPath: String, name: String): Boolean =
        withContext(Dispatchers.IO) {
            val dir = File(parentPath, name)
            if (dir.exists()) return@withContext false
            dir.mkdirs()
        }

    /**
     * 重命名文件或文件夹。
     */
    suspend fun rename(oldPath: String, newName: String): Boolean =
        withContext(Dispatchers.IO) {
            val oldFile = File(oldPath)
            val parentDir = oldFile.parentFile ?: return@withContext false
            val newFile = File(parentDir, newName)
            if (newFile.exists()) return@withContext false
            oldFile.renameTo(newFile)
        }

    /**
     * 删除文件或文件夹（递归删除）。
     */
    suspend fun delete(path: String): Boolean = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists()) return@withContext false
        file.deleteRecursively()
    }

    /**
     * 复制文件或文件夹到目标目录。
     */
    suspend fun copy(sourcePath: String, targetDirPath: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val source = File(sourcePath)
                val target = File(targetDirPath, source.name)
                source.copyRecursively(target, overwrite = false)
                true
            } catch (_: Exception) {
                false
            }
        }

    /**
     * 移动文件或文件夹到目标目录。
     */
    suspend fun move(sourcePath: String, targetDirPath: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val source = File(sourcePath)
                val target = File(targetDirPath, source.name)
                if (target.exists()) return@withContext false
                source.renameTo(target)
            } catch (_: Exception) {
                false
            }
        }

    /**
     * 获取文件/文件夹信息。
     */
    suspend fun getFileInfo(path: String): FileItemData? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists()) return@withContext null
        FileItemData(
            name = file.name,
            path = file.absolutePath,
            isDirectory = file.isDirectory,
            size = if (file.isFile) file.length() else getFolderSize(file),
            lastModified = file.lastModified(),
            fileType = FileUtils.getFileType(file),
            extension = if (file.isFile) file.extension.lowercase() else ""
        )
    }

    /** 递归计算文件夹大小 */
    private fun getFolderSize(dir: File): Long {
        var size = 0L
        dir.listFiles()?.forEach { file ->
            size += if (file.isDirectory) getFolderSize(file) else file.length()
        }
        return size
    }

    /**
     * 创建排序比较器：文件夹始终排在文件前面。
     */
    private fun createComparator(sortBy: String, ascending: Boolean): Comparator<FileItemData> {
        val baseComparator: Comparator<FileItemData> = when (sortBy) {
            "size" -> compareBy { it.size }
            "date" -> compareBy { it.lastModified }
            else -> compareBy { it.name.lowercase() }
        }
        val directed = if (ascending) baseComparator else baseComparator.reversed()
        return compareBy<FileItemData> { !it.isDirectory }.then(directed)
    }
}
