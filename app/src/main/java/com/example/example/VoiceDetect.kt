package com.example.example // Defines the package name for the source file

import android.os.Bundle // Imports Bundle for activity lifecycle state
import androidx.activity.ComponentActivity // Base class for Jetpack Compose activities
import androidx.activity.compose.setContent // Extension function to set Compose content
import androidx.activity.enableEdgeToEdge // Enables edge-to-edge system window display
import androidx.compose.animation.animateColorAsState // Animates color changes smoothly
import androidx.compose.animation.core.* // Imports core animation builders like tween and spring
import androidx.compose.foundation.Canvas // Composable for custom 2D drawing
import androidx.compose.foundation.background // Modifier to set background color or brush
import androidx.compose.foundation.layout.* // Imports layout modifiers like fillMaxSize and padding
import androidx.compose.foundation.shape.CircleShape // Defines circular clipping shapes
import androidx.compose.foundation.shape.RoundedCornerShape // Defines rounded corner shapes
import androidx.compose.material3.* // Imports Material 3 design components
import androidx.compose.runtime.* // Imports Compose runtime state management functions
import androidx.compose.ui.Alignment // Alignment configuration for layouts
import androidx.compose.ui.Modifier // Modifier to decorate UI elements
import androidx.compose.ui.geometry.Offset // 2D coordinate representation
import androidx.compose.ui.graphics.Brush // Gradient brush definitions
import androidx.compose.ui.graphics.Color // Color representation class
import androidx.compose.ui.res.painterResource // Loads image/drawable resources
import androidx.compose.ui.text.font.FontWeight // Font weight specifications
import androidx.compose.ui.tooling.preview.Preview // Enables Android Studio Compose Previews
import androidx.compose.ui.unit.dp // Density-independent pixel unit
import androidx.compose.ui.unit.sp // Scaled pixel unit for text
import com.example.example.ui.theme.ExampleTheme // Project theme wrapper
import kotlin.math.PI // Mathematical constant Pi
import kotlin.math.cos // Cosine function
import kotlin.math.sin // Sine function
import kotlin.random.Random // Random number generator for particles

class VoiceDetect : ComponentActivity() { // Main activity class for voice detection screen
    override fun onCreate(savedInstanceState: Bundle?) { // Activity lifecycle onCreate callback
        super.onCreate(savedInstanceState) // Calls superclass onCreate
        enableEdgeToEdge() // Enables edge-to-edge drawing
        setContent { // Sets the Compose UI content view
            ExampleTheme { // Applies the Material 3 app theme
                var currentScreen by remember { mutableStateOf("chat") } // State tracking current active screen ("chat" or "voice")

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding -> // Root scaffold matching screen dimensions
                    if (currentScreen == "chat") { // Conditional check for chat screen
                        UserChatboxScreen( // Renders chatbox interface
                            modifier = Modifier.padding(innerPadding), // Applies scaffold inner padding
                            onOpenVoiceScreen = { currentScreen = "voice" } // Callback to switch to voice screen
                        )
                    } else { // Otherwise renders voice detect screen
                        VoiceScreen( // Renders voice atom particle screen
                            modifier = Modifier.padding(innerPadding), // Applies scaffold inner padding
                            onClose = { currentScreen = "chat" } // Callback to return to chat screen
                        )
                    }
                }
            }
        }
    }
}

enum class VoiceState { // Enum representing assistant voice states
    Listening, // Resting / waiting state
    Speaking // Active voice wave state
}

private data class Particle( // Data model representing an individual glowing atom particle
    val initialAngle: Float, // Starting angle in radians
    val initialRadiusRatio: Float, // Initial radius positioning ratio
    val sizeDp: Float, // Radius size in density-independent pixels
    val alpha: Float, // Transparency opacity level
    val speed: Float, // Orbital movement speed multiplier
    val radialOffsetPhase: Float, // Wave displacement phase offset
    val color: Color // Particle color tint
)

@Composable
fun VoiceScreen( // Composable function for the voice detection screen
    modifier: Modifier = Modifier, // Modifier for layout customization
    onClose: () -> Unit = {} // Callback invoked when close button is clicked
) {
    var voiceState by remember { mutableStateOf(VoiceState.Speaking) } // State for voice state (Speaking vs Listening)

    var elapsedSeconds by remember { mutableFloatStateOf(0f) } // Monotonically increasing time tracker

    LaunchedEffect(Unit) { // Coroutine launched once to drive frame clock
        var lastTimeNanos = 0L // Stores previous frame timestamp in nanoseconds
        while (true) { // Infinite animation loop
            withFrameNanos { frameTimeNanos -> // Receives exact vsync frame timestamp
                if (lastTimeNanos != 0L) { // Checks if previous frame exists
                    val deltaSeconds = (frameTimeNanos - lastTimeNanos) / 1_000_000_000f // Calculates elapsed delta in seconds
                    elapsedSeconds += deltaSeconds // Accumulates total elapsed time
                }
                lastTimeNanos = frameTimeNanos // Updates last frame timestamp
            }
        }
    }

    val voicePulse = (sin(elapsedSeconds * 4.5f) + 1f) / 2f // Generates smooth oscillating pulse factor
    val targetAmplitude = if (voiceState == VoiceState.Speaking) (0.35f + 0.60f * voicePulse) else 0.05f // Determines target wave amplitude
    val animatedAmplitude by animateFloatAsState( // Animates amplitude changes with spring physics
        targetValue = targetAmplitude,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "catchVoiceAmplitude"
    )

    val animatedSpeedMult by animateFloatAsState( // Animates particle speed transition between states
        targetValue = if (voiceState == VoiceState.Speaking) 0.60f else 0.12f,
        animationSpec = tween(600),
        label = "speedMult"
    )

    val glowColorCenter by animateColorAsState( // Animates center radial glow color
        targetValue = if (voiceState == VoiceState.Speaking) Color(0x66B4CBEF) else Color(0x33B4CBEF),
        animationSpec = tween(500),
        label = "glowCenter"
    )

    val glowColorOuter by animateColorAsState( // Animates outer radial glow color
        targetValue = if (voiceState == VoiceState.Speaking) Color(0x33DBE8FA) else Color(0x10DBE8FA),
        animationSpec = tween(500),
        label = "glowOuter"
    )

    val particles = remember { // Pre-generates particle collection stored across recompositions
        val random = Random(42) // Fixed random seed for deterministic particle layout
        val particleColors = listOf( // Palette of blue and white atom color shades
            Color(0xFF2563EB),
            Color(0xFF3B82F6),
            Color(0xFF4F7DCC),
            Color(0xFF60A5FA),
            Color(0xFF7EA5E6),
            Color(0xFF93C5FD)
        )
        List(8500) { // Generates 8500 glowing atom particles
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

    Box( // Root container box filling available space with light background
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
    ) {
        Box( // Top header container with status bar padding
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text( // Centered title text ("Voice Detect")
                text = "Voice Detect",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                letterSpacing = 4.sp,
                modifier = Modifier.align(Alignment.Center)
            )

            IconButton( // Top-right close button
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(42.dp)
                    .background(Color(0xFFEFF4FA), RoundedCornerShape(12.dp))
            ) {
                Icon( // Close icon drawable
                    painter = painterResource(id = R.drawable.closeicon),
                    contentDescription = "Close",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Box( // Center container hosting the particle atom canvas and status text
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .size(350.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) { // Custom drawing canvas for particles and glow
                val center = Offset(size.width / 2f, size.height / 2f) // Center coordinate of canvas
                val maxRadius = size.minDimension / 2f // Maximum radius boundary
                val innerRadius = maxRadius * 0.42f // Inner radius boundary for particle field
                val outerRadius = maxRadius * 0.95f // Outer radius boundary for particle field

                drawCircle( // Draws soft ambient radial glow backdrop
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

                particles.forEach { p -> // Iterates through each of the 8500 atom particles
                    val angle = p.initialAngle + (elapsedSeconds * p.speed * animatedSpeedMult) // Calculates current orbital angle

                    val harmonicWave1 = sin(angle * 3f + elapsedSeconds * 3.5f + p.radialOffsetPhase) // First harmonic wave component
                    val harmonicWave2 = cos(angle * 5f - elapsedSeconds * 2.2f) // Second harmonic wave component
                    val harmonicWave3 = sin(angle * 8f + elapsedSeconds * 1.8f) // Third harmonic wave component
                    val combinedWave = (harmonicWave1 + harmonicWave2 * 0.4f + harmonicWave3 * 0.2f) * (22.dp.toPx() * animatedAmplitude) // Combined sound-reactive wave offset

                    val zDepth = sin(angle * 2f + elapsedSeconds * p.speed * 0.5f) // Simulated Z-depth rotation coordinate
                    val depthScale = 0.82f + 0.36f * ((zDepth + 1f) / 2f) // Depth perspective scale factor

                    val baseRadius = innerRadius + (outerRadius - innerRadius) * p.initialRadiusRatio // Base radius positioning
                    val r = (baseRadius + combinedWave) * (if (voiceState == VoiceState.Speaking) 1.05f else 0.88f) // Final calculated radius
                    val x = center.x + r * cos(angle) // X coordinate on canvas
                    val y = center.y + r * sin(angle) // Y coordinate on canvas

                    drawCircle( // Draws individual glowing atom particle circle
                        color = p.color.copy(alpha = (p.alpha * depthScale).coerceIn(0f, 1f)),
                        radius = (p.sizeDp.dp.toPx() * depthScale),
                        center = Offset(x, y)
                    )
                }
            }

            Text( // Center status text ("Speaking" or "Listening")
                text = if (voiceState == VoiceState.Speaking) "Speaking" else "Listening",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )
        }

        Column( // Bottom control section container
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton( // Action toggle button for pause/speak
                onClick = {
                    voiceState = if (voiceState == VoiceState.Speaking) VoiceState.Listening else VoiceState.Speaking
                },
                modifier = Modifier
                    .size(64.dp)
                    .background(Color(0xFF2558D8), CircleShape)
            ) {
                Icon( // Action button icon drawable (pauseicon or microphone)
                    painter = painterResource(
                        id = if (voiceState == VoiceState.Speaking) R.drawable.pauseicon else R.drawable.microphone
                    ),
                    contentDescription = if (voiceState == VoiceState.Speaking) "Pause" else "Speak",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text( // Action button text label ("Pause" or "Speak")
                text = if (voiceState == VoiceState.Speaking) "Pause" else "Speak",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF5B6B7C)
            )
        }
    }
}

@Preview(showBackground = true) // Android Studio preview annotation
@Composable
fun VoiceScreenPreview() { // Preview composable function
    ExampleTheme { // Applies theme to preview
        VoiceScreen() // Renders VoiceScreen preview
    }
}
