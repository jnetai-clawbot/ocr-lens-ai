package com.ocrlens.ui.screens

import android.app.Application
import android.graphics.*
import android.net.Uri
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.*
import com.google.mlkit.vision.barcode.common.Barcode
import com.ocrlens.data.db.OCDatabase
import com.ocrlens.data.model.*
import com.ocrlens.engine.OCREngine
import com.ocrlens.logger.DebugLogger
import com.ocrlens.util.TextCleaner
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "MainViewModel"
    private val db = OCRDatabase.getInstance(application)
    val historyDao = db.ocrHistoryDao()
    val tagDao = db.ocrTagDao()
    private val ocrEngine = OCREngine()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _ocrResult = MutableStateFlow<OCRResult?>(null)
    val ocrResult: StateFlow<OCRResult?> = _ocrResult.asStateFlow()

    private val _historyEntries = MutableStateFlow<List<OCRHistory>>(emptyList())
    val historyEntries: StateFlow<List<OCRHistory>> = _historyEntries.asStateFlow()

    private val _barcodes = MutableStateFlow<List<Barcode>>(emptyList())
    val barcodes: StateFlow<List<Barcode>> = _barcodes.asStateFlow()

    private val _cleanedText = MutableStateFlow<CleanedText?>(null)
    val cleanedText: StateFlow<CleanedText?> = _cleanedText.asStateFlow()

    private val _flashState = MutableStateFlow(FlashMode.OFF)
    val flashState: StateFlow<FlashMode> = _flashState.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _batchImages = MutableStateFlow<List<Uri>>(emptyList())
    val batchImages: StateFlow<List<Uri>> = _batchImages.asStateFlow()

    init {
        DebugLogger.d(TAG, "ViewModel initialized", "VM-001")
        loadHistory()
    }

    fun processBitmap(bitmap: Bitmap, sourceType: OCRSourceType) {
        scope.launch {
            _isProcessing.value = true
            _errorMessage.value = null
            DebugLogger.d(TAG, "Processing bitmap", "VM-002", mapOf(
                "source" to sourceType.value,
                "size" to "${bitmap.width}x${bitmap.height}"
            ))

            val ocrCoroutine = async { ocrEngine.recognizeText(bitmap) }
            val barcodeCoroutine = async { ocrEngine.scanBarcodes(bitmap) }

            val ocrOutcome = ocrCoroutine.await()
            val barcodeOutcome = barcodeCoroutine.await()

            ocrOutcome.onSuccess { result ->
                _ocrResult.value = result
                _recognizedText.value = result.text

                val cleaned = TextCleaner.clean(result.text)
                _cleanedText.value = cleaned

                val entry = OCRHistory(
                    rawText = result.text,
                    cleanedText = cleaned.text,
                    sourceType = sourceType.value,
                    confidence = result.confidence,
                    blockCount = result.blocks.size,
                    lineCount = result.blocks.sumOf { it.lines.size },
                    processingTimeMs = result.processingTimeMs
                )

                try {
                    val id = historyDao.insert(entry)
                    DebugLogger.d(TAG, "OCR history saved", "VM-003", mapOf("id" to id.toString()))
                    loadHistory()
                } catch (e: Exception) {
                    DebugLogger.e(TAG, "Failed to save OCR history", "VM-ERR-001", e)
                }
            }

            ocrOutcome.onFailure { error ->
                DebugLogger.e(TAG, "OCR processing failed", "VM-ERR-002", error)
                _errorMessage.value = "OCR failed: ${error.message}"
                _toastMessage.emit("Text recognition failed")
            }

            barcodeOutcome.onSuccess { barcodes ->
                if (barcodes.isNotEmpty()) {
                    _barcodes.value = barcodes
                    DebugLogger.d(TAG, "Barcodes detected", "VM-004", mapOf("count" to barcodes.size.toString()))
                }
            }

            _isProcessing.value = false
        }
    }

    fun clearResult() {
        _recognizedText.value = ""
        _ocrResult.value = null
        _cleanedText.value = null
        _barcodes.value = emptyList()
        _errorMessage.value = null
    }

    fun toggleFlash(): FlashMode =
        when (_flashState.value) {
            FlashMode.OFF -> FlashMode.ON.also { _flashState.value = it }
            FlashMode.ON -> FlashMode.AUTO.also { _flashState.value = it }
            FlashMode.AUTO -> FlashMode.OFF.also { _flashState.value = it }
            else -> FlashMode.OFF.also { _flashState.value = it }
        }

    enum class FlashMode { OFF, ON, AUTO }

    private fun loadHistory() {
        scope.launch {
            try {
                _historyEntries.value = historyDao.getAll()
                DebugLogger.d(TAG, "History loaded", "VM-005", mapOf("count" to _historyEntries.value.size.toString()))
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Failed to load history", "VM-ERR-003", e)
            }
        }
    }

    fun deleteEntry(id: Long) {
        scope.launch {
            try {
                historyDao.delete(id)
                loadHistory()
                DebugLogger.d(TAG, "Entry deleted", "VM-006", mapOf("id" to id.toString()))
                _toastMessage.emit("Entry deleted")
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Delete failed", "VM-ERR-004", e)
                _toastMessage.emit("Failed to delete entry")
            }
        }
    }

    fun deleteSelected(ids: List<Long>) {
        scope.launch {
            try {
                historyDao.deleteSelected(ids)
                loadHistory()
                DebugLogger.d(TAG, "Entries deleted", "VM-007", mapOf("count" to ids.size.toString()))
                _toastMessage.emit("${ids.size} entries deleted")
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Batch delete failed", "VM-ERR-005", e)
            }
        }
    }

    fun deleteAllHistory() {
        scope.launch {
            try {
                historyDao.deleteAll()
                loadHistory()
                DebugLogger.d(TAG, "All history deleted", "VM-008")
                _toastMessage.emit("All history cleared")
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Delete all failed", "VM-ERR-006", e)
            }
        }
    }

    fun toggleFavorite(id: Long, isFavorite: Boolean) {
        scope.launch {
            try {
                historyDao.toggleFavorite(id, isFavorite)
                loadHistory()
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Toggle favorite failed", "VM-ERR-007", e)
            }
        }
    }

    fun updateTags(id: Long, tags: String) {
        scope.launch {
            try {
                historyDao.updateTags(id, tags)
                loadHistory()
                DebugLogger.d(TAG, "Tags updated", "VM-009", mapOf("id" to id.toString()))
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Tag update failed", "VM-ERR-008", e)
            }
        }
    }

    fun searchHistory(query: String) {
        scope.launch {
            try {
                _historyEntries.value = if (query.isBlank()) {
                    historyDao.getAll()
                } else {
                    historyDao.search(query)
                }
                DebugLogger.d(TAG, "Search executed", "VM-010", mapOf("query" to query))
            } catch (e: Exception) {
                DebugLogger.e(TAG, "Search failed", "VM-ERR-009", e)
            }
        }
    }

    fun addBatchImage(uri: Uri) {
        _batchImages.value = _batchImages.value + uri
        DebugLogger.d(TAG, "Batch image added", "VM-011", mapOf("total" to _batchImages.value.size.toString()))
    }

    fun removeBatchImage(uri: Uri) {
        _batchImages.value = _batchImages.value - uri
    }

    fun clearBatchImages() {
        _batchImages.value = emptyList()
    }

    fun exportAsText(): String {
        val entries = _historyEntries.value
        val sb = StringBuilder()
        sb.appendLine("=== OCR Lens AI - History Export ===")
        sb.appendLine("Exported: ${System.currentTimeMillis()}")
        sb.appendLine()
        entries.forEach { entry ->
            sb.appendLine("--- Entry #${entry.id} (${entry.sourceType}) ---")
            sb.appendLine(entry.cleanedText.ifBlank { entry.rawText })
            sb.appendLine()
        }
        DebugLogger.d(TAG, "Text export generated", "VM-012", mapOf("entries" to entries.size.toString()))
        return sb.toString()
    }

    fun showToast(message: String) {
        scope.launch {
            _toastMessage.emit(message)
        }
    }

    override fun onCleared() {
        super.onCleared()
        scope.cancel()
        ocrEngine.shutdown()
        DebugLogger.d(TAG, "ViewModel cleared", "VM-013")
    }
}
