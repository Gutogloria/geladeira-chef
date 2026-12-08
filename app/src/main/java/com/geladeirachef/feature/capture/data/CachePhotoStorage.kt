package com.geladeirachef.feature.capture.data

import android.content.Context
import androidx.core.content.FileProvider
import com.geladeirachef.feature.capture.domain.PhotoStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Guarda as fotos da câmera no cache do app (`cache/fotos/`), compartilhado com o app de câmera
 * pelo FileProvider. Fotos com mais de um dia são apagadas ao criar uma nova.
 */
class CachePhotoStorage @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PhotoStorage {

    override fun createCaptureUri(): String {
        val dir = File(context.cacheDir, PHOTOS_DIR).apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
        dir.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.delete() }

        val file = File(dir, "foto_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
    }

    private companion object {
        const val PHOTOS_DIR = "fotos"
    }
}
