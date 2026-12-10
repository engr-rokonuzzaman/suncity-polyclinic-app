package com.suncitypolyclinicsa.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

/** Real QR code (ZXing) — the encoded text is the verification text itself
 *  (never a made-up URL). Falls back to plain text if encoding fails. */
fun QrCodeBitmap(text: String, size: Int): androidx.compose.ui.graphics.ImageBitmap? {
    return try {
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(
                    x, y,
                    if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                )
            }
        }
        bitmap.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun QrCodeImage(text: String, sizeDp: Int = 160) {
    val bitmap = remember(text) { QrCodeBitmap(text, 512) }
    Box(modifier = Modifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(bitmap = bitmap, contentDescription = "QR code", modifier = Modifier.size(sizeDp.dp))
        } else {
            Text(text)
        }
    }
}
