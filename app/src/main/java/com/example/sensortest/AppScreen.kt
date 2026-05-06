package com.example.sensortest

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import java.io.File

@Composable
fun AppScreen(viewModel: AppViewModel) {
    val context = LocalContext.current

    var tempUri by remember { mutableStateOf<Uri?>(null) }
    var hasPermission by remember { mutableStateOf(false) }

    val launcherCamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempUri != null) {
            viewModel.setPhoto(tempUri!!)
            if (hasPermission) {
                LocationService.getCurrentLocation(
                    context,
                    onSuccess = { lat, lon ->
                        viewModel.setLocation("Lat: $lat, Lon: $lon")
                    },
                    onError = {
                        viewModel.setLocation(it)
                    }
                )
            }
        }
    }

    val launcherLocalization = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = stringResource(R.string.capture_label),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val uri = createImageUri(context)
                tempUri = uri

                launcherLocalization.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                launcherCamera.launch(uri)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(stringResource(R.string.open_label))
        }

        Spacer(modifier = Modifier.height(24.dp))

        viewModel.photoUri?.let { uri ->

            Text(
                text = stringResource(R.string.success_label),
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = rememberAsyncImagePainter(uri),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        2.dp,
                        MaterialTheme.colorScheme.primary,
                        RoundedCornerShape(16.dp)
                    )
            )

            viewModel.locationText?.let { location ->

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = location,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        } ?: run {
            Text(
                text = stringResource(R.string.no_photo_label),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

fun createImageUri(context: Context): Uri {

    val file = File(
        context.cacheDir,
        "photo_${System.currentTimeMillis()}.jpg"
    )

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )
}