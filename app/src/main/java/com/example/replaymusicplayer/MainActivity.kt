package com.example.replaymusicplayer

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.replaymusicplayer.ui.skins.*
import kotlin.math.cos
import kotlin.math.sin

val PlaylistColors = mapOf(
    "Red" to Color.Red,
    "Orange" to Color(0xFFFFA500),
    "Yellow" to Color.Yellow,
    "Green" to Color.Green,
    "Blue" to Color.Blue,
    "Purple" to Color(0xFF800080),
    "Pink" to Color(0xFFFFC0CB),
    "Black" to Color.Black,
    "White" to Color.White,
    "Gold" to Color(0xFFFFD700),
    "Silver" to Color(0xFFC0C0C0)
)

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        requestPermissionLauncher.launch(permissions.toTypedArray())

        setContent {
            val viewModel: RePlayViewModel = viewModel()
            MainScreen(viewModel)
        }
    }
}

@Composable
fun MainScreen(viewModel: RePlayViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            Box(modifier = Modifier.weight(1f)) {
                when (currentScreen) {
                    RePlayScreen.PLAYER -> PlayerScreen(viewModel)
                    RePlayScreen.LIBRARY -> LibraryScreen(viewModel)
                    RePlayScreen.PLAYLISTS -> PlaylistScreen(viewModel)
                    RePlayScreen.PLAYLIST_DETAIL -> PlaylistDetailScreen(viewModel)
                }
            }
            
            NavigationBar(
                containerColor = Color.Black,
                contentColor = Color.White
            ) {
                NavigationBarItem(
                    selected = currentScreen == RePlayScreen.PLAYER,
                    onClick = { viewModel.setScreen(RePlayScreen.PLAYER) },
                    icon = { Icon(Icons.Default.PlayArrow, null) },
                    label = { Text("Player") }
                )
                NavigationBarItem(
                    selected = currentScreen == RePlayScreen.LIBRARY,
                    onClick = { viewModel.setScreen(RePlayScreen.LIBRARY) },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, null) },
                    label = { Text("Library") }
                )
                NavigationBarItem(
                    selected = currentScreen == RePlayScreen.PLAYLISTS || currentScreen == RePlayScreen.PLAYLIST_DETAIL,
                    onClick = { viewModel.setScreen(RePlayScreen.PLAYLISTS) },
                    icon = { Icon(Icons.Default.Favorite, null) },
                    label = { Text("Playlists") }
                )
            }
        }
    }
}

@Composable
fun PlayerScreen(viewModel: RePlayViewModel) {
    val currentSkin by viewModel.currentSkin.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentSkin,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "skin_transition"
        ) { skin ->
            when (skin) {
                RePlaySkin.BOOMBOX -> BoomboxSkin(viewModel)
                RePlaySkin.WALKMAN -> WalkmanSkin(viewModel)
                RePlaySkin.CD_PLAYER -> CDPlayerSkin(viewModel)
                RePlaySkin.JUKEBOX -> JukeboxSkin(viewModel)
                RePlaySkin.VISUALIZER -> AudioVisualizer(viewModel)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            var expanded by remember { mutableStateOf(false) }
            IconButton(
                onClick = { expanded = true },
                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Default.Settings, null, tint = Color.White)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                RePlaySkin.values().forEach { skin ->
                    DropdownMenuItem(
                        text = { Text(skin.name.replace("_", " ")) },
                        onClick = {
                            viewModel.setSkin(skin)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(viewModel: RePlayViewModel) {
    val trackList by viewModel.trackList.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    var selectedTrack by remember { mutableStateOf<RePlayTrack?>(null) }
    
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Music Library", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { viewModel.loadMusic() }) {
                Icon(Icons.Default.Refresh, null, tint = Color.White)
            }
        }
        
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(trackList) { track ->
                TrackItem(
                    track = track,
                    onPlay = { viewModel.playTrack(track) },
                    trailingContent = {
                        IconButton(onClick = { selectedTrack = track }) {
                            Icon(Icons.Default.Add, null, tint = Color.White)
                        }
                    }
                )
            }
        }
    }

    if (selectedTrack != null) {
        AlertDialog(
            onDismissRequest = { selectedTrack = null },
            title = { Text("Add to Playlist") },
            text = {
                if (playlists.isEmpty()) {
                    Text("No playlists found. Create one first!")
                } else {
                    LazyColumn {
                        items(playlists) { playlist ->
                            Text(
                                playlist.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.addTrackToPlaylist(playlist, selectedTrack!!)
                                        selectedTrack = null
                                    }
                                    .padding(16.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTrack = null }) { Text("Close") }
            }
        )
    }
}

@Composable
fun TrackItem(
    track: RePlayTrack,
    onPlay: () -> Unit,
    trailingContent: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = track.artworkUri,
            contentDescription = null,
            modifier = Modifier.size(50.dp).clip(RoundedCornerShape(4.dp)).background(Color.DarkGray),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(track.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(track.artist, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
        }
        trailingContent()
    }
}

@Composable
fun GenreLogo(genre: String, playlistName: String = "", modifier: Modifier = Modifier) {
    val isCustom = genre.startsWith("Custom:")
    val colorName = if (isCustom) genre.substringAfter("Custom:") else ""
    val bgColor = if (isCustom) PlaylistColors[colorName] ?: Color.Black else Color.Black

    Box(
        modifier = modifier
            .size(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(2.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (isCustom) {
            Text(
                text = playlistName.take(1).uppercase(),
                color = if (colorName == "White" || colorName == "Yellow" || colorName == "Silver") Color.Black else Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            when (genre) {
                "50s" -> Logo50s()
                "60s" -> Logo60s()
                "70s" -> Logo70s()
                "80s" -> Logo80s()
                "90s" -> Logo90s()
                "2000s" -> Logo2000s()
                "Pop" -> LogoPop()
                "Rock" -> LogoRock()
                "Classical" -> LogoClassical()
                "Country" -> LogoCountry()
                "Rap" -> LogoRap()
                "Hip Hop" -> LogoHipHop()
                "Techno" -> LogoTechno()
                "Blues" -> LogoBlues()
                "Gospel" -> LogoGospel()
                "J-Pop" -> LogoJPop()
                "R&B" -> LogoRnB()
                else -> {
                    Text(
                        text = genre.take(3).uppercase(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun Logo50s() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFFE91E63))
            // Retro Jukebox outline
            val path = Path().apply {
                moveTo(size.width * 0.2f, size.height)
                lineTo(size.width * 0.2f, size.height * 0.4f)
                arcTo(androidx.compose.ui.geometry.Rect(size.width * 0.2f, size.height * 0.1f, size.width * 0.8f, size.height * 0.7f), 180f, 180f, false)
                lineTo(size.width * 0.8f, size.height)
                close()
            }
            drawPath(path, Color.White.copy(alpha = 0.2f))
        }
        Text("'50s", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)
    }
}

@Composable
fun Logo60s() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.radialGradient(listOf(Color(0xFF8BC34A), Color(0xFF4CAF50))))
            // Groovy Peace Sign
            val r = size.width / 2.5f
            drawCircle(Color.White, radius = r, style = Stroke(width = 4f))
            drawLine(Color.White, center, Offset(center.x, center.y - r), strokeWidth = 4f)
            drawLine(Color.White, center, Offset(center.x - r * 0.7f, center.y + r * 0.7f), strokeWidth = 4f)
            drawLine(Color.White, center, Offset(center.x + r * 0.7f, center.y + r * 0.7f), strokeWidth = 4f)
        }
        Text("'60s", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, modifier = Modifier.offset(y = (-12).dp))
    }
}

@Composable
fun Logo70s() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFFFF9800))
            // Disco sparkles
            repeat(8) { i ->
                val angle = Math.toRadians(i * 45.0).toFloat()
                drawCircle(Color.White.copy(alpha = 0.6f), radius = 4f, center = Offset(center.x + cos(angle) * 20f, center.y + sin(angle) * 20f))
            }
        }
        Text("70s", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.offset(y = 2.dp))
    }
}

@Composable
fun Logo80s() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF00BCD4), Color(0xFFE91E63))))
            // Grid lines
            for (i in 0..size.width.toInt() step 12) {
                drawLine(Color.White.copy(0.2f), Offset(i.toFloat(), 0f), Offset(i.toFloat(), size.height))
                drawLine(Color.White.copy(0.2f), Offset(0f, i.toFloat()), Offset(size.width, i.toFloat()))
            }
            // Retrowave Triangle
            val path = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.2f)
                lineTo(size.width * 0.8f, size.height * 0.8f)
                lineTo(size.width * 0.2f, size.height * 0.8f)
                close()
            }
            drawPath(path, Color.Cyan.copy(alpha = 0.3f))
        }
        Text("80s", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
    }
}

@Composable
fun Logo90s() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF3F51B5))
            // Plaid pattern
            repeat(5) { i ->
                drawLine(Color.Black.copy(0.2f), Offset(i * 12f, 0f), Offset(i * 12f, size.height), strokeWidth = 4f)
                drawLine(Color.Black.copy(0.2f), Offset(0f, i * 12f), Offset(size.width, i * 12f), strokeWidth = 4f)
            }
            // CD
            drawCircle(Color.White.copy(0.1f), radius = size.width * 0.45f)
            drawCircle(Color.White.copy(0.8f), radius = size.width * 0.15f)
        }
        Text("'90s", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun Logo2000s() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.linearGradient(listOf(Color(0xFF2196F3), Color(0xFFE3F2FD))))
            // Techy orbits
            drawArc(Color.White.copy(0.5f), 0f, 360f, false, style = Stroke(2f), topLeft = Offset(10f, 10f), size = Size(size.width - 20, size.height - 20))
        }
        Text("2K", color = Color(0xFF0D47A1), fontSize = 24.sp, fontWeight = FontWeight.Light)
    }
}

@Composable
fun LogoPop() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFFFF4081))
        }
        Icon(Icons.Default.Star, null, tint = Color.White, modifier = Modifier.size(40.dp))
    }
}

@Composable
fun LogoRock() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF1A1A1A))
            
            // Guitar Body (Angular "V" or "Explorer" style)
            val bodyPath = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.45f) // Neck joint
                lineTo(size.width * 0.8f, size.height * 0.8f)
                lineTo(size.width * 0.65f, size.height * 0.9f)
                lineTo(size.width * 0.5f, size.height * 0.75f)
                lineTo(size.width * 0.35f, size.height * 0.9f)
                lineTo(size.width * 0.2f, size.height * 0.8f)
                close()
            }
            drawPath(bodyPath, Color.Red)
            
            // Guitar Neck
            drawRect(
                color = Color(0xFF3E2723),
                topLeft = Offset(size.width * 0.45f, size.height * 0.1f),
                size = Size(size.width * 0.1f, size.height * 0.4f)
            )
            
            // Headstock
            val headPath = Path().apply {
                moveTo(size.width * 0.4f, size.height * 0.12f)
                lineTo(size.width * 0.6f, size.height * 0.05f)
                lineTo(size.width * 0.65f, size.height * 0.15f)
                lineTo(size.width * 0.45f, size.height * 0.2f)
                close()
            }
            drawPath(headPath, Color.Black)
            
            // Strings
            repeat(3) { i ->
                val x = size.width * (0.47f + i * 0.03f)
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.8f),
                    start = Offset(x, size.height * 0.1f),
                    end = Offset(x, size.height * 0.7f),
                    strokeWidth = 1f
                )
            }
        }
    }
}

@Composable
fun LogoClassical() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color.White)
            // Grand piano keys
            repeat(5) { i ->
                drawRect(Color.Black, Offset(size.width * (i * 0.2f + 0.1f), 0f), Size(size.width * 0.1f, size.height * 0.6f))
            }
        }
    }
}

@Composable
fun LogoCountry() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF8D6E63))
            // Hat Brim
            val brimPath = Path().apply {
                moveTo(size.width * 0.1f, size.height * 0.65f)
                quadraticTo(size.width * 0.5f, size.height * 0.85f, size.width * 0.9f, size.height * 0.65f)
                quadraticTo(size.width * 0.5f, size.height * 0.75f, size.width * 0.1f, size.height * 0.65f)
            }
            drawPath(brimPath, Color(0xFF5D4037))
            
            // Hat Crown
            val crownPath = Path().apply {
                moveTo(size.width * 0.3f, size.height * 0.68f)
                cubicTo(
                    size.width * 0.3f, size.height * 0.2f,
                    size.width * 0.7f, size.height * 0.2f,
                    size.width * 0.7f, size.height * 0.68f
                )
            }
            drawPath(crownPath, Color(0xFF5D4037))
            
            // Hat Band
            val bandPath = Path().apply {
                moveTo(size.width * 0.31f, size.height * 0.6f)
                lineTo(size.width * 0.69f, size.height * 0.6f)
                lineTo(size.width * 0.7f, size.height * 0.65f)
                lineTo(size.width * 0.3f, size.height * 0.65f)
                close()
            }
            drawPath(bandPath, Color.Black.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun LogoRap() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color.Black)
        }
        Icon(Icons.Default.Mic, null, tint = Color.White, modifier = Modifier.size(36.dp))
    }
}

@Composable
fun LogoHipHop() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF212121))
            // Vinyl Record
            drawCircle(Color.Black, radius = size.width * 0.45f)
            drawCircle(Color.White.copy(0.1f), radius = size.width * 0.35f, style = Stroke(2f))
            drawCircle(Color.White.copy(0.1f), radius = size.width * 0.25f, style = Stroke(2f))
            drawCircle(Color.Red, radius = size.width * 0.15f)
        }
    }
}

@Composable
fun LogoTechno() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color.Black)
            // DJ Booth table
            drawRect(Color.DarkGray, Offset(size.width * 0.1f, size.height * 0.6f), Size(size.width * 0.8f, size.height * 0.3f))
            // Turntables
            drawCircle(Color.Gray, radius = 10f, center = Offset(size.width * 0.3f, size.height * 0.65f))
            drawCircle(Color.Gray, radius = 10f, center = Offset(size.width * 0.7f, size.height * 0.65f))
        }
        Text("TECHNO", color = Color.Green, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp))
    }
}

@Composable
fun LogoBlues() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0D47A1), Color(0xFF1565C0))))
            // Guitar silhouette
            val path = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.1f)
                lineTo(size.width * 0.5f, size.height * 0.4f)
                addOval(androidx.compose.ui.geometry.Rect(size.width * 0.3f, size.height * 0.4f, size.width * 0.7f, size.height * 0.9f))
            }
            drawPath(path, Color.Black.copy(0.4f))
        }
        Text("BLUES", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LogoGospel() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFFFDD835))
        }
        // Christian Cross
        Canvas(Modifier.size(40.dp)) {
            drawLine(Color.Black, Offset(size.width * 0.5f, size.height * 0.1f), Offset(size.width * 0.5f, size.height * 0.9f), strokeWidth = 8f)
            drawLine(Color.Black, Offset(size.width * 0.2f, size.height * 0.4f), Offset(size.width * 0.8f, size.height * 0.4f), strokeWidth = 8f)
        }
    }
}

@Composable
fun LogoJPop() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFFFFC107))
            // Bubble gum bubble
            drawCircle(Color(0xFFFF80AB), radius = size.width * 0.3f, center = Offset(size.width * 0.6f, size.height * 0.4f))
        }
        Text("J-POP", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun LogoRnB() {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF4527A0))
            // Rose petals
            drawCircle(Color.Red, radius = 10f, center = center)
            drawCircle(Color.Red, radius = 10f, center = Offset(center.x + 10f, center.y))
            drawCircle(Color.Red, radius = 10f, center = Offset(center.x, center.y + 10f))
        }
        Text("R&B", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp))
    }
}

@Composable
fun PlaylistScreen(viewModel: RePlayViewModel) {
    val playlists by viewModel.playlists.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var isCustomMode by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var selectedColorName by remember { mutableStateOf("Blue") }
    
    val genreOptions = listOf(
        "50s", "60s", "70s", "80s", "90s", "2000s",
        "Blues", "Classical", "Country", "Gospel", "Hip Hop", "J-Pop", "Pop", "R&B", "Rap", "Rock", "Techno"
    )

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Your Playlists", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { 
                showCreateDialog = true 
                isCustomMode = false
                customName = ""
            }) {
                Text("New")
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(playlists) { playlist ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectPlaylist(playlist) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GenreLogo(playlist.genre, playlist.name)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(playlist.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { viewModel.deletePlaylist(playlist) }) {
                        Icon(Icons.Default.Delete, null, tint = Color.Gray)
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (isCustomMode) "Personal Playlist" else "Create Playlist") },
            text = {
                if (!isCustomMode) {
                    LazyColumn(modifier = Modifier.height(400.dp)) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isCustomMode = true }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)).background(Color.DarkGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Personal Playlist", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(color = Color.Gray.copy(alpha = 0.2f))
                        }
                        items(genreOptions) { genre ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { 
                                        viewModel.createPlaylist(genre, genre)
                                        showCreateDialog = false
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GenreLogo(genre)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(genre, fontSize = 18.sp)
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Playlist Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Pick a Color", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.height(150.dp)
                        ) {
                            items(PlaylistColors.keys.toList()) { colorName ->
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PlaylistColors[colorName]!!)
                                        .border(
                                            width = if (selectedColorName == colorName) 3.dp else 0.dp,
                                            color = Color.Cyan,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColorName = colorName }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (isCustomMode) {
                    Button(
                        onClick = {
                            if (customName.isNotBlank()) {
                                viewModel.createPlaylist(customName, "Custom:$selectedColorName")
                                showCreateDialog = false
                            }
                        }
                    ) {
                        Text("Create")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    if (isCustomMode) isCustomMode = false else showCreateDialog = false 
                }) {
                    Text(if (isCustomMode) "Back" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun PlaylistDetailScreen(viewModel: RePlayViewModel) {
    val playlist by viewModel.selectedPlaylist.collectAsState()
    val tracks by viewModel.playlistTracks.collectAsState()
    
    playlist?.let { p ->
        Column(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.setScreen(RePlayScreen.PLAYLISTS) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                GenreLogo(p.genre, p.name)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(p.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("${tracks.size} tracks", color = Color.Gray)
                }
            }
            
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(tracks) { track ->
                    TrackItem(
                        track = track,
                        onPlay = { viewModel.playTrack(track, tracks) },
                        trailingContent = {
                            IconButton(onClick = { viewModel.removeTrackFromPlaylist(p, track) }) {
                                Icon(Icons.Default.Close, null, tint = Color.LightGray)
                            }
                        }
                    )
                }
            }
        }
    }
}
