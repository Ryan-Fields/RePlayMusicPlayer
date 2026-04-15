package com.example.replaymusicplayer.ui.skins

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.replaymusicplayer.RePlayViewModel
import com.example.replaymusicplayer.RePlayPlaybackService
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun AudioVisualizer(viewModel: RePlayViewModel) {
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()
    val barCount = 64
    
    // Unified Flowing Colors: Green -> Blue -> Purple
    val vocalGradient = listOf(
        Color(0xFF00E676), // Bright Green
        Color(0xFF2979FF), // Bright Blue
        Color(0xFFD500F9)  // Deep Purple
    )

    // State to hold real-time magnitudes from the service
    var magnitudes by remember { mutableStateOf(FloatArray(barCount) { 0.01f }) }

    // Effect to poll audio data from the service while playing
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isActive) {
                // Focus on mid-range frequencies for vocals (indices ~4 to ~32)
                // and apply some smoothing/scaling
                val rawData = RePlayPlaybackService.latestMagnitudes
                val processed = FloatArray(barCount)
                for (i in 0 until barCount) {
                    // Bias towards vocal range activity
                    val weight = if (i in 4..32) 1.5f else 0.5f
                    processed[i] = (rawData[i] * weight).coerceIn(0.01f, 1f)
                }
                magnitudes = processed
                delay(30) // Update roughly every 30ms for smooth motion
            }
        } else {
            magnitudes = FloatArray(barCount) { 0.01f }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        // Visualizer Graphics
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f),
                horizontalArrangement = Arrangement.spacedBy(1.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                magnitudes.forEach { magnitude ->
                    VisualizerBar(
                        magnitude = magnitude, 
                        gradientColors = vocalGradient
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Label removed as per request

        Spacer(modifier = Modifier.height(32.dp))

        // Playback Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.toggleShuffle() },
                modifier = Modifier
                    .size(48.dp)
                    .border(
                        1.dp, 
                        if (isShuffleEnabled) Color(0xFF00E676) else Color.White.copy(alpha = 0.3f), 
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffleEnabled) Color(0xFF00E676) else Color.White
                )
            }

            Spacer(modifier = Modifier.width(24.dp))

            IconButton(
                onClick = { viewModel.skipPrevious() },
                modifier = Modifier
                    .size(56.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.FastRewind,
                    contentDescription = "Rewind",
                    tint = Color.White
                )
            }
            
            Spacer(modifier = Modifier.width(32.dp))
            
            IconButton(
                onClick = { viewModel.togglePlayPause() },
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(32.dp))
            
            IconButton(
                onClick = { viewModel.skipNext() },
                modifier = Modifier
                    .size(56.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.FastForward,
                    contentDescription = "Fast Forward",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun RowScope.VisualizerBar(magnitude: Float, gradientColors: List<Color>) {
    // Highly responsive animation
    val animatedHeight by animateFloatAsState(
        targetValue = magnitude,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow // Lower stiffness for "flowy" feel
        ),
        label = "height"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(animatedHeight)
            .background(
                Brush.verticalGradient(colors = gradientColors),
                RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
            )
    )
}
