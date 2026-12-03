package com.famage.skydrop.ui.components

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.nio.ByteBuffer

class QrCodeDecoderTest {

    private fun renderQrToYPlane(
        content: String,
        size: Int = 256,
        inverted: Boolean = false
    ): ByteArray {
        val hints = mapOf(EncodeHintType.MARGIN to 2)
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val yBytes = ByteArray(size * size)
        val dark = if (inverted) 240.toByte() else 16.toByte()
        val light = if (inverted) 16.toByte() else 240.toByte()
        for (y in 0 until size) {
            val rowOffset = y * size
            for (x in 0 until size) {
                yBytes[rowOffset + x] = if (matrix.get(x, y)) dark else light
            }
        }
        return yBytes
    }

    @Test
    fun decodesStandardPairingQrCode() {
        val uri = "skydrop://pair?host=192.168.1.42&port=8444&tls=0&name=DeskPC&id=abc123&secret=xyz789"
        val yBytes = renderQrToYPlane(uri)
        assertEquals(uri, QrCodeDecoder.decodeYPlane(yBytes, 256, 256))
    }

    @Test
    fun decodesInvertedQrCode() {
        val uri = "skydrop://pair?host=192.168.1.42&port=8444&tls=1&name=DarkScreen&id=dev1&secret=sec1"
        val yBytes = renderQrToYPlane(uri, inverted = true)
        assertEquals(uri, QrCodeDecoder.decodeYPlane(yBytes, 256, 256))
    }

    @Test
    fun decodesBufferWithPaddedRowStride() {
        val uri = "skydrop://pair?host=10.0.0.5&port=8444&tls=0&name=Laptop&id=id2&secret=sec2"
        val width = 256
        val height = 256
        val rowStride = 288 // 32 bytes padding per row (common on Android CameraX)
        val packed = renderQrToYPlane(uri, width)
        val padded = ByteArray(rowStride * height)
        for (row in 0 until height) {
            System.arraycopy(packed, row * width, padded, row * rowStride, width)
        }

        val decoded = QrCodeDecoder.decodeYPlaneBuffer(
            buffer = ByteBuffer.wrap(padded),
            width = width,
            height = height,
            rowStride = rowStride,
            pixelStride = 1
        )
        assertEquals(uri, decoded)
    }

    @Test
    fun returnsNullOnBlankFrame() {
        val blank = ByteArray(256 * 256) { 128.toByte() }
        assertNull(QrCodeDecoder.decodeYPlane(blank, 256, 256))
    }
}
