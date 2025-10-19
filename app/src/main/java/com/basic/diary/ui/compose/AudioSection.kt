package com.basic.diary.ui.compose

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PauseCircleFilled
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.basic.diary.R
import androidx.core.net.toUri
import java.io.IOException

@Composable
fun AudioSection(
    audioUriString: String?,
    onAudioUriChanged: (String?) -> Unit
) {
    val context = LocalContext.current
    val audioRecorderManager = remember { AudioRecorderManager(context) }

    var isRecording by remember { mutableStateOf(false) }
    var hasRecordAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val requestRecordAudioPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission())
        { isGranted ->
            hasRecordAudioPermission = isGranted
            if (isGranted) {
                Toast.makeText(context, "Przyznano uprawnienie do nagrywania.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Odmówiono uprawnienia do nagrywania.", Toast.LENGTH_LONG).show()
            }
        }

    DisposableEffect(Unit) {
        onDispose {
            if (isRecording) {
                audioRecorderManager.cancelRecording()
            }
        }
    }


    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.audio), style = MaterialTheme.typography.bodyLarge)
            Row {

                IconButton(onClick = {
                    if (isRecording) {
                        val recordedUri = audioRecorderManager.stopRecording()
                        isRecording = false
                        recordedUri?.let { onAudioUriChanged(it.toString()) }
                    } else {
                        if (hasRecordAudioPermission) {
                            val outputFile = audioRecorderManager.startRecording()
                            if (outputFile != null) {
                                isRecording = true
                                onAudioUriChanged(null)
                            } else {
                                Toast.makeText(context, "Nie udało się rozpocząć nagrywania.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            requestRecordAudioPermission.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                }) {
                    Icon(
                        imageVector = if (isRecording) Icons.Filled.StopCircle else Icons.Filled.Mic,
                        contentDescription = if (isRecording) "Zatrzymaj nagrywanie" else "Rozpocznij nagrywanie",
                        tint = if (isRecording) MaterialTheme.colorScheme.error else LocalContentColor.current
                    )
                }
            }
        }

        audioUriString?.let { uriStr ->
            val uri = uriStr.toUri()
            val displayName = uri.lastPathSegment
            Text("Audio: $displayName")
            AudioPlayer(audioUriString)
        }
    }
}
