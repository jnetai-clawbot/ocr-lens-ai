package com.ocrlens.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.ocrlens.logger.DebugLogger
import com.ocrlens.logger.LogEntry
import com.ocrlens.logger.LogLevel
import com.ocrlens.ui.components.*
import com.ocrlens.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugLogsScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var logEntries by remember { mutableStateOf<List<LogEntry>>(emptyList()) }
    var filterLevel by remember { mutableStateOf<LogLevel?>(null) }
    var showExportSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        DebugLogger.logFlow.collectLatest { entry ->
            logEntries = (logEntries + entry).takeLast(500)
        }
    }

    val filteredEntries = if (filterLevel != null) {
        logEntries.filter { it.level == filterLevel }
    } else {
        logEntries
    }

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
                text = "Debug Logs",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = {
                val zip = DebugLogger.exportLogsZip()
                showExportSuccess = zip != null
            }) {
                Icon(Icons.Default.FileDownload, contentDescription = "Export", tint = Secondary)
            }
        }

        if (showExportSuccess) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SuccessGreen.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Logs exported to Downloads", color = SuccessGreen, fontSize = 13.sp)
                    TextButton(onClick = { showExportSuccess = false }) {
                        Text("Dismiss", color = SuccessGreen, fontSize = 12.sp)
                    }
                }
            }
        }

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterLevel == null,
                onClick = { filterLevel = null },
                label = { Text("All (${logEntries.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DarkSurfaceVariant,
                    selectedLabelColor = TextWhite
                )
            )
            FilterChip(
                selected = filterLevel == LogLevel.ERROR,
                onClick = { filterLevel = if (filterLevel == LogLevel.ERROR) null else LogLevel.ERROR },
                label = {
                    Text(
                        "Errors (${logEntries.count { it.level == LogLevel.ERROR }})"
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ErrorRed.copy(alpha = 0.2f),
                    selectedLabelColor = ErrorRed
                )
            )
            FilterChip(
                selected = filterLevel == LogLevel.WARN,
                onClick = { filterLevel = if (filterLevel == LogLevel.WARN) null else LogLevel.WARN },
                label = {
                    Text(
                        "Warnings (${logEntries.count { it.level == LogLevel.WARN }})"
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WarningYellow.copy(alpha = 0.2f),
                    selectedLabelColor = WarningYellow
                )
            )
        }

        // Log list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(filteredEntries) { entry ->
                LogEntryCard(entry)
            }
        }
    }
}

@Composable
fun LogEntryCard(entry: LogEntry) {
    val bgColor = when (entry.level) {
        LogLevel.ERROR, LogLevel.FATAL -> ErrorRed.copy(alpha = 0.08f)
        LogLevel.WARN -> WarningYellow.copy(alpha = 0.05f)
        else -> Color.Transparent
    }

    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(6.dp))
            .clickable { expanded = !expanded }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.level.emoji,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = entry.formattedTime.substring(11),
                color = TextMuted,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "[${entry.errorCode}]",
                color = Primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = entry.tag,
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = entry.message.take(50),
                color = TextPrimary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        if (expanded && entry.throwable != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.stackTrace,
                color = TextMuted.copy(alpha = 0.7f),
                fontSize = 10.sp,
                modifier = Modifier
                    .background(
                        DarkBackground.copy(alpha = 0.5f),
                        RoundedCornerShape(4.dp)
                    )
                    .padding(8.dp)
            )
        }
    }
}
