package com.ocrlens.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ocrlens.ui.components.*
import com.ocrlens.ui.screens.MainViewModel
import com.ocrlens.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateToDebugLogs: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    val historyCount by viewModel.historyEntries.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
            }
            Text(
                text = "Settings",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            // Spacer for alignment
            Spacer(modifier = Modifier.size(48.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // General section
            SectionHeader(title = "General")
            SettingsCard {
                SettingsItem(
                    icon = Icons.Default.History,
                    title = "OCR History",
                    subtitle = "${historyCount.size} entries stored",
                    onClick = {}
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsItem(
                    icon = Icons.Default.Storage,
                    title = "Export All as Text",
                    subtitle = "Create a text file from all history",
                    onClick = {
                        val text = viewModel.exportAsText()
                        val fileName = "ocr_export_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.txt"
                        try {
                            val file = java.io.File(context.cacheDir, fileName)
                            file.writeText(text)
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export OCR Text"))
                        } catch (e: Exception) {
                            viewModel.showToast("Export failed: ${e.message}")
                        }
                    }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsItem(
                    icon = Icons.Default.Delete,
                    title = "Clear All History",
                    subtitle = "This cannot be undone",
                    titleColor = ErrorRed,
                    onClick = { showDeleteConfirmation = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Debug section
            SectionHeader(title = "Debug")
            SettingsCard {
                SettingsItem(
                    icon = Icons.Default.BugReport,
                    title = "Debug Logs",
                    subtitle = "View and export debug logs",
                    onClick = onNavigateToDebugLogs
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsItem(
                    icon = Icons.Default.FolderZip,
                    title = "Export Debug ZIP",
                    subtitle = "Package all logs and diagnostics",
                    onClick = {
                        try {
                            val zip = com.ocrlens.logger.DebugLogger.exportLogsZip()
                            if (zip != null) {
                                viewModel.showToast("Logs exported to Downloads")
                            } else {
                                viewModel.showToast("Failed to export logs")
                            }
                        } catch (e: Exception) {
                            viewModel.showToast("Export error: ${e.message}")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // About section
            SectionHeader(title = "About")
            SettingsCard {
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "OCR Lens AI",
                    subtitle = "v1.0.0 | Offline OCR utility",
                    onClick = {}
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsItem(
                    icon = Icons.Default.Security,
                    title = "Privacy",
                    subtitle = "All processing is local. No data leaves your device.",
                    onClick = {}
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsItem(
                    icon = Icons.Default.Code,
                    title = "Source Code",
                    subtitle = "View on GitHub",
                    onClick = {
                        try {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://github.com")
                            )
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsItem(
                    icon = Icons.Default.Description,
                    title = "Licenses",
                    subtitle = "MIT License",
                    onClick = {}
                )
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = {
                Text("Clear All History?", color = TextWhite)
            },
            text = {
                Text(
                    "This will permanently delete all ${historyCount.size} OCR history entries. This action cannot be undone.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllHistory()
                        showDeleteConfirmation = false
                    }
                ) {
                    Text("Delete All", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            tonalElevation = 8.dp
        )
    }
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceVariant),
        content = content
    )
}

@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    titleColor: androidx.compose.ui.graphics.Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (titleColor == ErrorRed) ErrorRed else Primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 12.sp
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
