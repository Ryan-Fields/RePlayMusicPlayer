package com.example.replaymusicplayer.ui.skins

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.replaymusicplayer.RePlayViewModel

@Composable
fun CDPlayerSkin(viewModel: RePlayViewModel) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()

    // 1. Brushed Silver Body (Discman Aesthetic)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFE0E0E0), Color(0xFFB0B0B0), Color(0xFF8E8E8E))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Metallic circular lid texture
        Canvas(modifier = Modifier.size(400.dp)) {
            val strokeWidth = 1.dp.toPx()
            for (i in 0 until 360 step 2) {
                val angle = Math.toRadians(i.toDouble())
                drawLine(
                    color = Color.Black.copy(alpha = 0.05f),
                    start = center,
                    end = Offset(
                        (center.x + Math.cos(angle) * size.width).toFloat(),
                        (center.y + Math.sin(angle) * size.height).toFloat()
                    ),
                    strokeWidth = strokeWidth
                )
            }
        }

        // Outer Circular Shell
        Box(
            modifier = Modifier
                .size(380.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF5F5F5), Color(0xFF9E9E9E))
                    )
                )
                .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // 2. The Disc Window
            CDDiscSpin(
                albumArtUri = currentTrack?.mediaMetadata?.artworkUri,
                isPlaying = isPlaying
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Digital Segmented LCD Screen
            Box(
                modifier = Modifier
                    .size(width = 200.dp, height = 80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF263238)) // Dark glass
                    .border(2.dp, Color(0xFF455A64), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isPlaying) "PLAY" else "PAUSE",
                            color = Color(0xFF80CBC4).copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isShuffleEnabled) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SHUFFLE",
                                color = Color(0xFF80CBC4),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TR 01",
                            color = Color(0xFF80CBC4),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "03:45",
                        color = Color(0xFF80CBC4),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ESP [||||||||]", // Electronic Skip Protection
                        color = Color(0xFF80CBC4).copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Metallic Rounded Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DiscmanButton(Icons.Default.SkipPrevious) { viewModel.skipPrevious() }
                Spacer(modifier = Modifier.width(16.dp))

                // Primary Play Button
                Button(
                    onClick = { viewModel.togglePlayPause() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCFD8DC)),
                    modifier = Modifier.size(64.dp).border(2.dp, Color.Gray, CircleShape),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))
                DiscmanButton(Icons.Default.SkipNext) { viewModel.skipNext() }
                
                Spacer(modifier = Modifier.width(16.dp))
                DiscmanButton(
                    icon = Icons.Default.Shuffle,
                    tint = if (isShuffleEnabled) Color(0xFF00BCD4) else Color.Black
                ) { 
                    viewModel.toggleShuffle() 
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Anti-Skip Toggle
            Button(
                onClick = { viewModel.triggerAntiSkip() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF455A64)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = "ANTI SKIP",
                    color = Color.Cyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Branding
        Text(
            text = "REPLAY HI-FIDELITY",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 60.dp),
            color = Color.Black.copy(alpha = 0.4f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun CDDiscSpin(albumArtUri: android.net.Uri?, isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "cd")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(240.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.2f))
            .border(8.dp, Color.Gray.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // The Actual CD
        Box(
            modifier = Modifier
                .fillMaxSize(0.95f)
                .graphicsLayer { rotationZ = if (isPlaying) rotation else 0f }
                .background(
                    Brush.sweepGradient(
                        listOf(Color.Gray, Color.White, Color.Gray, Color.White, Color.Gray)
                    ),
                    CircleShape
                )
        ) {
            // Iridescent Shine layer
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Cyan.copy(0.1f), 
                            Color.Magenta.copy(0.1f), 
                            Color.Yellow.copy(0.1f), 
                            Color.Cyan.copy(0.1f)
                        )
                    )
                )
            }

            // Album Art
            AsyncImage(
                model = albumArtUri,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .border(1.dp, Color.Black.copy(alpha = 0.5f), CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        // Spindle center
        Box(
            modifier = Modifier
                .size(35.dp)
                .background(Color(0xFF121212), CircleShape)
                .border(2.dp, Color.Gray, CircleShape)
        )
    }
}

@Composable
fun DiscmanButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    tint: Color = Color.Black,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .background(
                Brush.verticalGradient(listOf(Color.White, Color.LightGray)),
                CircleShape
            )
            .border(1.dp, Color.Gray, CircleShape)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
    }
}
