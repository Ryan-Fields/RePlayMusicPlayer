package com.example.replaymusicplayer.ui.skins

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.replaymusicplayer.RePlayViewModel

@Composable
fun BoomboxSkin(viewModel: RePlayViewModel) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()

    // 1. Brushed Aluminum Body
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFCECECE), Color(0xFF8E8E8E), Color(0xFF6D6D6D))
                )
            )
    ) {
        // Vent texture
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until size.height.toInt() step 14) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.1f),
                    start = Offset(0f, i.toFloat()),
                    end = Offset(size.width, i.toFloat()),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // Screws at the corners
        Screw(Modifier.align(Alignment.TopStart).padding(12.dp))
        Screw(Modifier.align(Alignment.TopEnd).padding(12.dp))
        Screw(Modifier.align(Alignment.BottomStart).padding(12.dp))
        Screw(Modifier.align(Alignment.BottomEnd).padding(12.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. The Iconic Top Handle
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(24.dp)
                    .background(Color(0xFF222222), RoundedCornerShape(6.dp))
                    .border(2.2.dp, Color.Black, RoundedCornerShape(6.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Wide Analog Radio Tuner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFFB0B0B0))
                    .border(2.dp, Color.DarkGray)
                    .padding(4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Tuner Scale
                    for (i in 0 until size.width.toInt() step 10) {
                        val length = if (i % 50 == 0) 30f else 15f
                        drawLine(
                            color = Color.Black.copy(alpha = 0.8f),
                            start = Offset(i.toFloat(), 0f),
                            end = Offset(i.toFloat(), length),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    // Red Needle
                    drawLine(
                        color = Color.Red,
                        start = Offset(size.width * 0.55f, 0f),
                        end = Offset(size.width * 0.55f, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                Text(
                    text = "SW1  SW2  MW  LW  FM STEREO",
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                    fontSize = 9.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Center Section: Brand and Moved-Up Tape Deck
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "REPLAY",
                    color = Color.Black,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "VINTAGE BOOMBOX",
                    fontSize = 9.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tape Deck
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(110.dp)
                        .background(Color(0xFF151515))
                        .border(2.dp, Color(0xFF333333)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = currentTrack?.mediaMetadata?.title?.toString() ?: "NO TAPE",
                            color = Color(0xFFCCFF00),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row {
                            BoomboxSpindle(isPlaying)
                            Spacer(modifier = Modifier.width(42.dp))
                            BoomboxSpindle(isPlaying)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 5. Larger Speakers at the bottom
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                BoomboxSpeaker(isPlaying, speakerSize = 150.dp)
                Spacer(modifier = Modifier.width(20.dp))
                BoomboxSpeaker(isPlaying, speakerSize = 150.dp)
            }

            Spacer(modifier = Modifier.weight(1f))

            // 6. Mechanical Control Keys
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MechanicalKey("REC", Color(0xFF990000)) { /* No-op */ }
                MechanicalKey("PLAY", Color(0xFF333333)) { viewModel.togglePlayPause() }
                MechanicalKey("REW", Color(0xFF333333)) { viewModel.skipPrevious() }
                MechanicalKey("F.FWD", Color(0xFF333333)) { viewModel.skipNext() }
                MechanicalKey("SHUF", if (isShuffleEnabled) Color(0xFFCCFF00) else Color(0xFF333333)) { viewModel.toggleShuffle() }
                MechanicalKey("PAUSE", Color(0xFF333333)) { viewModel.togglePlayPause() }
            }
        }
    }
}

@Composable
fun BoomboxSpeaker(isPlaying: Boolean, speakerSize: Dp) {
    val infiniteTransition = rememberInfiniteTransition(label = "bass")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isPlaying) 1.04f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .size(speakerSize)
            .clip(CircleShape)
            .background(Color.Black)
            .border(4.dp, Color(0xFF444444), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Outer surround
        Box(
            modifier = Modifier
                .fillMaxSize(0.9f)
                .clip(CircleShape)
                .background(Color(0xFF1A1A1A))
        )

        // Woofer Cone
        Box(
            modifier = Modifier
                .fillMaxSize(0.7f * pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF333333), Color.Black)
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
        )
        
        // Dust Cap
        Box(
            modifier = Modifier
                .fillMaxSize(0.25f)
                .clip(CircleShape)
                .background(Color.Black)
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
        )

        // Speaker Grille Mesh Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (x in 0 until size.width.toInt() step 6) {
                for (y in 0 until size.height.toInt() step 6) {
                    val dist = Offset(x.toFloat(), y.toFloat()).minus(center).getDistance()
                    if (dist < size.width/2 - 2) {
                        drawCircle(Color.White.copy(alpha = 0.12f), 1f, Offset(x.toFloat(), y.toFloat()))
                    }
                }
            }
        }
    }
}

@Composable
fun Screw(modifier: Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(Color.DarkGray)
            .border(1.dp, Color.Black, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.width(8.dp).height(1.5.dp).background(Color.Black).graphicsLayer { rotationZ = 45f })
    }
}

@Composable
fun BoomboxSpindle(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "spindle")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(28.dp)
            .graphicsLayer { rotationZ = if (isPlaying) rotation else 0f },
        contentAlignment = Alignment.Center
    ) {
        repeat(3) { i ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(12.dp)
                    .graphicsLayer { rotationZ = i * 120f }
                    .background(Color(0xFFDDDDDD))
            )
        }
        Box(modifier = Modifier.size(10.dp).background(Color(0xFFDDDDDD), CircleShape))
    }
}

@Composable
fun MechanicalKey(label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .size(width = 52.dp, height = 36.dp)
                .border(1.dp, Color.Black),
            shape = RoundedCornerShape(3.dp),
            colors = ButtonDefaults.buttonColors(containerColor = color),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.White.copy(0.15f), Color.Transparent))))
        }
        Text(text = label, fontSize = 8.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
    }
}
