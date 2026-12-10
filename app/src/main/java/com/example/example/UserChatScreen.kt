package com.example.example // Package declaration for chat module

import androidx.activity.compose.rememberLauncherForActivityResult // Imports activity result launcher API
import androidx.activity.result.contract.ActivityResultContracts // Imports standard activity result contracts (GetContent, TakePicturePreview)
import androidx.annotation.DrawableRes // Annotation for drawable resource IDs
import androidx.compose.animation.* // Imports Jetpack Compose animation visibility APIs
import androidx.compose.animation.core.* // Imports core animation builders like tween and spring
import androidx.compose.foundation.BorderStroke // Defines border stroke properties
import androidx.compose.foundation.background // Modifier to apply background color
import androidx.compose.foundation.layout.* // Imports layout modifiers like fillMaxSize and padding
import androidx.compose.foundation.lazy.LazyColumn // Efficient lazy vertical scrolling list
import androidx.compose.foundation.lazy.items // Extension to render list items in LazyColumn
import androidx.compose.foundation.shape.CircleShape // Defines circular clipping shapes
import androidx.compose.foundation.shape.RoundedCornerShape // Defines rounded corner shapes
import androidx.compose.material.icons.Icons // Material icons collection holder
import androidx.compose.material.icons.outlined.Person // Outlined person icon for user avatar
import androidx.compose.material3.* // Imports Material 3 design components
import androidx.compose.runtime.* // Imports Compose runtime state management functions
import androidx.compose.ui.Alignment // Alignment configuration for layouts
import androidx.compose.ui.Modifier // Modifier to decorate UI elements
import androidx.compose.ui.draw.clip // Clips composable content to specified shape
import androidx.compose.ui.draw.rotate // Rotates composable content by degrees
import androidx.compose.ui.graphics.Color // Color representation class
import androidx.compose.ui.res.painterResource // Loads drawable image resources
import androidx.compose.ui.text.font.FontWeight // Font weight specifications
import androidx.compose.ui.tooling.preview.Preview // Enables Android Studio Compose Previews
import androidx.compose.ui.unit.dp // Density-independent pixel unit
import androidx.compose.ui.unit.sp // Scaled pixel unit for text
import com.example.example.ui.theme.ExampleTheme // Project theme wrapper

data class ChatMessage( // Data model representing an individual chat message item
    val text: String, // Message body text content
    val isUser: Boolean // Flag indicating whether the message belongs to the user or assistant
)

@Composable
fun UserChatboxScreen( // Root composable for the user chatbox interface
    modifier: Modifier = Modifier, // Modifier for layout customization
    onOpenVoiceScreen: () -> Unit = {} // Callback to navigate to voice screen
) {
    var messageText by remember { mutableStateOf("") } // State tracking text input box value
    var showAttachmentOptions by remember { mutableStateOf(false) } // State tracking visibility of attachment options row

    val messages = remember { // Reactive list of chat messages
        mutableStateListOf(
            ChatMessage("Hi! What can I help you with today?", isUser = false),
            ChatMessage("I'd like to explore the available categories.", isUser = true),
            ChatMessage("Of course. You can ask about food, events, school, and more.", isUser = false),
            ChatMessage("Let's start with events.", isUser = true)
        )
    }

    val filePickerLauncher = rememberLauncherForActivityResult( // Activity launcher for picking document files
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) { // Checks if valid file URI was returned
            val fileName = uri.lastPathSegment ?: "File" // Extracts file name or defaults to "File"
            messages.add(ChatMessage("Attached File: $fileName", isUser = true)) // Appends attachment message to chat list
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult( // Activity launcher for picking gallery images
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) { // Checks if valid image URI was returned
            val imageName = uri.lastPathSegment ?: "Image" // Extracts image name or defaults to "Image"
            messages.add(ChatMessage("Attached Image: $imageName", isUser = true)) // Appends attachment message to chat list
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult( // Activity launcher for capturing camera preview photos
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) { // Checks if photo bitmap was captured successfully
            messages.add(ChatMessage("Captured Photo", isUser = true)) // Appends camera message to chat list
        }
    }

    Scaffold( // Scaffold structuring top bar, bottom bar, and chat content area
        modifier = modifier,
        containerColor = Color(0xFFFAFAFC),
        topBar = { ChatTopBar() }, // Top navigation header bar
        bottomBar = {
            ChatBottomSection( // Bottom chat input bar and expandable attachments
                messageText = messageText,
                onMessageChange = { messageText = it },
                showOptions = showAttachmentOptions,
                onToggleOptions = { showAttachmentOptions = !showAttachmentOptions },
                onSendClick = {
                    if (messageText.isNotBlank()) { // Validates non-blank message text before sending
                        messages.add(ChatMessage(messageText.trim(), isUser = true)) // Adds user message to chat list
                        messageText = "" // Clears input box text
                    }
                },
                onVoiceClick = onOpenVoiceScreen, // Triggers navigation to Voice Detect screen
                onFileClick = {
                    showAttachmentOptions = false // Hides attachment options
                    filePickerLauncher.launch("*/*") // Launches system file picker
                },
                onImageClick = {
                    showAttachmentOptions = false // Hides attachment options
                    imagePickerLauncher.launch("image/*") // Launches system image picker
                },
                onCameraClick = {
                    showAttachmentOptions = false // Hides attachment options
                    cameraLauncher.launch(null) // Launches camera capture preview intent
                }
            )
        }
    ) { innerPadding ->
        LazyColumn( // Scrollable list displaying chat message bubbles
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(messages) { message -> // Iterates through each chat message item
                ChatBubble(message = message) // Renders chat message bubble
            }
        }
    }
}

@Composable
fun ChatTopBar( // Top header bar composable with profile info and hamburger menu
    onHistoryClick: () -> Unit = {},
    onSettingClick: () -> Unit = {},
    onSupportClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) } // State tracking dropdown menu expansion

    Column(modifier = Modifier.background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box( // User profile avatar icon container
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEF1F8)),
                contentAlignment = Alignment.Center
            ) {
                Icon( // Person icon inside avatar circle
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "User Profile",
                    tint = Color(0xFF2B4C8C)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) { // User name and subtitle title info
                Text(
                    text = "John Wick",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = "John",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }

            Box { // Container hosting hamburger button and dropdown popup menu
                Surface(
                    onClick = { menuExpanded = true }, // Opens dropdown menu when clicked
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF3F4F6),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon( // Hamburger menu icon drawable
                            painter = painterResource(id = R.drawable.hamburger),
                            contentDescription = "Menu",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                DropdownMenu( // Popup dropdown menu with 4 options
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color.White, RoundedCornerShape(16.dp))
                ) {
                    DropdownMenuItem( // History menu option
                        text = { Text("History", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937)) },
                        leadingIcon = { Icon(painter = painterResource(id = R.drawable.history), contentDescription = "History", tint = Color.Unspecified, modifier = Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onHistoryClick() }
                    )
                    DropdownMenuItem( // Setting menu option
                        text = { Text("Setting", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937)) },
                        leadingIcon = { Icon(painter = painterResource(id = R.drawable.setting), contentDescription = "Setting", tint = Color.Unspecified, modifier = Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onSettingClick() }
                    )
                    DropdownMenuItem( // Support menu option
                        text = { Text("Support", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937)) },
                        leadingIcon = { Icon(painter = painterResource(id = R.drawable.support), contentDescription = "Support", tint = Color.Unspecified, modifier = Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onSupportClick() }
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                    DropdownMenuItem( // Logout menu option (styled in red)
                        text = { Text("Logout", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFFEF4444)) },
                        leadingIcon = { Icon(painter = painterResource(id = R.drawable.loggouticon), contentDescription = "Logout", tint = Color.Unspecified, modifier = Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onLogoutClick() }
                    )
                }
            }
        }
        HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)
    }
}

@Composable
fun ChatBubble(message: ChatMessage) { // Renders individual message bubble aligned left or right
    val bubbleColor = if (message.isUser) Color(0xFFDDE3F8) else Color(0xFFF1F3F6) // Color tint based on sender
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart // Alignment based on sender

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text( // Message body text content
                text = message.text,
                color = Color(0xFF1F2937),
                fontSize = 15.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
fun ChatBottomSection( // Bottom chat section containing expandable attachments and input bar
    messageText: String,
    onMessageChange: (String) -> Unit,
    showOptions: Boolean,
    onToggleOptions: () -> Unit,
    onSendClick: () -> Unit,
    onVoiceClick: () -> Unit = {},
    onFileClick: () -> Unit = {},
    onImageClick: () -> Unit = {},
    onCameraClick: () -> Unit = {}
) {
    val plusRotation by animateFloatAsState( // Animates plus button rotation on click
        targetValue = if (showOptions) 45f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "plusRotation"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)

        AnimatedVisibility( // Expandable horizontal row of attachment options (File, Image, Camera)
            visible = showOptions,
            enter = fadeIn(tween(250)) + expandVertically(tween(250)) + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut(tween(200)) + shrinkVertically(tween(200)) + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AttachmentChip(
                    drawableRes = R.drawable.file,
                    label = "File",
                    onClick = onFileClick,
                    modifier = Modifier.weight(1f)
                )
                AttachmentChip(
                    drawableRes = R.drawable.images,
                    label = "Image",
                    onClick = onImageClick,
                    modifier = Modifier.weight(1f)
                )
                AttachmentChip(
                    drawableRes = R.drawable.camera,
                    label = "Camera",
                    onClick = onCameraClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row( // Main chat input bottom bar
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface( // Plus (+) attachment toggle button
                onClick = onToggleOptions,
                shape = CircleShape,
                color = Color(0xFFEEF1F8),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.plusicon),
                        contentDescription = "Toggle Attachments",
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(plusRotation)
                    )
                }
            }

            OutlinedTextField( // Text input box with microphone voice button
                value = messageText,
                onValueChange = onMessageChange,
                placeholder = {
                    Text(
                        text = "Type a message...",
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                },
                trailingIcon = {
                    IconButton(onClick = onVoiceClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.microphone),
                            contentDescription = "Voice Input",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF3F4F6),
                    unfocusedContainerColor = Color(0xFFF3F4F6),
                    focusedBorderColor = Color(0xFF2B4C8C),
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Surface( // Send button
                onClick = onSendClick,
                shape = CircleShape,
                color = Color(0xFF2B4C8C),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.send),
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AttachmentChip( // Reusable chip component for File, Image, and Camera options
    @DrawableRes drawableRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = drawableRes),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E293B)
            )
        }
    }
}

@Preview(showBackground = true) // Android Studio preview annotation
@Composable
fun UserChatboxScreenPreview() { // Preview composable function
    ExampleTheme {
        UserChatboxScreen()
    }
}
