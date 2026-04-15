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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.replaymusicplayer.RePlayViewModel

@Composable
fun JukeboxSkin(viewModel: RePlayViewModel) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()

    val deepWood = Color(0xFF2D1B18)
    val polishedChrome = Color(0xFFE0E0E0)
    val vintageGold = Color(0xFFFFD700)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(deepWood)
    ) {
        // Realistic Wood Grain with Radial Depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF4E342E), deepWood),
                    center = center,
                    radius = size.maxDimension / 1.5f
                )
            )
            for (i in 0 until size.width.toInt() step 20) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.2f),
                    start = Offset(i.toFloat(), 0f),
                    end = Offset(i.toFloat() + (10..30).random(), size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // 1. Rainbow Frame (Pillars and Arch)
        JukeboxRainbowFrame(isPlaying)

        // 2. High-Polished Chrome Center Cap
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .size(width = 180.dp, height = 50.dp)
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White, polishedChrome, Color.Gray)
                    )
                )
                .border(2.dp, Color.DarkGray, RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 50.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // 3. Curved Glass Track Window
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp))
                    .background(Color(0xFF001020))
                    .border(
                        4.dp, 
                        Brush.linearGradient(listOf(Color.White, Color.Gray, Color.White)), 
                        RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                JukeboxAtmosphereEffect(isPlaying)
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "REPLAY",
                        color = vintageGold,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "SELECT-O-MATIC",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Backlit Selection Buttons
            Row(
                modifier = Modifier.fillMaxWidth(0.95f).height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF444444), Color.Black)),
                                RoundedCornerShape(4.dp)
                            )
                            .border(1.dp, polishedChrome.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(4) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(
                                            if (isPlaying) Color(0xFFFFEB3B) else Color(0xFF795548),
                                            RoundedCornerShape(1.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Polished Speaker Section with U-Tube
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                // Speaker Grille Mesh
                JukeboxGrilleMesh(polishedChrome)

                // Neon U-tube with dynamic glow
                JukeboxUTubeElement(isPlaying)

                // Title and Artist with vintage typography
                Column(
                    modifier = Modifier.fillMaxWidth(0.6f).padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Shuffle Button Moved to the center
                    JukeboxChromeButton(
                        icon = Icons.Default.Shuffle,
                        tint = if (isShuffleEnabled) Color(0xFFFFEB3B) else Color.Black
                    ) { 
                        viewModel.toggleShuffle() 
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = currentTrack?.mediaMetadata?.title?.toString() ?: "JUKEBOX READY",
                        color = vintageGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFD32F2F), RoundedCornerShape(2.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = currentTrack?.mediaMetadata?.artist?.toString() ?: "INSERT COIN",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            // 6. Polished Playback Controls
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                JukeboxChromeButton(Icons.Default.SkipPrevious) { viewModel.skipPrevious() }

                Button(
                    onClick = { viewModel.togglePlayPause() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(75.dp)
                        .border(4.dp, polishedChrome, CircleShape)
                        .graphicsLayer { 
                            shadowElevation = 8.dp.toPx()
                        },
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 12.dp)
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                JukeboxChromeButton(Icons.Default.SkipNext) { viewModel.skipNext() }
            }

            // 7. Chrome Bottom Slats
            Row(
                modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                repeat(6) {
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(listOf(Color.Gray, Color.White, Color.Gray)),
                                RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                            )
                    )
                }
            }
        }
        
        // Polished Wing Ornaments
        JukeboxWingOrnament(Modifier.align(Alignment.TopStart).offset(x = (-8).dp, y = 90.dp), isLeft = true)
        JukeboxWingOrnament(Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = 90.dp), isLeft = false)
    }
}

@Composable
fun JukeboxRainbowFrame(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "rainbow")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val rainbowColors = listOf(
            Color(0xFFFF0000), Color(0xFFFF7F00), Color(0xFFFFFF00), 
            Color(0xFF00FF00), Color(0xFF0000FF), Color(0xFF4B0082), Color(0xFF8B00FF)
        )
        val frameWidth = 42.dp.toPx()
        
        val shift = (phase * rainbowColors.size).toInt()
        val currentColors = if (isPlaying) {
            rainbowColors.drop(shift % rainbowColors.size) + rainbowColors.take(shift % rainbowColors.size)
        } else {
            rainbowColors.map { it.copy(alpha = 0.4f) }
        }

        val pillarBrush = Brush.verticalGradient(currentColors)

        // Depth Layer for Pillars
        drawRect(Color.Black.copy(0.3f), Offset(0f, 0f), Size(frameWidth + 10f, size.height))
        drawRect(Color.Black.copy(0.3f), Offset(size.width - frameWidth - 10f, 0f), Size(frameWidth + 10f, size.height))

        // Side Pillars
        drawRect(pillarBrush, Offset(0f, frameWidth), Size(frameWidth, size.height))
        drawRect(pillarBrush, Offset(size.width - frameWidth, frameWidth), Size(frameWidth, size.height))

        // Top Arch with Shine
        drawArc(
            brush = pillarBrush,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(size.width, frameWidth * 2.2f),
            style = Stroke(width = frameWidth)
        )

        // Polished Chrome Ribs
        val chrome = Color(0xFFE0E0E0)
        repeat(7) { i ->
            val y = size.height * (0.15f + i * 0.14f)
            drawRect(
                Brush.verticalGradient(listOf(Color.White, chrome, Color.Gray)),
                Offset(0f, y), 
                Size(frameWidth, 6.dp.toPx())
            )
            drawRect(
                Brush.verticalGradient(listOf(Color.White, chrome, Color.Gray)),
                Offset(size.width - frameWidth, y), 
                Size(frameWidth, 6.dp.toPx())
            )
        }
    }
}

@Composable
fun JukeboxAtmosphereEffect(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val random = java.util.Random(123)
        // Static stars
        repeat(25) {
            drawCircle(
                color = Color.White.copy(alpha = 0.3f),
                radius = 1.dp.toPx(),
                center = Offset(size.width * random.nextFloat(), size.height * random.nextFloat())
            )
        }
        // Pulsing background glow
        if (isPlaying) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color.Cyan.copy(alpha = alpha), Color.Transparent),
                    center = center,
                    radius = size.width
                )
            )
        }
    }
}

@Composable
fun JukeboxGrilleMesh(color: Color) {
    Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        val step = 8.dp.toPx()
        // Diamond mesh pattern
        for (i in -20..20) {
            drawLine(color.copy(0.15f), Offset(i * step, 0f), Offset(size.width, size.width - i * step), strokeWidth = 1f)
            drawLine(color.copy(0.15f), Offset(0f, i * step), Offset(size.width - i * step, size.height), strokeWidth = 1f)
        }
    }
}

@Composable
fun JukeboxUTubeElement(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "neon")
    val glowIntensity by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Canvas(modifier = Modifier.fillMaxSize().padding(28.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.22f, 0f)
            lineTo(size.width * 0.22f, size.height * 0.68f)
            arcTo(
                rect = Rect(
                    size.width * 0.22f,
                    size.height * 0.38f,
                    size.width * 0.78f,
                    size.height * 0.98f
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false
            )
            lineTo(size.width * 0.78f, 0f)
        }

        // Deep Outer Glow
        drawPath(
            path = path,
            color = Color.Cyan.copy(alpha = if (isPlaying) 0.25f * glowIntensity else 0.05f),
            style = Stroke(width = 30.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        // Neon Tube
        drawPath(
            path = path,
            color = Color.Cyan.copy(alpha = if (isPlaying) 0.6f else 0.2f),
            style = Stroke(width = 12.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        // Inner Core White
        drawPath(
            path = path,
            color = Color.White.copy(alpha = if (isPlaying) 0.9f else 0.4f),
            style = Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
    }
}

@Composable
fun JukeboxChromeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    tint: Color = Color.Black,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(50.dp)
            .background(
                Brush.verticalGradient(listOf(Color.White, Color(0xFFBDBDBD), Color.Gray)),
                CircleShape
            )
            .border(1.dp, Color.DarkGray, CircleShape)
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp))
    }
}

@Composable
fun JukeboxWingOrnament(modifier: Modifier, isLeft: Boolean) {
    Canvas(modifier = modifier.size(45.dp, 70.dp)) {
        val path = Path().apply {
            if (isLeft) {
                moveTo(size.width, 0f)
                cubicTo(0f, size.height * 0.2f, 0f, size.height * 0.8f, size.width, size.height)
            } else {
                moveTo(0f, 0f)
                cubicTo(size.width, size.height * 0.2f, size.width, size.height * 0.8f, 0f, size.height)
            }
        }
        drawPath(
            path, 
            Brush.horizontalGradient(listOf(Color.White, Color.Gray, Color.DarkGray))
        )
        drawPath(path, Color.Black.copy(0.3f), style = Stroke(1.5.dp.toPx()))
    }
}
