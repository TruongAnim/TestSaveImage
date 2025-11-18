package com.truonganim.saveimage.ui.saveimage

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.truonganim.saveimage.image.ImageSaveUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SaveImageViewModel : ViewModel() {

    var imageUrl by mutableStateOf(DEFAULT_IMAGE_URL)
        private set

    var imageBitmap by mutableStateOf<ImageBitmap?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    fun loadImageIfNeeded() {
        if (imageBitmap != null || isLoading) return

        viewModelScope.launch {
            isLoading = true
            statusMessage = null
            val bitmap = withContext(Dispatchers.IO) {
                ImageSaveUtils.downloadBitmapFromUrl(imageUrl)
            }
            if (bitmap != null) {
                imageBitmap = bitmap.asImageBitmap()
            } else {
                statusMessage = "Failed to load image."
            }
            isLoading = false
        }
    }

    fun saveImageToGallery(context: Context) {
        if (isSaving) return

        viewModelScope.launch {
            isSaving = true
            statusMessage = null
            try {
                val uri = withContext(Dispatchers.IO) {
                    ImageSaveUtils.saveImageToGalleryUsingMediaStore(
                        context = context,
                        imageUrl = imageUrl
                    )
                }
                statusMessage = "Saved to gallery: $uri"
            } catch (e: Exception) {
                statusMessage = "Save failed: ${e.message}"
            } finally {
                isSaving = false
            }
        }
    }

    fun saveImageToAppFolderAndScan(context: Context) {
        if (isSaving) return

        viewModelScope.launch {
            isSaving = true
            statusMessage = null
            try {
                val uri = withContext(Dispatchers.IO) {
                    ImageSaveUtils.saveImageToAppFolderAndScan(
                        context = context,
                        imageUrl = imageUrl
                    )
                }
                statusMessage = "Saved to app folder: $uri"
            } catch (e: Exception) {
                statusMessage = "Save to app folder failed: ${e.message}"
            } finally {
                isSaving = false
            }
        }
    }

    fun saveImageToGuessedPublicPath(context: Context) {
        if (isSaving) return

        viewModelScope.launch {
            isSaving = true
            statusMessage = null
            try {
                val uri = withContext(Dispatchers.IO) {
                    ImageSaveUtils.saveImageToGuessedPublicPicturesPath(
                        context = context,
                        imageUrl = imageUrl
                    )
                }
                statusMessage = "Saved to guessed public path: $uri"
            } catch (e: Exception) {
                statusMessage = "Save to guessed public path failed: ${e.message}"
            } finally {
                isSaving = false
            }
        }
    }



    companion object {
        const val DEFAULT_IMAGE_URL = "https://picsum.photos/600/400"
    }
}

