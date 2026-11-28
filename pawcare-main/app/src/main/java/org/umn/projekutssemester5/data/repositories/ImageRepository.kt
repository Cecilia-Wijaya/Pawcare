package org.umn.projekutssemester5.data.repositories

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

class ImageRepository(private val bucketName: String = "report-images") {
    private val supabase = SupabaseConfig.client

    suspend fun uploadImage(file: File): String {
        return uploadImageBytes(file.readBytes(), file.extension.ifBlank { "jpg" })
    }

    suspend fun uploadImageBytes(bytes: ByteArray, extension: String = "jpg"): String {
        val fileName = "${UUID.randomUUID()}.$extension"

        supabase.storage
            .from(bucketName)
            .upload(path = fileName, data = bytes)

        return fileName
    }

    /**
     * Helper serbaguna untuk meng-upload foto dari Bitmap kamera atau Uri galeri.
     */
    suspend fun uploadReportImage(
        context: Context,
        bitmap: Bitmap?,
        uri: Uri?
    ): String? = withContext(Dispatchers.IO) {
        if (bitmap != null) {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            val byteArray = stream.toByteArray()
            return@withContext uploadImageBytes(byteArray, "jpg")
        }

        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes()
            }
            if (bytes != null && bytes.isNotEmpty()) {
                return@withContext uploadImageBytes(bytes, "jpg")
            }
        }

        null
    }

    fun getImageUrl(path: String): String {
        return supabase.storage
            .from(bucketName)
            .publicUrl(path)
    }
}
