package com.example.core

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val TAG = "MedicineBarcode"

/**
 * Offline on-device QR & Barcode scanner powered by ML Kit.
 * Extracts raw text/URL/GS1/EAN/UPC values from medicine packs and QR labels.
 */
object MedicineBarcodeHelper {
    suspend fun decodeBarcodeOrQr(bitmap: Bitmap): String? {
        return try {
            suspendCancellableCoroutine { cont ->
                val scanner = BarcodeScanning.getClient()
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                scanner.process(inputImage)
                    .addOnSuccessListener { barcodes ->
                        val firstVal = barcodes.firstNotNullOfOrNull { bc ->
                            bc.rawValue?.trim()?.takeIf { it.isNotBlank() }
                                ?: bc.displayValue?.trim()?.takeIf { it.isNotBlank() }
                        }
                        scanner.close()
                        if (cont.isActive) cont.resume(firstVal)
                    }
                    .addOnFailureListener { err ->
                        Log.w(TAG, "Barcode scan failed gracefully; falling back to vision analysis", err)
                        scanner.close()
                        if (cont.isActive) cont.resume(null)
                    }
            }
        } catch (e: Exception) {
            Log.w(TAG, "ML Kit barcode scanner unavailable on this image", e)
            null
        }
    }
}
