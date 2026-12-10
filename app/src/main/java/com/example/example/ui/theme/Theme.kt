package com.example.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExampleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

enum class VoiceState {
    Idle,
    UserSpeaking,
    AssistantSpeaking
}

@Composable
fun VoiceAssistantAtomScreen(
    onClose: () -> Unit
) {
    var voiceState by remember { mutableStateOf(VoiceState.UserSpeaking) }
    val haptics = LocalHapticFeedback.current

    // Simulated live microphone volume (0f..1f) when UserSpeaking is active.
    // Replace this with real RMS dB values from Android's SpeechRecognizer or AudioRecord.
    val infiniteTransition = rememberInfiniteTransition(label = "mic_sim")
    val simulatedMicLevel by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_level"
    )

    val activeAudioLevel = when (voiceState) {
        VoiceState.UserSpeaking -> simulatedMicLevel
        VoiceState.AssistantSpeaking -> 0.65f
        VoiceState.Idle -> 0.05f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF141B2D),
                        Color(0xFF07090E)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // 1. Enhanced Top-Right Close "X" Button
        FilledTonalIconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClose()
            },
            shape = CircleShape,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = Color.White.copy(alpha = 0.08f),
                contentColor = Color.White
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(44.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close voice assistant",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 2. Center Reactive Atom Plot & Status Text
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ReactiveAtomCanvas(
                voiceState = voiceState,
                audioLevel = activeAudioLevel,
                modifier = Modifier.size(280.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (voiceState == VoiceState.UserSpeaking) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = when (voiceState) {
                        VoiceState.UserSpeaking -> "Listening to you..."
                        VoiceState.AssistantSpeaking -> "Assistant speaking..."
                        VoiceState.Idle -> "Tap a state below"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // 3. State Switcher Controls at Bottom (For testing all 3 states)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VoiceState.entries.forEach { state ->
                val selected = voiceState == state
                FilterChip(
                    selected = selected,
                    onClick = { voiceState = state },
                    label = {
                        Text(
                            text = when (state) {
                                VoiceState.UserSpeaking -> "User Speaking"
                                VoiceState.AssistantSpeaking -> "AI Speaking"
                                VoiceState.Idle -> "Idle"
                            }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2563EB).copy(alpha = 0.35f),
                        selectedLabelColor = Color.White,
                        labelColor = Color.White.copy(alpha = 0.7f)
                    )
                )
            }
        }
    }
}

@Composable
fun ReactiveAtomCanvas(
    voiceState: VoiceState,
    audioLevel: Float, // Normalized 0f..1f volume
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "atom_loop")

    // Smooth out incoming audio level spikes so the animation feels fluid
    val smoothAudio by animateFloatAsState(
        targetValue = audioLevel.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "smooth_audio"
    )

    // Continuous electron orbit angle
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (voiceState) {
                    VoiceState.AssistantSpeaking -> 2200
                    VoiceState.UserSpeaking -> 3400
                    VoiceState.Idle -> 6000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    // Outward sonar ripple specifically when the user is speaking
    val userRippleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "user_ripple"
    )

    // Smooth color transitions between User Speaking (Emerald/Cyan) and AI Speaking (Purple/Pink)
    val primaryColor by animateColorAsState(
        targetValue = when (voiceState) {
            VoiceState.UserSpeaking -> Color(0xFF10B981)      // Emerald Green
            VoiceState.AssistantSpeaking -> Color(0xFF38BDF8) // Sky Cyan
            VoiceState.Idle -> Color(0xFF64748B)              // Slate
        },
        animationSpec = tween(400),
        label = "primary_color"
    )

    val secondaryColor by animateColorAsState(
        targetValue = when (voiceState) {
            VoiceState.UserSpeaking -> Color(0xFF06B6D4)      // Teal Cyan
            VoiceState.AssistantSpeaking -> Color(0xFFA855F7) // Violet Purple
            VoiceState.Idle -> Color(0xFF475569)
        },
        animationSpec = tween(400),
        label = "secondary_color"
    )

    val tertiaryColor by animateColorAsState(
        targetValue = when (voiceState) {
            VoiceState.UserSpeaking -> Color(0xFF34D399)      // Mint Green
            VoiceState.AssistantSpeaking -> Color(0xFFEC4899) // Pink
            VoiceState.Idle -> Color(0xFF334155)
        },
        animationSpec = tween(400),
        label = "tertiary_color"
    )

    val ringColors = listOf(primaryColor, secondaryColor, tertiaryColor)
    val ringAngles = listOf(0f, 60f, 120f)

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.38f

        // 1. Ambient Core Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.25f + 0.20f * smoothAudio),
                    secondaryColor.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = center,
                radius = baseRadius * (1.2f + 0.25f * smoothAudio)
            ),
            radius = baseRadius * 1.4f,
            center = center
        )
// 2. Expanding Soundwave Rings (Only visible when User is Speaking)
        if (voiceState == VoiceState.UserSpeaking) {
            val rippleRadius = baseRadius * (0.4f + 0.85f * userRippleProgress) * (0.8f + 0.3f * smoothAudio)
            val rippleAlpha = (1f - userRippleProgress) * (0.35f + 0.35f * smoothAudio)
            drawCircle(
                color = primaryColor.copy(alpha = rippleAlpha.coerceIn(0f, 1f)),
                radius = rippleRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }
// 3. Three Tilted Atom Orbits & Electrons
        ringAngles.forEachIndexed { index, tilt ->
            val ringColor = ringColors[index]
// Rings expand outward based on voice volume
            val rx = baseRadius * (0.88f + 0.18f * smoothAudio)
            val ry = baseRadius * (0.30f + 0.14f * smoothAudio)
            rotate(degrees = tilt + (orbitAngle * 0.12f), pivot = center) {
                drawOval(
                    color = ringColor.copy(alpha = 0.45f + 0.45f * smoothAudio),
                    topLeft = Offset(center.x - rx, center.y - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(
                        width = (2.dp.toPx() + 1.8.dp.toPx() * smoothAudio),
                        cap = StrokeCap.Round
                    )
                )
// Electron position on the ellipse
                val phase = index * 120f
                val rad = ((orbitAngle + phase) * PI / 180.0)
                val ex = center.x + (rx * cos(rad)).toFloat()
                val ey = center.y + (ry * sin(rad)).toFloat()
// Electron halo
                drawCircle(
                    color = ringColor.copy(alpha = 0.45f),
                    radius = (7.dp.toPx() + 4.dp.toPx() * smoothAudio),
                    center = Offset(ex, ey)
                )
// Electron bright center
                drawCircle(
                    color = Color.White,
                    radius = 3.5.dp.toPx(),
                    center = Offset(ex, ey)
                )
            }
        }
// 4. Central Voice-Reactive Nucleus
        val coreRadius = 15.dp.toPx() + (12.dp.toPx() * smoothAudio)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White,
                    primaryColor,
                    secondaryColor
                ),
                center = center,
                radius = coreRadius
            ),
            radius = coreRadius,
            center = center
        )
    }
}