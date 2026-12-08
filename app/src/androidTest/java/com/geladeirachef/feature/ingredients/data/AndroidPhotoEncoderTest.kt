package com.geladeirachef.feature.ingredients.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.content.FileProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.geladeirachef.core.common.AiFailure
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Base64

class AndroidPhotoEncoderTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val encoder = AndroidPhotoEncoder(context, Dispatchers.IO)

    private fun photoUri(width: Int, height: Int): String {
        val file = File(context.cacheDir, "fotos/teste_encoder.jpg").apply { parentFile?.mkdirs() }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
    }

    @Test
    fun reduzAFotoGrandeParaNoMaximo1280PxEmJpeg() = runTest {
        val image = encoder.encode(photoUri(width = 2000, height = 1500))

        assertEquals("image/jpeg", image.mimeType)
        val bytes = Base64.getDecoder().decode(image.base64Data)
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        assertEquals(1280, decoded.width)
        assertEquals(960, decoded.height)
    }

    @Test
    fun fotoPequenaMantemOTamanho() = runTest {
        val bytes = Base64.getDecoder().decode(encoder.encode(photoUri(width = 640, height = 480)).base64Data)
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        assertEquals(640, decoded.width)
    }

    @Test
    fun uriInexistenteViraFotoIlegivel() = runTest {
        val failure = runCatching {
            encoder.encode("content://${context.packageName}.fileprovider/fotos/nao_existe.jpg")
        }.exceptionOrNull()
        assertTrue("Veio $failure", failure is AiFailure.ImageUnreadable)
    }
}
