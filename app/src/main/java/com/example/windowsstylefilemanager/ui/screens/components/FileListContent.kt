package com.example.windowsstylefilemanager.ui.screens.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.windowsstylefilemanager.model.FileItemData

/**
 * 文件列表视图（类似 Windows 资源管理器的"详细信息"视图）。
 * 包含列标题（名称、大小、修改日期）和文件行。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileListContent(
    files: List<FileItemData>,
    selectedPaths: List<String>,
    isMultiSelectMode: Boolean,
    sortBy: String,
    sortAscending: Boolean,
    onItemClick: (FileItemData) -> Unit,
    onItemLongClick: (FileItemData) -> Unit,
    onRename: (FileItemData) -> Unit,
    onProperties: (FileItemData) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 列标题
        ListHeader(sortBy = sortBy, sortAscending = sortAscending)

        HorizontalDivider(thickness = 1.dp)

        // 文件列表
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(files, key = { it.path }) { item ->
                FileListItem(
                    item = item,
                    isSelected = item.path in selectedPaths,
                    isMultiSelectMode = isMultiSelectMode,
                    onClick = { onItemClick(item) },
                    onLongClick = { onItemLongClick(item) },
                    onRename = { onRename(item) },
                    onProperties = { onProperties(item) },
                    onDelete = { onDelete(item.path) }
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )
            }
        }
    }
}

/**
 * 列表列标题行。
 */
@Composable
private fun ListHeader(sortBy: String, sortAscending: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 名称列
        Row(
            modifier = Modifier.weight(3f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "名称",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (sortBy == "name") {
                SortArrow(ascending = sortAscending)
            }
        }

        // 修改日期列
        Row(
            modifier = Modifier.weight(2f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "修改日期",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (sortBy == "date") {
                SortArrow(ascending = sortAscending)
            }
        }

        // 大小列
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "大小",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (sortBy == "size") {
                SortArrow(ascending = sortAscending)
            }
        }

        // 更多操作占位
        Spacer(Modifier.width(40.dp))
    }
}

@Composable
private fun SortArrow(ascending: Boolean) {
    Icon(
        if (ascending) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.primary
    )
}

/**
 * 单个文件行。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileListItem(
    item: FileItemData,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRename: () -> Unit,
    onProperties: () -> Unit,
    onDelete: () -> Unit
) {
    // 右键/长按菜单
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        color = if (isSelected)
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        else
            MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = onClick,
                        onLongClick = {
                            onLongClick()
                            showMenu = true
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 文件图标
                Icon(
                    imageVector = com.example.windowsstylefilemanager.util.FileIconHelper.getIcon(item.fileType),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (item.isDirectory)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.width(12.dp))

                // 名称
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(3f),
                    maxLines = 1
                )

                // 修改日期
                Text(
                    text = item.formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(2f),
                    maxLines = 1
                )

                // 大小
                Text(
                    text = item.formattedSize,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )

                // 更多菜单
                Box(modifier = Modifier.size(40.dp)) {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "更多",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("重命名") },
                            onClick = {
                                showMenu = false
                                onRename()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("属性") },
                            onClick = {
                                showMenu = false
                                onProperties()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                showMenu = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}
