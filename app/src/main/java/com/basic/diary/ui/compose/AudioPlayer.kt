package com.basic.diary.ui.compose

import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PauseCircleFilled
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import java.io.IOException

@Composable
fun AudioPlayer(audioUriString: String?) {
    val context = LocalContext.current


    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isPrepared by remember { mutableStateOf(false) }



    DisposableEffect(audioUriString) {
        if (audioUriString == null) {
            mediaPlayer?.release()
            mediaPlayer = null
            isPlaying = false
            isPrepared = false
            onDispose {}
        } else {
            mediaPlayer?.release()

            val newPlayer = MediaPlayer()
            var setupSuccessful = false
            try {
                newPlayer.setDataSource(context, Uri.parse(audioUriString))
                newPlayer.setOnPreparedListener { mp ->
                    Log.d("AudioPlayer", "MediaPlayer przygotowany dla: $audioUriString")
                    isPrepared = true
                }
                newPlayer.setOnCompletionListener {
                    Log.d("AudioPlayer", "Odtwarzanie zakończone dla: $audioUriString")
                    isPlaying = false
                    isPrepared = true
                }
                newPlayer.setOnErrorListener { mp, what, extra ->
                    Log.e("AudioPlayer", "Błąd MediaPlayer (what:$what, extra:$extra) dla: $audioUriString")
                    Toast.makeText(context, "Błąd odtwarzacza audio.", Toast.LENGTH_SHORT).show()
                    isPlaying = false
                    isPrepared = false
                    mp.release()
                    mediaPlayer = null
                    true
                }
                newPlayer.prepareAsync()
                mediaPlayer = newPlayer
                setupSuccessful = true
                Log.d("AudioPlayer", "Rozpoczęto przygotowanie MediaPlayer dla: $audioUriString")
            } catch (e: IOException) {
                Log.e("AudioPlayer", "IOException podczas ustawiania dataSource: ${e.message}")
                Toast.makeText(context, "Błąd ładowania pliku audio.", Toast.LENGTH_SHORT).show()
                newPlayer.release()
            } catch (e: IllegalStateException) {
                Log.e("AudioPlayer", "IllegalStateException podczas konfiguracji MediaPlayer: ${e.message}")
                Toast.makeText(context, "Błąd konfiguracji odtwarzacza.", Toast.LENGTH_SHORT).show()
                newPlayer.release()
            } catch (e: SecurityException) {
                Log.e("AudioPlayer", "SecurityException, brak uprawnień do odczytu URI?: ${e.message}")
                Toast.makeText(context, "Brak uprawnień do odczytu pliku audio.", Toast.LENGTH_LONG).show()
                newPlayer.release()
            } finally {
                if (!setupSuccessful) {
                    mediaPlayer = null
                    isPrepared = false
                    isPlaying = false
                }
            }
        }

        onDispose {
            Log.d("AudioPlayer", "Zwalnianie MediaPlayer dla (onDispose): $audioUriString")
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            isPlaying = false
            isPrepared = false
        }
    }

    Column {

        if (audioUriString != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        mediaPlayer?.let { player ->
                            if (!isPrepared) {
                                Toast.makeText(context, "Odtwarzacz nie jest gotowy.", Toast.LENGTH_SHORT).show()
                                return@IconButton
                            }
                            if (player.isPlaying) {
                                player.pause()
                                isPlaying = false
                                Log.d("AudioPlayer", "Pauza")
                            } else {
                                try {
                                    player.start()
                                    isPlaying = true
                                    Log.d("AudioPlayer", "Odtwarzanie")
                                } catch (e: IllegalStateException) {
                                    Log.e("AudioPlayer", "Błąd przy próbie start(): ${e.message}")
                                    Toast.makeText(context, "Błąd odtwarzania, spróbuj ponownie.", Toast.LENGTH_SHORT).show()

                                    isPrepared = false
                                    isPlaying = false
                                }
                            }
                        } ?: run {
                            Toast.makeText(context, "Odtwarzacz nie został zainicjowany.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = mediaPlayer != null && isPrepared
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.PauseCircleFilled else Icons.Filled.PlayCircleFilled,
                        contentDescription = if (isPlaying) "Pauza" else "Odtwórz"
                    )
                }
            }
        }
    }
}