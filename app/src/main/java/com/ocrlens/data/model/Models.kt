package com.ocrlens.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ocr_history")
data class OCRHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "raw_text")
    val rawText: String,

    @ColumnInfo(name = "cleaned_text")
    val cleanedText: String = "",

    @ColumnInfo(name = "source_type")
    val sourceType: String,

    @ColumnInfo(name = "image_path")
    val imagePath: String? = null,

    @ColumnInfo(name = "confidence")
    val confidence: Float = 0f,

    @ColumnInfo(name = "language")
    val language: String = "eng",

    @ColumnInfo(name = "block_count")
    val blockCount: Int = 0,

    @ColumnInfo(name = "line_count")
    val lineCount: Int = 0,

    @ColumnInfo(name = "tags")
    val tags: String = "",

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "processing_time_ms")
    val processingTimeMs: Long = 0
)

@Entity(tableName = "ocr_tags")
data class OCRTag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "color")
    val color: Int = 0xFF4CAF50.toInt()
)

data class OCRResult(
    val text: String,
    val blocks: List<TextBlock>,
    val confidence: Float,
    val language: String,
    val processingTimeMs: Long
)

data class TextBlock(
    val text: String,
    val confidence: Float,
    val boundingBox: OCRRect,
    val lines: List<TextLine>,
    val cornerPoints: List<PointF> = emptyList()
)

data class TextLine(
    val text: String,
    val confidence: Float,
    val boundingBox: OCRRect,
    val cornerPoints: List<PointF> = emptyList()
)

data class OCRRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

data class PointF(
    val x: Float,
    val y: Float
)

data class CleanedText(
    val text: String,
    val detectedUrls: List<String> = emptyList(),
    val detectedEmails: List<String> = emptyList(),
    val detectedPhones: List<String> = emptyList()
)

enum class OCRSourceType(val value: String) {
    CAMERA("camera"),
    GALLERY("gallery"),
    SCREENSHOT("screenshot"),
    CLIPBOARD("clipboard"),
    SHARE("share")
}
