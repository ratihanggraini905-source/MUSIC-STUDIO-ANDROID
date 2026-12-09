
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
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

private val Background = Color(0xFF0B0D18)
private val Panel = Color(0xFF171B2C)
private val Accent = Color(0xFF9B7BFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuranStudioApp() }
    }
}

@Composable
fun QuranStudioApp() {
    val context = LocalContext.current

    val trackUris = remember {
        mutableStateListOf<Uri?>(null, null, null, null)
    }

    val volumes = remember {
        mutableStateListOf(1f, 0.7f, 0.5f, 0.5f)
    }

    val muted = remember {
        mutableStateListOf(false, false, false, false)
    }

    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingTrack by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    val players = remember {
        List(4) {
            ExoPlayer.Builder(context).build().apply {
                setAudioAttributes(AudioAttributes.DEFAULT, false)
            }
        }
    }

    DisposableEffect(players) {
        onDispose {
            players.forEach { it.release() }
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            trackUris[pendingTrack] = it
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { videoUri = it }

    LaunchedEffect(
        trackUris[0],
        trackUris[1],
        trackUris[2],
        trackUris[3]
    ) {
        players.forEachIndexed { index, player ->
            val uri = trackUris[index]
            player.stop()

            if (uri != null) {
                player.setMediaItem(MediaItem.fromUri(uri))
                player.prepare()
                player.volume =
                    if (muted[index]) 0f else volumes[index]
            }
        }

        players.forEach { it.pause() }
        playing = false
        position = 0L
    }

    repeat(4) { index ->
        LaunchedEffect(volumes[index], muted[index]) {
            players[index].volume =
                if (muted[index]) 0f else volumes[index]
        }
    }

    LaunchedEffect(players) {
        while (true) {
            val mainPlayer = players[0]

            position = mainPlayer.currentPosition.coerceAtLeast(0L)

            val currentDuration = mainPlayer.duration
            duration = if (currentDuration == C.TIME_UNSET) {
                0L
            } else {
                currentDuration.coerceAtLeast(0L)
            }

            if (
                playing &&
                mainPlayer.playbackState == Player.STATE_ENDED
            ) {
                players.forEach { it.pause() }
                playing = false
            }

            delay(300)
        }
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
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "QUR'AN STUDIO",
                color = Color.White,
                fontSize = 25.sp
            )

            Text(
                "MUROTTAL AUTO AYAT • AUDIO MIXER",
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(22.dp))

            StudioPanel("MUROTTAL AUTO AYAT") {
                Text(
                    "Pusat pengenalan bacaan dan sinkronisasi ayat Al-Qur'an.",
                    color = Color.LightGray
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    "Mesin pengenalan surah dan ayat akan dikembangkan pada tahap berikutnya.",
                    color = Color.White
                )

                Text(
                    "Belum ada pengenalan ayat otomatis pada versi ini.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            StudioPanel("MEDIA IMPORT") {
                repeat(4) { index ->
                    Button(
                        onClick = {
                            pendingTrack = index
                            audioPicker.launch("audio/*")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("IMPORT AUDIO TRACK ${index + 1}")
                    }

                    Text(
                        trackUris[index]?.lastPathSegment
                            ?: "Belum ada audio dipilih",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(10.dp))
                }

                OutlinedButton(
                    onClick = {
                        videoPicker.launch("video/*")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("IMPORT VIDEO")
                }

                Text(
                    videoUri?.lastPathSegment
                        ?: "Belum ada video dipilih",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            StudioPanel("AUDIO MIXER • 4 TRACKS") {
                repeat(4) { index ->
                    Text(
                        "TRACK ${index + 1}",
                        color = Accent,
                        fontSize = 16.sp
                    )

                    Text(
                        when (index) {
                            0 -> "MUROTTAL UTAMA"
                            1 -> "BACKGROUND AUDIO"
                            2 -> "AUDIO TAMBAHAN"
                            else -> "SOUND EFFECT"
                        },
                        color = Color.White
                    )

                    Text(
                        trackUris[index]?.lastPathSegment
                            ?: "Audio belum dipilih",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )

                    Text(
                        "Volume ${(volumes[index] * 100).toInt()}%",
                        color = Color.White
                    )

                    Slider(
                        value = volumes[index],
                        onValueChange = {
                            volumes[index] = it
                        },
                        valueRange = 0f..1f,
                        enabled = trackUris[index] != null
                    )

                    OutlinedButton(
                        onClick = {
                            muted[index] = !muted[index]
                        },
                        enabled = trackUris[index] != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (muted[index]) "UNMUTE TRACK ${index + 1}"
                            else "MUTE TRACK ${index + 1}"
                        )
                    }

                    if (index < 3) {
                        HorizontalDivider(
                            color = Color.DarkGray,
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            StudioPanel("PLAYBACK CONTROL") {
                Text(
                    "TRACK 1 menjadi acuan posisi dan sinkronisasi.",
                    color = Color.LightGray,
                    fontSize = 12.sp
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
                        players.forEachIndexed { index, player ->
                            if (trackUris[index] != null) {
                                player.seekTo(position)
                            }
                        }
                    },
                    valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                    enabled = trackUris[0] != null && duration > 0L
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
                            players.forEach { it.pause() }
                            playing = false
                        } else {
                            val mainPosition = players[0].currentPosition

                            players.forEachIndexed { index, player ->
                                if (trackUris[index] != null) {
                                    if (index > 0) {
                                        player.seekTo(mainPosition)
                                    }
                                    player.play()
                                }
                            }

                            playing = true
                        }
                    },
                    enabled = trackUris[0] != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (playing) "PAUSE ALL" else "PLAY ALL")
                }

                OutlinedButton(
                    onClick = {
                        players.forEach {
                            it.pause()
                            it.seekTo(0L)
                        }

                        position = 0L
                        playing = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("STOP / RESET")
                }
            }

            Spacer(Modifier.height(18.dp))

            StudioPanel("MASTERING") {
                Text(
                    "Equalizer, compressor, limiter, noise reduction, dan mastering akan dikembangkan pada tahap berikutnya.",
                    color = Color.LightGray
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "QUR'AN STUDIO • HYBRID EDITION",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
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
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

fun formatTime(milliseconds: Long): String {
    val seconds = milliseconds / 1000
    return "%02d:%02d".format(seconds / 60, seconds % 60)
}
