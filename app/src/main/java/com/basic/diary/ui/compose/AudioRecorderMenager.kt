package com.basic.diary.ui.compose
import com.basic.diary.R

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.StopCircle // Ikona Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat


class AudioRecorderManager(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording(): File? {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "AUDIO_${timeStamp}.mp3"
        val storageDir = context.filesDir
        outputFile = File(storageDir, fileName)

        // Inicjalizacja MediaRecorder
        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        mediaRecorder?.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(outputFile?.absolutePath)

            try {
                prepare()
                start()
                Log.d("AudioRecorderManager", "Nagrywanie rozpoczęte: ${outputFile?.absolutePath}")
                return outputFile
            } catch (e: IOException) {
                Log.e("AudioRecorderManager", "Błąd prepare() MediaRecorder: ${e.message}")
                releaseRecorder() // Zwolnij zasoby w przypadku błędu
                return null
            } catch (e: IllegalStateException) {
                Log.e("AudioRecorderManager", "Błąd start() MediaRecorder: ${e.message}")
                releaseRecorder()
                return null
            }
        }
        return null
    }

    fun stopRecording(): Uri? {
        mediaRecorder?.apply {
            try {
                stop()
                Log.d("AudioRecorderManager", "Nagrywanie zatrzymane.")
            } catch (e: IllegalStateException) {
                Log.e("AudioRecorderManager", "Błąd stop() MediaRecorder: ${e.message}")
            } finally {
                releaseRecorder()
            }
        }
        val uri = outputFile?.let { Uri.fromFile(it) }
        outputFile = null
        return uri
    }

    private fun releaseRecorder() {
        mediaRecorder?.apply {
            reset()
            release()
        }
        mediaRecorder = null
        Log.d("AudioRecorderManager", "MediaRecorder zwolniony.")
    }

    fun cancelRecording() {
        releaseRecorder()
        outputFile?.delete()
        outputFile = null
        Log.d("AudioRecorderManager", "Nagrywanie anulowane.")
    }
}