package com.geladeirachef.testing

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

/**
 * Salva a tela atual em `Android/data/com.geladeirachef/files/screenshots/<nome>.png`, para comparar
 * com o Stitch. O arquivo some quando o app é desinstalado (o connectedAndroidTest desinstala no fim).
 */
fun SemanticsNodeInteractionsProvider.saveScreenshot(name: String) {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    val dir = File(context.getExternalFilesDir(null), "screenshots").apply { mkdirs() }
    val bitmap = onRoot().captureToImage().asAndroidBitmap()
    File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
}
