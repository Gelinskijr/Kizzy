package com.my.purplevision.feature_console_rpc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.my.purplevision.domain.use_case.upload_galleryImage.UploadGalleryImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import javax.inject.Inject

@HiltViewModel
class StudioViewModel @Inject constructor(
    private val uploadImage: UploadGalleryImageUseCase
) : ViewModel() {

    fun upload(
        file: File,
        callback: (String?) -> Unit
    ) {
        viewModelScope.launch {
            val result = withTimeoutOrNull(60000L) {
                withContext(Dispatchers.IO) {
                    uploadImage(file)
                }
            }

            callback(
                result?.removePrefix("mp:")
                    ?.takeIf { it.isNotBlank() }
            )
        }
    }
}
