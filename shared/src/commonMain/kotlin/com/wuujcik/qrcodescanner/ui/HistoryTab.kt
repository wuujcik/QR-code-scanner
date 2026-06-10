package com.wuujcik.qrcodescanner.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.wuujcik.qrcodescanner.data.ScanRepository
import com.wuujcik.qrcodescanner.platform.formatTimestamp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

object HistoryTab : Tab {

    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(Icons.AutoMirrored.Filled.List)
            return remember { TabOptions(index = 2u, title = "History", icon = icon) }
        }

    @Composable
    override fun Content() {
        val repository = koinInject<ScanRepository>()
        val tabNavigator = LocalTabNavigator.current
        val scope = rememberCoroutineScope()
        val items by repository.history.collectAsState(initial = emptyList())

        if (items.isEmpty()) {
            EmptyState(
                title = "History is empty",
                subtitle = "Items you save to history will appear here.",
            )
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(items, key = { it.id }) { item ->
                    ListItem(
                        overlineContent = { Text(item.content.typeLabel) },
                        headlineContent = {
                            Text(
                                item.content.rawValue,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        supportingContent = { Text(formatTimestamp(item.createdAt)) },
                        trailingContent = {
                            IconButton(
                                onClick = { scope.launch { repository.deleteFromHistory(item.id) } },
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete")
                            }
                        },
                        modifier = Modifier.clickable {
                            scope.launch {
                                repository.setLast(item)
                                tabNavigator.current = LastItemTab
                            }
                        },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
