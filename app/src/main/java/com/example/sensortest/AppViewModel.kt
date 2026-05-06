package com.example.sensortest

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class AppViewModel : ViewModel() {
    var photoUri by mutableStateOf<Uri?>(null)
        private set

    var locationText by mutableStateOf<String?>(null)
        private set

    fun setLocation(location: String) {
        locationText = location
    }

    fun setPhoto(uri: Uri) {
        photoUri = uri
    }
}