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
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.replaymusicplayer.RePlayViewModel

@Composable
fun WalkmanSkin(viewModel: RePlayViewModel) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()

    val sportsYellow = Color(0xFFFFD600)
    val sportsBlue = Color(0xFF1A237E)
    val windowTeal = Color(0xFF263238)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(sportsYellow, Color(0xFFFFC107))
                )
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. The AM/FM Tuner at the top
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(60.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFE0E0E0).copy(alpha = 0.5f))
                    .border(2.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FM", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, color = sportsBlue)
                        Text("88 92 96  102 108   MHz", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = sportsBlue)
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                        drawLine(Color.Black.copy(0.6f), Offset(0f, 5f), Offset(size.width, 5f), strokeWidth = 2f)
                        drawRect(Color.Blue, Offset(size.width * 0.4f, 0f), androidx.compose.ui.geometry.Size(4f, 10f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AM", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, color = sportsBlue)
                        Text("5.3 6 7 8 10 12  16 x100kHz", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = sportsBlue)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                // Left side: Updated Branding (Generic)
                Column(
                    modifier = Modifier.weight(0.4f).padding(start = 8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        "REPLAY",
                        color = sportsBlue,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Column {
                        Row {
                            repeat(5) { Box(Modifier.size(4.dp).background(Color.Red).padding(1.dp)) }
                        }
                        Text("DIGITAL AUDIO", color = Color.Red, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Branding labels removed as requested (too large)
                }

                // Right side: The distinctive rounded window with VERTICAL spindles
                Box(
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 40.dp, bottomStart = 40.dp))
                        .background(windowTeal)
                        .border(4.dp, sportsBlue, RoundedCornerShape(topStart = 40.dp, bottomStart = 40.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.85f)
                            .clip(RoundedCornerShape(topStart = 30.dp, bottomStart = 30.dp))
                            .background(Color.Black)
                            .drawBehind {
                                // Glass shine
                                drawLine(
                                    color = Color.White.copy(0.1f),
                                    start = Offset(0f, 0f),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 20.dp.toPx()
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Spindles arranged vertically as requested
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceEvenly,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            WalkmanSpindle(isPlaying)
                            
                            Box(
                                modifier = Modifier
                                    .size(width = 100.dp, height = 80.dp)
                                    .background(Color.DarkGray)
                                    .border(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                AsyncImage(
                                    model = currentTrack?.mediaMetadata?.artworkUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            WalkmanSpindle(isPlaying)
                        }
                    }
                }
            }

            // 3. Playback Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WalkmanSportsButton(Icons.Default.FastRewind) { viewModel.skipPrevious() }

                Button(
                    onClick = { viewModel.togglePlayPause() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) Color(0xFF4CAF50) else sportsBlue
                    ),
                    modifier = Modifier
                        .size(width = 100.dp, height = 50.dp)
                        .border(2.dp, Color.Black.copy(0.5f), RoundedCornerShape(8.dp)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, null, tint = Color.White)
                }

                WalkmanSportsButton(Icons.Default.FastForward) { viewModel.skipNext() }
                
                WalkmanSportsButton(
                    icon = Icons.Default.Shuffle,
                    tint = if (isShuffleEnabled) Color.Green else Color.White
                ) { 
                    viewModel.toggleShuffle() 
                }
            }
        }
    }
}

@Composable
fun WalkmanSpindle(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "tape")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    Box(
        modifier = Modifier
            .size(40.dp)
            .graphicsLayer { rotationZ = if (isPlaying) rotation else 0f },
        contentAlignment = Alignment.Center
    ) {
        repeat(6) { i ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(12.dp)
                    .graphicsLayer { rotationZ = i * 60f }
                    .offset(y = (-14).dp)
                    .background(Color.White.copy(0.8f))
            )
        }
        Box(modifier = Modifier.size(15.dp).background(Color.White.copy(0.9f), CircleShape))
    }
}

@Composable
fun WalkmanSportsButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(50.dp)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF424242), Color(0xFF212121))),
                RoundedCornerShape(8.dp)
            )
            .border(2.dp, Color.Black.copy(0.5f), RoundedCornerShape(8.dp))
    ) {
        Icon(icon, contentDescription = null, tint = tint)
    }
}
