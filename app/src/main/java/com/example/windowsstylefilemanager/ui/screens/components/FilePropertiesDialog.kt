package com.example.windowsstylefilemanager.ui.screens.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.windowsstylefilemanager.data.FileRepository
import com.example.windowsstylefilemanager.model.FileItemData
import kotlinx.coroutines.launch
import java.io.File

/**
 * 文件属性对话框，展示文件/文件夹的详细属性。
 */
@Composable
fun FilePropertiesDialog(
    path: String,
    onDismiss: () -> Unit
) {
    val repository = remember { FileRepository() }
    var fileInfo by remember { mutableStateOf<FileItemData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(path) {
        scope.launch {
            fileInfo = repository.getFileInfo(path)
            isLoading = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("属性", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            if (isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                fileInfo?.let { info ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 图标和名称
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = com.example.windowsstylefilemanager.util.FileIconHelper.getIcon(info.fileType),
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = if (info.isDirectory)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = info.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        HorizontalDivider()

                        // 属性行
                        PropertyRow("类型", typeLabel(info))
                        PropertyRow("位置", File(path).parent ?: "/")
                        PropertyRow("大小", info.formattedSize.ifEmpty { "—" })
                        PropertyRow("修改日期", info.formattedDate)

                        if (info.isDirectory) {
                            // 文件夹内文件计数
                            val childCount = remember(path) {
                                File(path).listFiles()?.size ?: 0
                            }
                            PropertyRow("包含", "$childCount 个项目")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("确定")
            }
        }
    )
}

@Composable
private fun PropertyRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun typeLabel(info: FileItemData): String {
    return when {
        info.isDirectory -> "文件夹"
        info.extension.isNotEmpty() -> "${info.extension.uppercase()} 文件"
        else -> "文件"
    }
}
