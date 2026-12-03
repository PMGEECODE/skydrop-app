package com.famage.skydrop.ui.components

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import java.nio.ByteBuffer

/**
 * Pure-Kotlin/ZXing QR code decoder operating directly on CameraX YUV_420_888
 * luma (Y) planes. Requires zero native libraries and handles padded row strides
 * as well as both normal and inverted QR codes.
 */
object QrCodeDecoder {

    private val decodeHints: Map<DecodeHintType, Any> = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.TRY_HARDER to true,
        DecodeHintType.ALSO_INVERTED to true
    )

    /**
     * Extracts the Y-plane bytes from a CameraX ByteBuffer, removing any row
     * stride padding, and decodes a QR code if present.
     */
    fun decodeYPlaneBuffer(
        buffer: ByteBuffer,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int = 1
    ): String? {
        if (width <= 0 || height <= 0 || rowStride < width || pixelStride <= 0) return null

        val yBytes = ByteArray(width * height)
        val duplicate = buffer.duplicate()
        duplicate.rewind()

        if (rowStride == width && pixelStride == 1) {
            if (duplicate.remaining() < yBytes.size) return null
            duplicate.get(yBytes)
        } else {
            val rowBuffer = ByteArray(rowStride)
            for (row in 0 until height) {
                val remaining = duplicate.remaining()
                if (remaining <= 0) return null
                val toRead = minOf(rowStride, remaining)
                duplicate.get(rowBuffer, 0, toRead)
                val destOffset = row * width
                if (pixelStride == 1) {
                    if (toRead < width) return null
                    System.arraycopy(rowBuffer, 0, yBytes, destOffset, width)
                } else {
                    for (col in 0 until width) {
                        val srcIdx = col * pixelStride
                        if (srcIdx >= toRead) return null
                        yBytes[destOffset + col] = rowBuffer[srcIdx]
                    }
                }
            }
        }

        return decodeYPlane(yBytes, width, height)
    }

    /**
     * Decodes a QR code from a tightly packed grayscale (Y-plane) byte array of
     * size `width * height`.
     */
    fun decodeYPlane(yBytes: ByteArray, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || yBytes.size < width * height) return null

        val source = PlanarYUVLuminanceSource(
            yBytes,
            width,
            height,
            0,
            0,
            width,
            height,
            false
        )

        val reader = QRCodeReader()
        return tryDecode(reader, BinaryBitmap(HybridBinarizer(source)))
            ?: tryDecode(reader, BinaryBitmap(HybridBinarizer(source.invert())))
            ?: tryDecode(reader, BinaryBitmap(GlobalHistogramBinarizer(source)))
    }

    private fun tryDecode(reader: QRCodeReader, bitmap: BinaryBitmap): String? {
        return try {
            reader.decode(bitmap, decodeHints).text
        } catch (_: NotFoundException) {
            null
        } catch (_: Exception) {
            null
        } finally {
            reader.reset()
        }
    }
}
