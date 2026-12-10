package com.example.example

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.example.ui.theme.ExampleTheme

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

@Composable
fun UserChatboxScreen(
    modifier: Modifier = Modifier,
    onOpenVoiceScreen: () -> Unit = {}
) {
    var messageText by remember { mutableStateOf("") }
    var showAttachmentOptions by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            ChatMessage("Hi! What can I help you with today?", isUser = false),
            ChatMessage("I'd like to explore the available categories.", isUser = true),
            ChatMessage("Of course. You can ask about food, events, school, and more.", isUser = false),
            ChatMessage("Let's start with events.", isUser = true)
        )
    }

    // Activity result launcher for picking document files
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val fileName = uri.lastPathSegment ?: "File"
            messages.add(ChatMessage("Attached File: $fileName", isUser = true))
        }
    }

    // Activity result launcher for picking gallery images
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val imageName = uri.lastPathSegment ?: "Image"
            messages.add(ChatMessage("Attached Image: $imageName", isUser = true))
        }
    }

    // Activity result launcher for capturing a photo via camera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            messages.add(ChatMessage("Captured Photo", isUser = true))
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color(0xFFFAFAFC),
        topBar = { ChatTopBar() },
        bottomBar = {
            ChatBottomSection(
                messageText = messageText,
                onMessageChange = { messageText = it },
                showOptions = showAttachmentOptions,
                onToggleOptions = { showAttachmentOptions = !showAttachmentOptions },
                onSendClick = {
                    if (messageText.isNotBlank()) {
                        messages.add(ChatMessage(messageText.trim(), isUser = true))
                        messageText = ""
                    }
                },
                onVoiceClick = onOpenVoiceScreen,
                onFileClick = {
                    showAttachmentOptions = false
                    filePickerLauncher.launch("*/*")
                },
                onImageClick = {
                    showAttachmentOptions = false
                    imagePickerLauncher.launch("image/*")
                },
                onCameraClick = {
                    showAttachmentOptions = false
                    cameraLauncher.launch(null)
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(messages) { message ->
                ChatBubble(message = message)
            }
        }
    }
}

@Composable
fun ChatTopBar(
    onHistoryClick: () -> Unit = {},
    onSettingClick: () -> Unit = {},
    onSupportClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left User Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEF1F8)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "User Profile",
                    tint = Color(0xFF2B4C8C)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Subtitle
            Column(modifier = Modifier.weight(1f)) {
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

            // Right Hamburger Menu Button with Dropdown Popup
            Box {
                Surface(
                    onClick = { menuExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF3F4F6),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.hamburger),
                            contentDescription = "Menu",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color.White, RoundedCornerShape(16.dp))
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "History",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.history),
                                contentDescription = "History",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onHistoryClick()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Setting",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.setting),
                                contentDescription = "Setting",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onSettingClick()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Support",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.support),
                                contentDescription = "Support",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onSupportClick()
                        }
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Logout",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFEF4444)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.loggouticon),
                                contentDescription = "Logout",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onLogoutClick()
                        }
                    )
                }
            }
        }
        HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val bubbleColor = if (message.isUser) Color(0xFFDDE3F8) else Color(0xFFF1F3F6)
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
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
fun ChatBottomSection(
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
    val plusRotation by animateFloatAsState(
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

        // Expandable Horizontal Row of 3 Attachment Options (File, Image, Camera)
        AnimatedVisibility(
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Animated Plus (+) Toggle Button
            Surface(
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

            // Text Input Box with Microphone Drawable Icon
            OutlinedTextField(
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

            // Send Button with Send Drawable Icon
            Surface(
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
fun AttachmentChip(
    @DrawableRes drawableRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = drawableRes),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2B4C8C)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UserChatboxScreenPreview() {
    ExampleTheme {
        UserChatboxScreen()
    }
}
