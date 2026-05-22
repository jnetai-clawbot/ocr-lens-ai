package com.ocrlens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ocrlens.logger.DebugLogger
import com.ocrlens.ui.AppNavigation
import com.ocrlens.ui.theme.DarkBackground
import com.ocrlens.ui.theme.OCRLensTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        DebugLogger.d("MainActivity", "Activity created", "UI-001")

        // Handle shared images
        handleSharedIntent(intent)

        setContent {
            OCRLensTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    AppNavigation()
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        handleSharedIntent(intent)
    }

    private fun handleSharedIntent(intent: android.content.Intent) {
        if (intent.action == android.content.Intent.ACTION_SEND) {
            intent.getParcelableExtra<android.net.Uri>(android.content.Intent.EXTRA_STREAM)?.let { uri ->
                DebugLogger.d("MainActivity", "Shared image received", "UI-002", mapOf(
                    "uri" to uri.toString()
                ))
            }
        }
    }

    override fun onDestroy() {
        DebugLogger.d("MainActivity", "Activity destroyed", "UI-003")
        super.onDestroy()
    }
}
