package com.lyriclens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LyricLensSetupScreen()
                }
            }
        }
    }
}

@Composable
private fun LyricLensSetupScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("LyricLens", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(12.dp))
        Text("Android companion app")
        Spacer(Modifier.height(24.dp))
        Text("Setup in progress")
        Spacer(Modifier.height(8.dp))
        Text(
            "Glasses connection, short audio capture, free song matching, and timed lyrics are not connected yet.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = {}, enabled = false) {
            Text("Listen — coming soon")
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Privacy: microphone access is not requested by this starter screen. No audio is recorded or stored.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
