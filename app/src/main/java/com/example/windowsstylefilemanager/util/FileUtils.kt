package com.example.windowsstylefilemanager.util

import com.example.windowsstylefilemanager.model.FileType
import java.io.File

/**
 * 文件工具类，提供文件类型判断、排序等静态方法。
 */
object FileUtils {

    /** 图片扩展名集合 */
    private val IMAGE_EXTENSIONS = setOf(
        "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "heic", "heif", "ico", "tiff", "tif"
    )

    /** 视频扩展名集合 */
    private val VIDEO_EXTENSIONS = setOf(
        "mp4", "mkv", "avi", "mov", "wmv", "flv", "webm", "3gp", "m4v", "ts"
    )

    /** 音频扩展名集合 */
    private val AUDIO_EXTENSIONS = setOf(
        "mp3", "wav", "aac", "ogg", "flac", "m4a", "wma", "opus", "mid", "midi"
    )

    /** 文档扩展名集合 */
    private val DOCUMENT_EXTENSIONS = setOf(
        "doc", "docx", "rtf", "odt", "pages"
    )

    /** PDF 扩展名 */
    private val PDF_EXTENSIONS = setOf("pdf")

    /** 纯文本扩展名集合 */
    private val TEXT_EXTENSIONS = setOf(
        "txt", "log", "md", "csv", "xml", "json", "yaml", "yml", "ini", "cfg", "conf"
    )

    /** 代码文件扩展名集合 */
    private val CODE_EXTENSIONS = setOf(
        "kt", "java", "py", "js", "ts", "html", "htm", "css", "scss", "c", "cpp", "h",
        "hpp", "swift", "go", "rs", "rb", "php", "sh", "bat", "ps1", "sql"
    )

    /** 电子表格扩展名集合 */
    private val SPREADSHEET_EXTENSIONS = setOf(
        "xls", "xlsx", "ods", "numbers", "xlsm"
    )

    /** 演示文稿扩展名集合 */
    private val PRESENTATION_EXTENSIONS = setOf(
        "ppt", "pptx", "odp", "key"
    )

    /** APK 扩展名 */
    private val APK_EXTENSIONS = setOf("apk")

    /** 压缩包扩展名集合 */
    private val ARCHIVE_EXTENSIONS = setOf(
        "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "iso", "dmg", "tgz"
    )

    /**
     * 根据文件扩展名判断文件类型。
     */
    fun getFileType(file: File): FileType {
        if (file.isDirectory) return FileType.FOLDER
        val ext = file.extension.lowercase()
        return when {
            ext in IMAGE_EXTENSIONS -> FileType.IMAGE
            ext in VIDEO_EXTENSIONS -> FileType.VIDEO
            ext in AUDIO_EXTENSIONS -> FileType.AUDIO
            ext in DOCUMENT_EXTENSIONS -> FileType.DOCUMENT
            ext in PDF_EXTENSIONS -> FileType.PDF
            ext in TEXT_EXTENSIONS -> FileType.TEXT
            ext in CODE_EXTENSIONS -> FileType.CODE
            ext in SPREADSHEET_EXTENSIONS -> FileType.SPREADSHEET
            ext in PRESENTATION_EXTENSIONS -> FileType.PRESENTATION
            ext in APK_EXTENSIONS -> FileType.APK
            ext in ARCHIVE_EXTENSIONS -> FileType.ARCHIVE
            else -> FileType.UNKNOWN
        }
    }
}
