package com.example.windowsstylefilemanager.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.windowsstylefilemanager.model.FileType

/**
 * 根据文件类型返回对应的 Material 图标。
 * 文件夹使用专用图标，不同类型文件使用不同颜色与图标以模拟 Windows 资源管理器的视觉风格。
 */
object FileIconHelper {

    /**
     * 获取文件类型对应的图标。
     */
    fun getIcon(fileType: FileType): ImageVector {
        return when (fileType) {
            FileType.FOLDER -> Icons.Filled.Folder
            FileType.IMAGE -> Icons.Filled.Image
            FileType.VIDEO -> Icons.Filled.Movie
            FileType.AUDIO -> Icons.Filled.MusicNote
            FileType.DOCUMENT -> Icons.Filled.Description
            FileType.PDF -> Icons.Filled.PictureAsPdf
            FileType.TEXT -> Icons.Filled.TextSnippet
            FileType.APK -> Icons.Filled.Android
            FileType.ARCHIVE -> Icons.Filled.FolderZip
            FileType.CODE -> Icons.Filled.Code
            FileType.SPREADSHEET -> Icons.Filled.TableChart
            FileType.PRESENTATION -> Icons.Filled.Slideshow
            FileType.UNKNOWN -> Icons.Filled.InsertDriveFile
        }
    }
}
