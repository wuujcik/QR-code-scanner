package com.wuujcik.qrcodescanner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.wuujcik.qrcodescanner.camera.QrScannerView
import com.wuujcik.qrcodescanner.data.ScanRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

object ScanTab : Tab {

    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(Icons.Filled.Search)
            return remember { TabOptions(index = 0u, title = "Scan", icon = icon) }
        }

    @Composable
    override fun Content() {
        val repository = koinInject<ScanRepository>()
        val tabNavigator = LocalTabNavigator.current
        val scope = rememberCoroutineScope()
        // The camera may deliver the same code on several frames; act only on the first one.
        var handled by remember { mutableStateOf(false) }

        Box(Modifier.fillMaxSize()) {
            QrScannerView(modifier = Modifier.fillMaxSize()) { rawValue ->
                if (!handled) {
                    handled = true
                    scope.launch {
                        repository.saveLast(rawValue)
                        tabNavigator.current = LastItemTab
                    }
                }
            }
            Text(
                text = "Point the camera at a QR code",
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}
