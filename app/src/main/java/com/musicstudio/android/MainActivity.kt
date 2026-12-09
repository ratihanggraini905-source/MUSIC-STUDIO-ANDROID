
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
import androidx.media3.common.AudioAttributes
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
        setContent { MusicStudioApp() }
    }
}

@Composable
fun MusicStudioApp() {
    val context = LocalContext.current

    var mainUri by remember { mutableStateOf<Uri?>(null) }
    var bgUri by remember { mutableStateOf<Uri?>(null) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }

    var mainVolume by remember { mutableFloatStateOf(1f) }
    var bgVolume by remember { mutableFloatStateOf(0.5f) }

    var mainMuted by remember { mutableStateOf(false) }
    var bgMuted by remember { mutableStateOf(false) }

    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    val mainPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(AudioAttributes.DEFAULT, false)
        }
    }

    val bgPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(AudioAttributes.DEFAULT, false)
        }
    }

    DisposableEffect(mainPlayer, bgPlayer) {
        onDispose {
            mainPlayer.release()
            bgPlayer.release()
        }
    }

    LaunchedEffect(mainUri) {
        mainUri?.let {
            mainPlayer.stop()
            mainPlayer.setMediaItem(MediaItem.fromUri(it))
            mainPlayer.prepare()
            mainPlayer.volume = if (mainMuted) 0f else mainVolume
            position = 0L
            playing = false
        }
    }

    LaunchedEffect(bgUri) {
        bgUri?.let {
            bgPlayer.stop()
            bgPlayer.setMediaItem(MediaItem.fromUri(it))
            bgPlayer.prepare()
            bgPlayer.volume = if (bgMuted) 0f else bgVolume
        }
    }

    LaunchedEffect(mainVolume, mainMuted) {
        mainPlayer.volume = if (mainMuted) 0f else mainVolume
    }

    LaunchedEffect(bgVolume, bgMuted) {
        bgPlayer.volume = if (bgMuted) 0f else bgVolume
    }

    LaunchedEffect(mainPlayer) {
        while (true) {
            position = mainPlayer.currentPosition.coerceAtLeast(0L)

            val d = mainPlayer.duration
            duration = if (d == C.TIME_UNSET) 0L
            else d.coerceAtLeast(0L)

            if (playing && !mainPlayer.isPlaying &&
                mainPlayer.playbackState == 4
            ) {
                playing = false
                bgPlayer.pause()
            }

            delay(300)
        }
    }

    val mainPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { mainUri = it }

    val bgPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { bgUri = it }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { videoUri = it }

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
                "MUSIC STUDIO",
                color = Color.White,
                fontSize = 25.sp
            )

            Text(
                "Audio & Video Production",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(25.dp))

            StudioPanel("MEDIA IMPORT") {
                Button(
                    onClick = { mainPicker.launch("audio/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("IMPORT MAIN AUDIO")
                }

                FileName(mainUri)

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = { bgPicker.launch("audio/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("IMPORT BACKGROUND AUDIO")
                }

                FileName(bgUri)

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = { videoPicker.launch("video/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("IMPORT VIDEO")
                }

                FileName(videoUri)
            }

            Spacer(Modifier.height(20.dp))

            StudioPanel("AUDIO MIXER") {
                Text(
                    "MAIN AUDIO",
                    color = Accent
                )

                Text(
                    mainUri?.lastPathSegment ?: "Belum ada audio utama",
                    color = Color.LightGray
                )

                VolumeControl(
                    label = "Main volume",
                    volume = mainVolume,
                    onVolumeChange = { mainVolume = it },
                    muted = mainMuted,
                    onMuteChange = { mainMuted = it }
                )

                HorizontalDivider(color = Color.DarkGray)

                Spacer(Modifier.height(15.dp))

                Text(
                    "BACKGROUND MUSIC",
                    color = Accent
                )

                Text(
                    bgUri?.lastPathSegment ?: "Belum ada background audio",
                    color = Color.LightGray
                )

                VolumeControl(
                    label = "Background volume",
                    volume = bgVolume,
                    onVolumeChange = { bgVolume = it },
                    muted = bgMuted,
                    onMuteChange = { bgMuted = it }
                )

                HorizontalDivider(color = Color.DarkGray)

                Spacer(Modifier.height(15.dp))

                Text(
                    "PLAYBACK POSITION",
                    color = Color.White
                )

                Slider(
                    value = position.toFloat().coerceIn(
                        0f,
                        duration.coerceAtLeast(1L).toFloat()
                    ),
                    onValueChange = {
                        position = it.toLong()
                    },
                    onValueChangeFinished = {
                        mainPlayer.seekTo(position)
                        bgPlayer.seekTo(position)
                    },
                    valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                    enabled = mainUri != null && duration > 0L
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatTime(position), color = Color.LightGray)
                    Text(formatTime(duration), color = Color.LightGray)
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (playing) {
                            mainPlayer.pause()
                            bgPlayer.pause()
                            playing = false
                        } else if (mainUri != null) {
                            mainPlayer.play()
                            if (bgUri != null) {
                                bgPlayer.seekTo(mainPlayer.currentPosition)
                                bgPlayer.play()
                            }
                            playing = true
                        }
                    },
                    enabled = mainUri != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (playing) "PAUSE ALL" else "PLAY ALL")
                }

                OutlinedButton(
                    onClick = {
                        mainPlayer.seekTo(0)
                        bgPlayer.seekTo(0)
                        position = 0L
                        mainPlayer.pause()
                        bgPlayer.pause()
                        playing = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("STOP / RESET")
                }
            }

            Spacer(Modifier.height(20.dp))

            StudioPanel("MASTERING") {
                Text(
                    "Equalizer, compressor, limiter, dan mastering akan ditambahkan pada tahap berikutnya.",
                    color = Color.LightGray
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "MUSIC STUDIO • VERSION 1.2",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun VolumeControl(
    label: String,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    muted: Boolean,
    onMuteChange: (Boolean) -> Unit
) {
    Spacer(Modifier.height(10.dp))

    Text(
        "$label: ${(volume * 100).toInt()}%",
        color = Color.White
    )

    Slider(
        value = volume,
        onValueChange = onVolumeChange,
        valueRange = 0f..1f
    )

    OutlinedButton(
        onClick = { onMuteChange(!muted) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (muted) "UNMUTE" else "MUTE")
    }
}

@Composable
fun FileName(uri: Uri?) {
    Text(
        uri?.lastPathSegment ?: "Belum ada file dipilih",
        color = Color.LightGray,
        fontSize = 12.sp
    )
}

fun formatTime(milliseconds: Long): String {
    val seconds = milliseconds / 1000
    return "%02d:%02d".format(seconds / 60, seconds % 60)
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
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Accent, fontSize = 16.sp)
            Spacer(Modifier.height(15.dp))
            content()
        }
    }
}
