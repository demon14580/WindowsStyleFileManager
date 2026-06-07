package com.example.windowsstylefilemanager.ui.screens.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.windowsstylefilemanager.model.FileItemData
import com.example.windowsstylefilemanager.util.FileIconHelper

/**
 * 文件网格视图（类似 Windows 资源管理器的"大图标 / 中图标"视图）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileGridContent(
    files: List<FileItemData>,
    selectedPaths: List<String>,
    isMultiSelectMode: Boolean,
    onItemClick: (FileItemData) -> Unit,
    onItemLongClick: (FileItemData) -> Unit,
    onRename: (FileItemData) -> Unit,
    onProperties: (FileItemData) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 100.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(files, key = { it.path }) { item ->
            FileGridItem(
                item = item,
                isSelected = item.path in selectedPaths,
                isMultiSelectMode = isMultiSelectMode,
                onClick = { onItemClick(item) },
                onLongClick = { onItemLongClick(item) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileGridItem(
    item: FileItemData,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    // 选中状态指示
    Surface(
        color = if (isSelected)
            MaterialTheme.colorScheme.primaryContainer
        else
            MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.small,
        tonalElevation = if (isSelected) 4.dp else 0.dp,
        modifier = Modifier
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Column(
            modifier = Modifier
                .width(100.dp)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 文件图标
            Icon(
                imageVector = FileIconHelper.getIcon(item.fileType),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = if (item.isDirectory)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            // 文件名（最多两行）
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            // 文件大小（非文件夹）
            if (!item.isDirectory && item.size > 0) {
                Text(
                    text = item.formattedSize,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
