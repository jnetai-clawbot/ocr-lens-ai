package com.ocrlens

import android.app.Application
import com.ocrlens.logger.DebugLogger

class OCRLensApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DebugLogger.init(this)
        DebugLogger.i("OCRLensApp", "Application started", "APP-001", mapOf(
            "package" to packageName,
            "version" to "1.0.0"
        ))
    }

    override fun onTerminate() {
        DebugLogger.i("OCRLensApp", "Application terminating", "APP-002")
        DebugLogger.shutdown()
        super.onTerminate()
    }
}
