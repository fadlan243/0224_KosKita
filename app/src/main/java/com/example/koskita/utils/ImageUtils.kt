
package com.example.koskita.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

object ImageUtils {

    private val allowedMimeTypes = setOf(
        "image/jpeg",
        "image/png"
    )

    fun createImagePart(
        context: Context,
        uri: Uri,
        partName: String = "file"
    ): MultipartBody.Part {

        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)
            ?: throw IllegalArgumentException("Format gambar tidak dikenali.")

        require(mimeType in allowedMimeTypes) {
            "Format gambar harus JPG atau PNG."
        }

        val fileName = getFileName(context, uri)
        val extension = if (mimeType == "image/png") ".png" else ".jpg"

        val file = File(
            context.cacheDir,
            "upload_${System.currentTimeMillis()}_$fileName"
        )

        contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) {
                "Gagal membaca gambar."
            }

            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }

        require(file.length() <= 2 * 1024 * 1024) {
            "Ukuran gambar maksimal 2 MB."
        }

        val requestBody = file.asRequestBody(
            mimeType.toMediaTypeOrNull()
        )

        return MultipartBody.Part.createFormData(
            partName,
            file.name.ifBlank { "gambar$extension" },
            requestBody
        )
    }

    private fun getFileName(
        context: Context,
        uri: Uri
    ): String {
        var fileName = "gambar"

        context.contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )?.use { cursor ->

            val nameIndex = cursor.getColumnIndex(
                OpenableColumns.DISPLAY_NAME
            )

            if (cursor.moveToFirst() && nameIndex >= 0) {
                fileName = cursor.getString(nameIndex)
                    ?.takeIf { it.isNotBlank() }
                    ?: "gambar"
            }
        }

        return fileName
    }
}
