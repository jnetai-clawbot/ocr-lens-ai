package com.ocrlens.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ocrlens.data.model.OCRHistory
import com.ocrlens.ui.components.*
import com.ocrlens.ui.screens.MainViewModel
import com.ocrlens.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    entryId: Long,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val entries by viewModel.historyEntries.collectAsState()
    val entry = entries.find { it.id == entryId }

    if (entry == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(DarkBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Primary)
        }
        return
    }

    var isEditingTags by remember { mutableStateOf(false) }
    var tagText by remember { mutableStateOf(entry.tags) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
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
                text = "OCR Detail",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Row {
                IconButton(onClick = {
                    viewModel.toggleFavorite(entry.id, !entry.isFavorite)
                }) {
                    Icon(
                        if (entry.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (entry.isFavorite) ErrorRed else TextSecondary
                    )
                }
                IconButton(onClick = {
                    viewModel.deleteEntry(entry.id)
                    onNavigateBack()
                }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Info cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeonCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Source", color = TextMuted, fontSize = 11.sp)
                        Text(
                            entry.sourceType.uppercase(),
                            color = NeonCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                NeonCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Confidence", color = TextMuted, fontSize = 11.sp)
                        Text(
                            "${(entry.confidence * 100).toInt()}%",
                            color = SuccessGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                NeonCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Blocks", color = TextMuted, fontSize = 11.sp)
                        Text(
                            "${entry.blockCount}",
                            color = NeonPurple,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeonCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Processing Time", color = TextMuted, fontSize = 11.sp)
                        Text(
                            "${entry.processingTimeMs}ms",
                            color = Secondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                NeonCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Date", color = TextMuted, fontSize = 11.sp)
                        Text(
                            SimpleDateFormat("MMM dd, yyyy", Locale.US)
                                .format(Date(entry.createdAt)),
                            color = TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Tags
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = "Tags",
                action = if (isEditingTags) "Save" else "Edit",
                onAction = {
                    if (isEditingTags) {
                        viewModel.updateTags(entry.id, tagText)
                    }
                    isEditingTags = !isEditingTags
                }
            )

            if (isEditingTags) {
                OutlinedTextField(
                    value = tagText,
                    onValueChange = { tagText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Add tags separated by commas...", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = Primary.copy(alpha = 0.5f),
                        unfocusedBorderColor = DarkSurfaceVariant,
                        cursorColor = Primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            } else if (entry.tags.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    entry.tags.split(",").filter { it.isNotBlank() }.forEach { tag ->
                        StatusBadge(text = tag.trim(), color = NeonPurple)
                    }
                }
            }

            // Cleaned text
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(title = "Recognized Text")

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard)
            ) {
                Text(
                    text = entry.cleanedText.ifBlank { entry.rawText },
                    color = TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Raw text (expandable)
            if (entry.cleanedText != entry.rawText) {
                Spacer(modifier = Modifier.height(12.dp))
                var showRaw by remember { mutableStateOf(false) }
                TextButton(onClick = { showRaw = !showRaw }) {
                    Text(
                        if (showRaw) "Hide Raw Text" else "Show Raw Text",
                        color = Secondary,
                        fontSize = 13.sp
                    )
                }
                if (showRaw) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = DarkSurfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = entry.rawText,
                            color = TextMuted,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Bottom actions
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurface,
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                GlowButton(
                    text = "Copy",
                    icon = Icons.Default.ContentCopy,
                    onClick = {
                        val clipboard = viewModel.getApplication<android.app.Application>()
                            .getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText(
                            "OCR Text",
                            entry.cleanedText.ifBlank { entry.rawText }
                        )
                        clipboard.setPrimaryClip(clip)
                        viewModel.showToast("Copied to clipboard")
                    },
                    glowColor = Secondary
                )
                GlowButton(
                    text = "Share",
                    icon = Icons.Default.Share,
                    onClick = {
                        val sendIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(
                                android.content.Intent.EXTRA_TEXT,
                                entry.cleanedText.ifBlank { entry.rawText }
                            )
                            type = "text/plain"
                        }
                        val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                        viewModel.getApplication<android.app.Application>()
                            .let { app ->
                                shareIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                app.startActivity(shareIntent)
                            }
                    },
                    glowColor = NeonPurple
                )
            }
        }
    }
}
