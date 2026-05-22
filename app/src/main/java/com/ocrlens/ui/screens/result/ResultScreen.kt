package com.ocrlens.ui.screens.result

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ocrlens.data.model.OCRHistory
import com.ocrlens.ui.components.*
import com.ocrlens.ui.screens.MainViewModel
import com.ocrlens.ui.theme.*
import com.ocrlens.util.TextCleaner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    entryId: Long,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val recognizedText by viewModel.recognizedText.collectAsState()
    val cleanedText by viewModel.cleanedText.collectAsState()
    val ocrResult by viewModel.ocrResult.collectAsState()
    val barcodes by viewModel.barcodes.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    val entries by viewModel.historyEntries.collectAsState()
    val historyEntry = entries.find { it.id == entryId } ?: entries.firstOrNull()

    val displayText = historyEntry?.cleanedText?.ifBlank { historyEntry.rawText }
        ?: cleanedText?.text
        ?: recognizedText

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
                text = "OCR Result",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onNavigateHome) {
                Icon(Icons.Default.Home, contentDescription = "Home", tint = TextSecondary)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Confidence and stats
            if (ocrResult != null || historyEntry != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Confidence", color = TextMuted, fontSize = 11.sp)
                            ConfidenceBar(
                                confidence = historyEntry?.confidence ?: ocrResult?.confidence ?: 0f,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    NeonCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Text Length", color = TextMuted, fontSize = 11.sp)
                            Text(
                                "${displayText.length} chars",
                                color = Secondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Barcode results
            if (barcodes.isNotEmpty()) {
                SectionHeader(title = "Detected Codes")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    barcodes.forEach { barcode ->
                        BarcodeChip(
                            barcodeValue = barcode.displayValue ?: barcode.rawValue ?: "Unknown",
                            barcodeType = when (barcode.format) {
                                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_QR_CODE -> "QR Code"
                                com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_128 -> "Code 128"
                                else -> "Code"
                            },
                            onClick = {
                                clipboardManager.setText(
                                    AnnotatedString(barcode.displayValue ?: barcode.rawValue ?: "")
                                )
                                viewModel.showToast("Copied barcode value")
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Detected entities
            cleanedText?.let { cleaned ->
                if (cleaned.detectedUrls.isNotEmpty() || cleaned.detectedEmails.isNotEmpty() || cleaned.detectedPhones.isNotEmpty()) {
                    SectionHeader(title = "Detected Items")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (cleaned.detectedUrls.isNotEmpty()) {
                            Text("Links", color = TextSecondary, fontSize = 13.sp)
                            cleaned.detectedUrls.forEach { url ->
                                Surface(
                                    onClick = {
                                        try {
                                            val intent = android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(url)
                                            )
                                            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                            viewModel.getApplication<android.app.Application>()
                                                .startActivity(intent)
                                        } catch (_: Exception) {}
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Secondary.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = url,
                                        color = Secondary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        if (cleaned.detectedEmails.isNotEmpty()) {
                            Text("Emails", color = TextSecondary, fontSize = 13.sp)
                            cleaned.detectedEmails.forEach { email ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NeonPurple.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = email,
                                        color = NeonPurple,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        if (cleaned.detectedPhones.isNotEmpty()) {
                            Text("Phone Numbers", color = TextSecondary, fontSize = 13.sp)
                            cleaned.detectedPhones.forEach { phone ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SuccessGreen.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = phone,
                                        color = SuccessGreen,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Main text result
            SectionHeader(title = "Extracted Text")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard)
            ) {
                Text(
                    text = displayText,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // OCR blocks detail
            ocrResult?.blocks?.let { blocks ->
                if (blocks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    var showBlocks by remember { mutableStateOf(false) }
                    TextButton(onClick = { showBlocks = !showBlocks }) {
                        Text(
                            if (showBlocks) "Hide Text Blocks" else "Show Text Blocks (${blocks.size})",
                            color = Secondary,
                            fontSize = 13.sp
                        )
                    }
                    if (showBlocks) {
                        blocks.forEachIndexed { index, block ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = DarkSurfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Block ${index + 1}",
                                            color = NeonPurple,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "(${block.lines.size} lines)",
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        ConfidenceBar(
                                            confidence = block.confidence,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = block.text,
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Bottom actions
        if (!isProcessing) {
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
                        text = "Copy All",
                        icon = Icons.Default.ContentCopy,
                        onClick = {
                            clipboardManager.setText(AnnotatedString(displayText))
                            viewModel.showToast("Text copied")
                        },
                        glowColor = Secondary
                    )
                    GlowButton(
                        text = "Share",
                        icon = Icons.Default.Share,
                        onClick = {
                            val sendIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                putExtra(android.content.Intent.EXTRA_TEXT, displayText)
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
                    GlowButton(
                        text = "New Scan",
                        icon = Icons.Default.Camera,
                        onClick = onNavigateHome,
                        glowColor = Primary
                    )
                }
            }
        }
    }

    ProcessingOverlay(isProcessing = isProcessing)
}
