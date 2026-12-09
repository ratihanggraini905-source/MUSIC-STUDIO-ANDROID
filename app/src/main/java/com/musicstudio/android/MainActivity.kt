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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var audioUri by remember { mutableStateOf<Uri?>(null) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }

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

            Spacer(modifier = Modifier.height(30.dp))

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

                Spacer(modifier = Modifier.height(12.dp))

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

            Spacer(modifier = Modifier.height(20.dp))

            StudioPanel(title = "AUDIO MIXER") {
                Text(
                    text = "Mixer akan dikembangkan pada tahap berikutnya.",
                    color = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            StudioPanel(title = "MASTERING") {
                Text(
                    text = "Equalizer dan mastering akan dikembangkan setelah audio engine tersedia.",
                    color = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "MUSIC STUDIO • VERSION 1.0",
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
        Column(
            modifier = Modifier.padding(16.dp),
            content = {
                Text(
                    text = title,
                    color = Accent,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                content()
            }
        )
    }
}
