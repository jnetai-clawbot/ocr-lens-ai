package com.ocrlens.ui.screens.gallery

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ocrlens.data.model.OCRSourceType
import com.ocrlens.ui.components.*
import com.ocrlens.ui.screens.MainViewModel
import com.ocrlens.ui.theme.*

@Composable
fun GalleryScreen(
    viewModel: MainViewModel,
    onNavigateToResult: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isProcessing by viewModel.isProcessing.collectAsState()
    val batchImages by viewModel.batchImages.collectAsState()

    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isMultiSelectMode by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEach { uri ->
            viewModel.addBatchImage(uri)
        }
        selectedImages = uris
        if (uris.size == 1) {
            processSingleImage(uris.first(), context, viewModel)
        }
    }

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
                text = "Import Images",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = {
                isMultiSelectMode = !isMultiSelectMode
            }) {
                Icon(
                    if (isMultiSelectMode) Icons.Default.CheckBox else Icons.Default.IndeterminateCheckBox,
                    contentDescription = "Multi-select",
                    tint = if (isMultiSelectMode) Secondary else TextMuted
                )
            }
        }

        // Main content
        if (batchImages.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.Image,
                title = "No Images Selected",
                subtitle = "Pick images from gallery to extract text"
            )
        } else {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(
                    title = "Selected (${batchImages.size})",
                    action = if (isMultiSelectMode) "Process All" else null,
                    onAction = isMultiSelectMode.takeIf { it }?.let {
                        {
                            viewModel.showToast("Processing ${batchImages.size} images")
                        }
                    }
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(batchImages, key = { it.toString() }) { uri ->
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(uri)
                                .crossfade(true)
                                .size(300)
                                .build(),
                            contentDescription = "Image",
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, DarkSurfaceVariant, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (isMultiSelectMode) {
                                        if (selectedImages.contains(uri)) {
                                            selectedImages = selectedImages - uri
                                        } else {
                                            selectedImages = selectedImages + uri
                                        }
                                    } else {
                                        processSingleImage(uri, context, viewModel)
                                    }
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }

        // Bottom action bar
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
                    text = "Pick Images",
                    icon = Icons.Default.Photo,
                    onClick = {
                        imagePickerLauncher.launch("image/*")
                    },
                    glowColor = Primary
                )
                if (batchImages.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            viewModel.clearBatchImages()
                            selectedImages = emptyList()
                        }
                    ) {
                        Text("Clear", color = ErrorRed, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }

    ProcessingOverlay(isProcessing = isProcessing)
}

private fun processSingleImage(uri: Uri, context: android.content.Context, viewModel: MainViewModel) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()
        bitmap?.let {
            viewModel.processBitmap(it, OCRSourceType.GALLERY)
        }
    } catch (e: Exception) {
        viewModel.showToast("Failed to load image: ${e.message}")
    }
}
