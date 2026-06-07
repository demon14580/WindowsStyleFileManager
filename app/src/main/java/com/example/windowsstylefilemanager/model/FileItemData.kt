package com.example.windowsstylefilemanager.model

/**
 * 文件/文件夹数据模型。
 *
 * @param name         文件或文件夹名称
 * @param path         完整绝对路径
 * @param isDirectory  是否是目录
 * @param size         文件大小（字节），目录为 0
 * @param lastModified 最后修改时间（Unix 时间戳，毫秒）
 * @param fileType     文件类型分类
 * @param extension    文件扩展名（不含点号），目录为空字符串
 * @param isHidden     是否是隐藏文件
 */
data class FileItemData(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long,
    val fileType: FileType,
    val extension: String = "",
    val isHidden: Boolean = false
) {
    /** 文件大小格式化展示（如 "1.5 MB"），目录显示为空 */
    val formattedSize: String
        get() = if (isDirectory) "" else formatSize(size)

    /** 最后修改时间格式化展示 */
    val formattedDate: String
        get() = formatDate(lastModified)

    companion object {
        /**
         * 将字节数格式化为可读字符串。
         */
        fun formatSize(bytes: Long): String {
            if (bytes <= 0) return "0 B"
            val units = arrayOf("B", "KB", "MB", "GB", "TB")
            val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
                .coerceAtMost(units.size - 1)
            val value = bytes / Math.pow(1024.0, digitGroups.toDouble())
            return "%.1f %s".format(value, units[digitGroups])
        }

        /**
         * 将时间戳格式化为可读日期字符串。
         */
        fun formatDate(timestamp: Long): String {
            if (timestamp <= 0) return ""
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(timestamp))
        }
    }
}
