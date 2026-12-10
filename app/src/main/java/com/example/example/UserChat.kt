package com.example.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.example.ui.theme.ExampleTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExampleTheme {
                var currentScreen by remember { mutableStateOf("chat") }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (currentScreen == "chat") {
                        UserChatboxScreen(
                            modifier = Modifier.padding(innerPadding),
                            onOpenVoiceScreen = { currentScreen = "voice" }
                        )
                    } else {
                        VoiceScreen(
                            modifier = Modifier.padding(innerPadding),
                            onClose = { currentScreen = "chat" }
                        )
                    }
                }
            }
        }
    }
}

enum class VoiceState {
    Listening,
    Speaking
}

private data class Particle(
    val initialAngle: Float,
    val initialRadiusRatio: Float,
    val sizeDp: Float,
    val alpha: Float,
    val speed: Float,
    val radialOffsetPhase: Float,
    val color: Color
)

@Composable
fun VoiceScreen(
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {}
) {
    var voiceState by remember { mutableStateOf(VoiceState.Speaking) }

    // Monotonically increasing time in seconds (seamless animation)
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastTimeNanos = 0L
        while (true) {
            withFrameNanos { frameTimeNanos ->
                if (lastTimeNanos != 0L) {
                    val deltaSeconds = (frameTimeNanos - lastTimeNanos) / 1_000_000_000f
                    elapsedSeconds += deltaSeconds
                }
                lastTimeNanos = frameTimeNanos
            }
        }
    }

    // Dynamic simulated voice amplitude
    val voicePulse = (sin(elapsedSeconds * 4.5f) + 1f) / 2f
    val targetAmplitude = if (voiceState == VoiceState.Speaking) (0.35f + 0.60f * voicePulse) else 0.05f
    val animatedAmplitude by animateFloatAsState(
        targetValue = targetAmplitude,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "catchVoiceAmplitude"
    )

    // Smooth transition for particle speed multiplier between Speaking and Listening
    val animatedSpeedMult by animateFloatAsState(
        targetValue = if (voiceState == VoiceState.Speaking) 0.60f else 0.12f,
        animationSpec = tween(600),
        label = "speedMult"
    )

    // Radial glow color transition for light theme
    val glowColorCenter by animateColorAsState(
        targetValue = if (voiceState == VoiceState.Speaking) Color(0x66B4CBEF) else Color(0x33B4CBEF),
        animationSpec = tween(500),
        label = "glowCenter"
    )

    val glowColorOuter by animateColorAsState(
        targetValue = if (voiceState == VoiceState.Speaking) Color(0x33DBE8FA) else Color(0x10DBE8FA),
        animationSpec = tween(500),
        label = "glowOuter"
    )

    // Pre-generate 3000 dense blue particles tailored for light background and fluid wave animation
    val particles = remember {
        val random = Random(42)
        val particleColors = listOf(
            Color(0xFF2563EB),
            Color(0xFF3B82F6),
            Color(0xFF4F7DCC),
            Color(0xFF60A5FA),
            Color(0xFF7EA5E6),
            Color(0xFF93C5FD)
        )
        List(8500) {
            Particle(
                initialAngle = random.nextFloat() * (2 * PI).toFloat(),
                initialRadiusRatio = random.nextFloat(),
                sizeDp = 0.4f + random.nextFloat() * 1.5f,
                alpha = 0.25f + random.nextFloat() * 0.70f,
                speed = 0.25f + random.nextFloat() * 0.75f,
                radialOffsetPhase = random.nextFloat() * (2 * PI).toFloat(),
                color = particleColors[random.nextInt(particleColors.size)]
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
    ) {
        // 1. Top Header Bar with "A U R A" Title and Close "X" Button in Right Corner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Centered Title
            Text(
                text = "Voice Detect",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                letterSpacing = 4.sp,
                modifier = Modifier.align(Alignment.Center)
            )

            // Top-Right Corner Close "X" Button
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(42.dp)
                    .background(Color(0xFFEFF4FA), RoundedCornerShape(12.dp))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.closeicon),
                    contentDescription = "Close",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 2. Central Particle Sphere & Status Text
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .size(350.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension / 2f
                val innerRadius = maxRadius * 0.42f
                val outerRadius = maxRadius * 0.95f

                // Soft Ambient Radial Glow Backdrop for light theme
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColorCenter,
                            glowColorOuter,
                            Color.Transparent
                        ),
                        center = center,
                        radius = outerRadius * (1f + 0.08f * animatedAmplitude)
                    ),
                    radius = outerRadius * (1f + 0.08f * animatedAmplitude),
                    center = center
                )

                // Render Fluid Sound-Reactive 3D Wave Particle Animation
                particles.forEach { p ->
                    val angle = p.initialAngle + (elapsedSeconds * p.speed * animatedSpeedMult)
                    
                    // Multi-frequency harmonic wave undulations (fluid wave flow)
                    val harmonicWave1 = sin(angle * 3f + elapsedSeconds * 3.5f + p.radialOffsetPhase)
                    val harmonicWave2 = cos(angle * 5f - elapsedSeconds * 2.2f)
                    val harmonicWave3 = sin(angle * 8f + elapsedSeconds * 1.8f)
                    val combinedWave = (harmonicWave1 + harmonicWave2 * 0.4f + harmonicWave3 * 0.2f) * (22.dp.toPx() * animatedAmplitude)
                    
                    // Simulated 3D Depth layering perspective
                    val zDepth = sin(angle * 2f + elapsedSeconds * p.speed * 0.5f)
                    val depthScale = 0.82f + 0.36f * ((zDepth + 1f) / 2f)

                    val baseRadius = innerRadius + (outerRadius - innerRadius) * p.initialRadiusRatio
                    val r = (baseRadius + combinedWave) * (if (voiceState == VoiceState.Speaking) 1.05f else 0.88f)
                    val x = center.x + r * cos(angle)
                    val y = center.y + r * sin(angle)

                    drawCircle(
                        color = p.color.copy(alpha = (p.alpha * depthScale).coerceIn(0f, 1f)),
                        radius = (p.sizeDp.dp.toPx() * depthScale),
                        center = Offset(x, y)
                    )
                }
            }

            // Center Status Text (No Subtext)
            Text(
                text = if (voiceState == VoiceState.Speaking) "Speaking" else "Listening",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )
        }

        // 3. Bottom Action Button & Label
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = {
                    voiceState = if (voiceState == VoiceState.Speaking) VoiceState.Listening else VoiceState.Speaking
                },
                modifier = Modifier
                    .size(64.dp)
                    .background(Color(0xFF2558D8), CircleShape)
            ) {
                Icon(
                    painter = painterResource(
                        id = if (voiceState == VoiceState.Speaking) R.drawable.pauseicon else R.drawable.microphone
                    ),
                    contentDescription = if (voiceState == VoiceState.Speaking) "Pause" else "Speak",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = if (voiceState == VoiceState.Speaking) "Pause" else "Speak",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF5B6B7C)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VoiceScreenPreview() {
    ExampleTheme {
        VoiceScreen()
    }
}


