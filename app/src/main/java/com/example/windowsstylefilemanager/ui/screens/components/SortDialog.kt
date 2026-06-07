package com.example.windowsstylefilemanager.ui.screens.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * 排序对话框，提供按名称、大小、日期排序的选项。
 */
@Composable
fun SortDialog(
    currentSortBy: String,
    currentAscending: Boolean,
    onSortSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        "name" to "名称",
        "size" to "大小",
        "date" to "修改日期"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("排序方式", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            LazyColumn {
                items(options) { (key, label) ->
                    val isSelected = currentSortBy == key

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSortSelected(key) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (key != options.last().first) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
