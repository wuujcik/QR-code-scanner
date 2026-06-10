package com.wuujcik.qrcodescanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.wuujcik.qrcodescanner.data.ScanRepository
import com.wuujcik.qrcodescanner.model.QrContent
import com.wuujcik.qrcodescanner.model.ScanRecord
import com.wuujcik.qrcodescanner.platform.ExternalActions
import com.wuujcik.qrcodescanner.platform.formatTimestamp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

object LastItemTab : Tab {

    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(Icons.Filled.Info)
            return remember { TabOptions(index = 1u, title = "Last item", icon = icon) }
        }

    @Composable
    override fun Content() {
        val repository = koinInject<ScanRepository>()
        val externalActions = koinInject<ExternalActions>()
        val record by repository.lastScan.collectAsState(initial = null)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
            val current = record
            if (current == null) {
                EmptyState(
                    title = "Nothing scanned yet",
                    subtitle = "Scan a QR code and it will show up here.",
                    modifier = Modifier.padding(innerPadding),
                )
            } else {
                ScanDetails(
                    record = current,
                    externalActions = externalActions,
                    onCopied = { scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") } },
                    onSaveToHistory = {
                        scope.launch {
                            repository.saveToHistory(current)
                            snackbarHostState.showSnackbar("Saved to history")
                        }
                    },
                    onClear = { scope.launch { repository.clearLast() } },
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun ScanDetails(
    record: ScanRecord,
    externalActions: ExternalActions,
    onCopied: () -> Unit,
    onSaveToHistory: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = record.content
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Last scanned", style = MaterialTheme.typography.headlineSmall)

        Card(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DetailRow("Type", content.typeLabel)
                if (content is QrContent.Location) {
                    DetailRow("Latitude", content.latitude.toString())
                    DetailRow("Longitude", content.longitude.toString())
                }
                DetailRow("Scanned", formatTimestamp(record.createdAt))
                HorizontalDivider()
                SelectionContainer {
                    Text(content.rawValue, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        when (content) {
            is QrContent.Link -> Button(
                onClick = { externalActions.openUrl(content.rawValue) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Open in browser") }

            is QrContent.Location -> Button(
                onClick = { externalActions.openMaps(content.latitude, content.longitude) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Open in maps") }

            is QrContent.PlainText -> Unit
        }

        val (copyLabel, copyText) = when (content) {
            is QrContent.Location -> "Copy coordinates" to content.coordinates
            else -> "Copy" to content.rawValue
        }
        OutlinedButton(
            onClick = {
                externalActions.copyToClipboard(copyText)
                onCopied()
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(copyLabel) }

        OutlinedButton(
            onClick = onSaveToHistory,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save to history") }

        TextButton(
            onClick = onClear,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) { Text("Clear this item") }
    }
}
