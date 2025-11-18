package com.truonganim.saveimage.image

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.media.MediaScannerConnection
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object ImageSaveUtils {

    fun downloadBitmapFromUrl(imageUrl: String): Bitmap? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(imageUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
            }
            connection!!.inputStream.use { input ->
                BitmapFactory.decodeStream(input)
            }
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    @Throws(IOException::class)
    fun saveImageToGalleryUsingMediaStore(
        context: Context,
        imageUrl: String,
        mimeType: String = "image/jpeg"
    ): Uri {
        val bitmap = downloadBitmapFromUrl(imageUrl)
            ?: throw IOException("Unable to download image.")

        val fileName = "test_image_${System.currentTimeMillis()}.jpg"

        val resolver = context.contentResolver

        val imageCollection: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/TestSaveImage"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val imageUri = resolver.insert(imageCollection, contentValues)
            ?: throw IOException("Failed to create MediaStore record.")

        try {
            resolver.openOutputStream(imageUri)?.use { outputStream ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)) {
                    throw IOException("Bitmap compression failed.")
                }
            } ?: throw IOException("Failed to open output stream.")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val updateValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(imageUri, updateValues, null, null)
            }

            return imageUri
        } catch (e: Exception) {
            resolver.delete(imageUri, null, null)
            throw e
        }
    }

    @Throws(IOException::class)
    fun saveImageToAppFolderAndScan(
        context: Context,
        imageUrl: String,
        mimeType: String = "image/jpeg"
    ): Uri {
        val bitmap = downloadBitmapFromUrl(imageUrl)
            ?: throw IOException("Unable to download image.")

        val dir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: throw IOException("External storage not available.")

        if (!dir.exists() && !dir.mkdirs()) {
            throw IOException("Failed to create directory: ${dir.absolutePath}")
        }

        val fileName = "app_image_${System.currentTimeMillis()}.jpg"
        val file = File(dir, fileName)

        FileOutputStream(file).use { outputStream ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)) {
                throw IOException("Bitmap compression failed.")
            }
        }

        MediaScannerConnection.scanFile(
            context,
            arrayOf(file.absolutePath),
            arrayOf(mimeType),
            null
        )

        return Uri.fromFile(file)
    }

    @Throws(IOException::class)
    fun saveImageToGuessedPublicPicturesPath(
        context: Context,
        imageUrl: String,
        mimeType: String = "image/jpeg"
    ): Uri {
        val bitmap = downloadBitmapFromUrl(imageUrl)
            ?: throw IOException("Unable to download image.")

        val picturesDir = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_PICTURES
        )

        if (!picturesDir.exists() && !picturesDir.mkdirs()) {
            throw IOException("Failed to create directory: ${picturesDir.absolutePath}")
        }

        val fileName = "guessed_public_${System.currentTimeMillis()}.jpg"
        val file = File(picturesDir, fileName)

        FileOutputStream(file).use { outputStream ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)) {
                throw IOException("Bitmap compression failed.")
            }
        }

        MediaScannerConnection.scanFile(
            context,
            arrayOf(file.absolutePath),
            arrayOf(mimeType),
            null
        )

        return Uri.fromFile(file)
    }

}

