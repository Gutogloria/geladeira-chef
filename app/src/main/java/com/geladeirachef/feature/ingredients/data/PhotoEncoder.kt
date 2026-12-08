package com.geladeirachef.feature.ingredients.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import androidx.core.net.toUri
import com.geladeirachef.core.common.AiFailure
import com.geladeirachef.core.di.IoDispatcher
import com.geladeirachef.core.network.gemini.GeminiImage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Base64
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/** Prepara a foto para envio ao Gemini. */
interface PhotoEncoder {
    /** Lê a foto em [photoUri] e devolve uma versão reduzida em base64; falha com [AiFailure.ImageUnreadable]. */
    suspend fun encode(photoUri: String): GeminiImage
}

/**
 * Reduz a foto (lado maior até [MAX_SIDE] px) e comprime em JPEG, para a requisição ficar pequena e rápida.
 */
class AndroidPhotoEncoder @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PhotoEncoder {

    override suspend fun encode(photoUri: String): GeminiImage = withContext(ioDispatcher) {
        try {
            val bitmap = decodeScaled(photoUri) ?: throw AiFailure.ImageUnreadable()
            val bytes = ByteArrayOutputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                bitmap.recycle()
                out.toByteArray()
            }
            GeminiImage(mimeType = "image/jpeg", base64Data = Base64.getEncoder().encodeToString(bytes))
        } catch (e: IOException) {
            throw AiFailure.ImageUnreadable(e)
        } catch (e: SecurityException) {
            throw AiFailure.ImageUnreadable(e)
        } catch (e: IllegalArgumentException) {
            throw AiFailure.ImageUnreadable(e)
        }
    }

    private fun decodeScaled(photoUri: String): Bitmap? {
        val uri = photoUri.toUri()
        val resolver = context.contentResolver

        // Com inJustDecodeBounds o decodeStream sempre devolve null: só o tamanho é preenchido em `bounds`.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val stream = resolver.openInputStream(uri) ?: return null
        stream.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        // Primeiro reduz por potência de 2 na leitura (economiza memória), depois ajusta o tamanho exato.
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: return null

        val largest = max(decoded.width, decoded.height)
        if (largest <= MAX_SIDE) return decoded
        val scale = MAX_SIDE.toFloat() / largest
        val scaled = decoded.scale((decoded.width * scale).roundToInt(), (decoded.height * scale).roundToInt())
        if (scaled != decoded) decoded.recycle()
        return scaled
    }

    private companion object {
        const val MAX_SIDE = 1280
        const val JPEG_QUALITY = 85
    }
}
