package com.ocrlens.engine

import android.graphics.*
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.ocrlens.data.model.*
import com.ocrlens.logger.DebugLogger
import kotlinx.coroutines.*
import java.io.File

class OCREngine {
    companion object {
        private const val TAG = "OCREngine"
    }

    private val textRecognizer: TextRecognizer = try {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    } catch (e: Exception) {
        DebugLogger.e(TAG, "Failed to initialize OCR recognizer", "OCR-ENG-001", e)
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val barcodeScanner = try {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_ALL_FORMATS
                )
                .build()
        )
    } catch (e: Exception) {
        DebugLogger.e(TAG, "Failed to initialize barcode scanner", "OCR-ENG-002", e)
        null
    }

    suspend fun recognizeText(bitmap: Bitmap): Result<OCRResult> = withContext(Dispatchers.Default) {
        val startTime = System.currentTimeMillis()
        DebugLogger.d(TAG, "OCR started", "OCR-001", mapOf(
            "width" to bitmap.width.toString(),
            "height" to bitmap.height.toString()
        ))

        return@withContext try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val visionText = withContext(Dispatchers.IO) {
                suspendCancellableCoroutine { continuation ->
                    textRecognizer.process(image)
                        .addOnSuccessListener { result ->
                            DebugLogger.d(TAG, "OCR completed successfully", "OCR-002", mapOf(
                                "blocks" to result.textBlocks.size.toString(),
                                "lines" to result.textBlocks.sumOf { it.lines.size }.toString()
                            ))
                            continuation.resumeWith(Result.success(result))
                        }
                        .addOnFailureListener { e ->
                            DebugLogger.e(TAG, "OCR recognition failed", "OCR-ERR-002", e)
                            continuation.resumeWith(Result.failure(e))
                        }
                }
            }

            val blocks = visionText.textBlocks.map { block ->
                TextBlock(
                    text = block.text,
                    confidence = block.confidence ?: 0f,
                    boundingBox = block.boundingBox?.let { rect ->
                        OCRRect(
                            left = rect.left.toFloat(),
                            top = rect.top.toFloat(),
                            right = rect.right.toFloat(),
                            bottom = rect.bottom.toFloat()
                        )
                    } ?: OCRRect(0f, 0f, 0f, 0f),
                    lines = block.lines.map { line ->
                        TextLine(
                            text = line.text,
                            confidence = line.confidence ?: 0f,
                            boundingBox = line.boundingBox?.let { rect ->
                                OCRRect(
                                    left = rect.left.toFloat(),
                                    top = rect.top.toFloat(),
                                    right = rect.right.toFloat(),
                                    bottom = rect.bottom.toFloat()
                                )
                            } ?: OCRRect(0f, 0f, 0f, 0f)
                        )
                    },
                    cornerPoints = block.cornerPoints?.map { PointF(it.x, it.y) } ?: emptyList()
                )
            }

            val avgConfidence = if (blocks.isNotEmpty()) {
                blocks.map { it.confidence }.average().toFloat()
            } else 0f

            val elapsed = System.currentTimeMillis() - startTime
            DebugLogger.d(TAG, "OCR processing done", "OCR-003", mapOf(
                "time_ms" to elapsed.toString(),
                "confidence" to String.format("%.2f", avgConfidence)
            ))

            Result.success(
                OCRResult(
                    text = visionText.text,
                    blocks = blocks,
                    confidence = avgConfidence,
                    language = "eng",
                    processingTimeMs = elapsed
                )
            )
        } catch (e: Exception) {
            DebugLogger.e(TAG, "OCR processing exception", "OCR-ERR-003", e)
            Result.failure(e)
        }
    }

    suspend fun scanBarcodes(bitmap: Bitmap): Result<List<Barcode>> =
        withContext(Dispatchers.Default) {
            DebugLogger.d(TAG, "Barcode scanning started", "OCR-004")
            return@withContext try {
                val scanner = barcodeScanner
                    ?: return@withContext Result.failure(Exception("Barcode scanner not initialized"))
                val image = InputImage.fromBitmap(bitmap, 0)
                val barcodes = withContext(Dispatchers.IO) {
                    suspendCancellableCoroutine { continuation ->
                        scanner.process(image)
                            .addOnSuccessListener { result ->
                                DebugLogger.d(TAG, "Barcode scan complete", "OCR-005", mapOf(
                                    "count" to result.size.toString()
                                ))
                                continuation.resumeWith(Result.success(result))
                            }
                            .addOnFailureListener { e ->
                                DebugLogger.e(TAG, "Barcode scan failed", "OCR-ERR-004", e)
                                continuation.resumeWith(Result.failure(e))
                            }
                    }
                }
                Result.success(barcodes)
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Barcode scanning exception", "OCR-ERR-005", e)
                Result.failure(e)
            }
        }

    suspend fun recognizeTextFromFile(file: File): Result<OCRResult> {
        DebugLogger.d(TAG, "OCR from file", "OCR-006", mapOf("path" to file.absolutePath))
        return try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                ?: return Result.failure(Exception("Failed to decode image: ${file.name}"))
            recognizeText(bitmap)
        } catch (e: Exception) {
            DebugLogger.e(TAG, "OCR from file failed", "OCR-ERR-006", e)
            Result.failure(e)
        }
    }

    fun shutdown() {
        try {
            textRecognizer.close()
            barcodeScanner?.close()
            DebugLogger.i(TAG, "OCR engine shutdown", "OCR-007")
        } catch (e: Exception) {
            DebugLogger.e(TAG, "OCR engine shutdown error", "OCR-ERR-007", e)
        }
    }
}
