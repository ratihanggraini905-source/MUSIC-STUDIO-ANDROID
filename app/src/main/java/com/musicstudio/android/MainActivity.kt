
package com.musicstudio.android

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

private val Background = Color(0xFF0B0D18)
private val Panel = Color(0xFF171B2C)
private val Accent = Color(0xFF9B7BFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusicStudioApp()
        }
    }
}

@Composable
fun MusicStudioApp() {
    val context = LocalContext.current

    var audioUri by remember { mutableStateOf<Uri?>(null) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var volume by remember { mutableFloatStateOf(1f) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    val player = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(player) {
        onDispose {
            player.release()
        }
    }

    LaunchedEffect(audioUri) {
        audioUri?.let { uri ->
            player.stop()
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.volume = volume
            currentPosition = 0L
            duration = 0L
        }
    }

    LaunchedEffect(player) {
        while (true) {
            currentPosition = player.currentPosition.coerceAtLeast(0L)

            val playerDuration = player.duration
            duration = if (playerDuration != C.TIME_UNSET) {
                playerDuration.coerceAtLeast(0L)
            } else {
                0L
            }

            delay(500)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        audioUri = uri
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        videoUri = uri
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Background,
            surface = Panel
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "MUSIC STUDIO",
                color = Color.White,
                fontSize = 25.sp
            )

            Text(
                text = "Audio & Video Production",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(25.dp))

            StudioPanel(title = "MEDIA IMPORT") {
                Button(
                    onClick = { audioPicker.launch("audio/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("IMPORT AUDIO")
                }

                Text(
                    text = audioUri?.lastPathSegment
                        ?: "Belum ada audio dipilih",
                    color = Color.LightGray
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { videoPicker.launch("video/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("IMPORT VIDEO")
                }

                Text(
                    text = videoUri?.lastPathSegment
                        ?: "Belum ada video dipilih",
                    color = Color.LightGray
                )
            }

            Spacer(Modifier.height(20.dp))

            StudioPanel(title = "AUDIO PLAYER") {
                Text(
                    text = if (audioUri != null) {
                        "Audio siap diputar"
                    } else {
                        "Import audio terlebih dahulu"
                    },
                    color = Color.White
                )

                Spacer(Modifier.height(12.dp))

                Slider(
                    value = currentPosition.toFloat()
                        .coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
                    onValueChange = {
                        currentPosition = it.toLong()
                    },
                    onValueChangeFinished = {
                        player.seekTo(currentPosition)
                    },
                    valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                    enabled = audioUri != null && duration > 0L
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        formatTime(currentPosition),
                        color = Color.LightGray
                    )
                    Text(
                        formatTime(duration),
                        color = Color.LightGray
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (player.isPlaying) {
                            player.pause()
                        } else {
                            player.play()
                        }
                    },
                    enabled = audioUri != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (player.isPlaying) "PAUSE" else "PLAY"
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "VOLUME ${(volume * 100).toInt()}%",
                    color = Color.White
                )

                Slider(
                    value = volume,
                    onValueChange = {
                        volume = it
                        player.volume = it
                    },
                    valueRange = 0f..1f
                )
            }

            Spacer(Modifier.height(20.dp))

            StudioPanel(title = "AUDIO MIXER") {
                Text(
                    "Mixer akan dikembangkan setelah Audio Player berhasil diuji.",
                    color = Color.LightGray
                )
            }

            Spacer(Modifier.height(20.dp))

            StudioPanel(title = "MASTERING") {
                Text(
                    "Equalizer dan mastering akan dikembangkan pada tahap berikutnya.",
                    color = Color.LightGray
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "MUSIC STUDIO • VERSION 1.1",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
}

fun formatTime(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
fun StudioPanel(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = {
                Text(
                    text = title,
                    color = Accent,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(15.dp))
                content()
            }
        )
    }
}
