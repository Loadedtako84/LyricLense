package com.lyriclens

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

private data class LyricTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val syncedLyrics: String,
    val plainLyrics: String
)

private data class LyricLine(val timeMs: Long, val words: String)

private fun parseLrc(source: String): List<LyricLine> {
    val pattern = Regex("""\[(\d{2}):(\d{2})(?:\.(\d{2,3}))?\]\s*(.*)""")
    return source.lineSequence().mapNotNull { line ->
        val match = pattern.matchEntire(line.trim()) ?: return@mapNotNull null
        val minutes = match.groupValues[1].toLong()
        val seconds = match.groupValues[2].toLong()
        val fraction = match.groupValues[3]
        val fractionMs = when (fraction.length) {
            2 -> fraction.toLong() * 10L
            3 -> fraction.toLong()
            else -> 0L
        }
        LyricLine((minutes * 60L + seconds) * 1000L + fractionMs, match.groupValues[4])
    }.sortedBy { it.timeMs }
}

private fun searchLrclib(query: String): List<LyricTrack> {
    val encoded = URLEncoder.encode(query, "UTF-8")
    val connection = (URL("https://lrclib.net/api/search?q=$encoded").openConnection() as HttpURLConnection)
    connection.requestMethod = "GET"
    connection.connectTimeout = 10000
    connection.readTimeout = 12000
    connection.setRequestProperty("User-Agent", "LyricLens/0.2 (https://github.com/Loadedtako84/LyricLense)")
    try {
        val code = connection.responseCode
        if (code == 429) throw IllegalStateException("Lyrics service is busy. Wait a moment and try again.")
        if (code !in 200..299) throw IllegalStateException("Lyrics search failed (HTTP $code).")
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val array = JSONArray(body)
        return (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            LyricTrack(
                id = item.optLong("id"),
                title = item.optString("trackName", "Unknown title"),
                artist = item.optString("artistName", "Unknown artist"),
                album = item.optString("albumName", ""),
                durationSeconds = item.optInt("duration", 0),
                syncedLyrics = item.optString("syncedLyrics", ""),
                plainLyrics = item.optString("plainLyrics", "")
            )
        }
    } finally {
        connection.disconnect()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LyricLensLyricsScreen()
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun LyricLensLyricsScreen() {
    val context = LocalContext.current as ComponentActivity
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Search for a song to find its synced lyrics.") }
    val results = remember { mutableStateListOf<LyricTrack>() }
    var selected by remember { mutableStateOf<LyricTrack?>(null) }
    var locked by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var positionMs by remember { mutableStateOf(0L) }
    var startedAt by remember { mutableStateOf(0L) }
    val lines = remember(selected) { selected?.let { parseLrc(it.syncedLyrics) } ?: emptyList() }
    val currentIndex = lines.indexOfLast { it.timeMs <= positionMs }

    LaunchedEffect(playing, startedAt, selected) {
        while (playing && selected != null) {
            positionMs = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L)
            delay(120)
            if (selected?.durationSeconds?.let { it > 0 && positionMs >= it * 1000L } == true) {
                playing = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Text("LyricLens", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Find timestamped lyrics", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Song title") },
            singleLine = true,
            enabled = !locked
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = artist,
            onValueChange = { artist = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Artist (optional)") },
            singleLine = true,
            enabled = !locked
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val query = listOf(title.trim(), artist.trim()).filter { it.isNotEmpty() }.joinToString(" ")
                if (query.isBlank()) {
                    status = "Enter a song title first."
                } else {
                    searching = true
                    status = "Searching LRCLIB…"
                    results.clear()
                    thread {
                        try {
                            val found = searchLrclib(query)
                            context.runOnUiThread {
                                results.addAll(found)
                                searching = false
                                status = if (found.isEmpty()) "No matches found. Try a different spelling." else "Choose the correct song below. Synced lyrics are marked."
                            }
                        } catch (error: Exception) {
                            context.runOnUiThread {
                                searching = false
                                status = error.message ?: "Could not reach the lyrics service."
                            }
                        }
                    }
                }
            },
            enabled = !searching && !locked
        ) {
            Text(if (searching) "Searching…" else "Search lyrics")
        }
        Spacer(Modifier.height(8.dp))
        Text(status, style = MaterialTheme.typography.bodySmall)
        results.forEach { track ->
            val hasSync = track.syncedLyrics.isNotBlank() && parseLrc(track.syncedLyrics).isNotEmpty()
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clickable(enabled = !locked && hasSync) {
                    selected = track
                    playing = false
                    positionMs = 0L
                    status = "Selected. Tap Start to preview the timed lyrics."
                }
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(track.title, fontWeight = FontWeight.SemiBold)
                    Text(track.artist, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        if (hasSync) "Synced lyrics available · tap to select" else "No timestamped lyrics · cannot sync",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        selected?.let { track ->
            Spacer(Modifier.height(22.dp))
            Text("NOW SELECTED", style = MaterialTheme.typography.labelMedium)
            Text(track.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(track.artist, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            val currentLine = lines.getOrNull(currentIndex)?.words.orEmpty()
            val nextLine = lines.getOrNull(currentIndex + 1)?.words.orEmpty()
            Text(
                currentLine.ifBlank { "♪" },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (nextLine.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(nextLine, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Preview position: ${positionMs / 1000}s / ${track.durationSeconds}s",
                style = MaterialTheme.typography.bodySmall
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    if (playing) {
                        playing = false
                    } else {
                        startedAt = SystemClock.elapsedRealtime() - positionMs
                        playing = true
                    }
                }) { Text(if (playing) "Pause" else "Start preview") }
                Spacer(Modifier.padding(horizontal = 4.dp))
                Button(onClick = {
                    playing = false
                    positionMs = 0L
                }) { Text("Restart") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { locked = !locked }) {
                    Text(if (locked) "Unlock lyrics" else "Lock lyrics")
                }
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text(if (locked) "Song selection locked" else "Song can be changed")
            }
            Text(
                "This is a timing preview, not live music recognition. It starts at the beginning when you tap Start.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Lyrics provided by LRCLIB when available. This screen does not use the microphone or record audio.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
