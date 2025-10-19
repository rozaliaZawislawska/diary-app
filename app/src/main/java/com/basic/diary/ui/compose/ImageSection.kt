package com.basic.diary.ui.compose

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.basic.diary.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID


@Composable
fun ImageSection(onImageUriChanged: (String?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { sourceUri ->
            scope.launch {
                val copiedUri = copyImageToInternalStorage(context, sourceUri)
                if (copiedUri != null) {
                    onImageUriChanged(copiedUri.toString())
                } else {
                    Toast.makeText(context, "Nie udało się zapisać obrazka lokalnie.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Text(stringResource(R.string.image), style = MaterialTheme.typography.bodyLarge)
    IconButton(onClick = { imagePickerLauncher.launch("image/*") }) {
        Icon(Icons.Filled.AddAPhoto, contentDescription = "Dodaj obrazek")
    }
}

suspend fun copyImageToInternalStorage(context: Context, sourceUri: Uri): Uri? {
    return withContext(Dispatchers.IO) {
        var inputStream: InputStream? = null
        var outputStream: FileOutputStream? = null
        try {
            inputStream = context.contentResolver.openInputStream(sourceUri)
            if (inputStream == null) {
                Log.e("CopyImage", "Nie można otworzyć strumienia wejściowego dla URI: $sourceUri")
                return@withContext null
            }

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "IMG_${timeStamp}_${UUID.randomUUID()}.jpg"
            val destinationFile =
                File(context.filesDir, fileName)

            outputStream = FileOutputStream(destinationFile)

            // Kopiowanie danych
            val buffer = ByteArray(1024)
            var length: Int
            while (inputStream.read(buffer).also { length = it } > 0) {
                outputStream.write(buffer, 0, length)
            }
            outputStream.flush()

            Log.d("CopyImage", "Obrazek skopiowany do: ${destinationFile.absolutePath}")
            Uri.fromFile(destinationFile)
        } catch (e: IOException) {
            Log.e("CopyImage", "Błąd podczas kopiowania obrazka: ${e.message}", e)
            null
        } finally {
            try {
                inputStream?.close()
                outputStream?.close()
            } catch (e: IOException) {
                Log.e("CopyImage", "Błąd podczas zamykania strumieni: ${e.message}", e)
            }
        }
    }
}