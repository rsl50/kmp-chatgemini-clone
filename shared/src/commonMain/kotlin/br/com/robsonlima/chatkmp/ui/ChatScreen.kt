package br.com.robsonlima.chatkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.robsonlima.chatkmp.domain.model.Message
import br.com.robsonlima.chatkmp.domain.model.MessageRole
import br.com.robsonlima.chatkmp.presentation.state.ChatEvent
import br.com.robsonlima.chatkmp.presentation.state.ChatUiState
import org.koin.compose.viewmodel.koinViewModel
import br.com.robsonlima.chatkmp.presentation.viewmodel.ChatViewModel

// ──────────────────────────────────────────────────────────────────────────────
// Color palette (Gemini dark theme)
// ──────────────────────────────────────────────────────────────────────────────
private val SidebarBg = Color(0xFF202123)
private val ChatBg = Color(0xFF343541)
private val UserMsgBg = Color(0xFF444654)
private val AssistantMsgBg = Color(0xFF343541)
private val AccentGreen = Color(0xFF19C37D)
private val TextPrimary = Color(0xFFECECF1)
private val TextSecondary = Color(0xFF8E8EA0)
private val InputBg = Color(0xFF40414F)
private val BorderColor = Color(0xFF565869)

/**
 * Root chat composable for all platforms (Android, iOS, Desktop).
 *
 * Resolves [ChatViewModel] from Koin and delegates rendering to [ChatScreenContent].
 *
 * @param viewModel Injected by default via [org.koin.compose.viewmodel.koinViewModel].
 */
@Composable
fun ChatScreen(
    viewModel: ChatViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    ChatScreenContent(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}

/**
 * Stateless chat UI driven by [ChatUiState] and [ChatEvent].
 *
 * Use this overload in previews and tests; production code typically uses [ChatScreen].
 *
 * @param uiState Current MVI state to render.
 * @param onEvent Callback to dispatch intents to the ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreenContent(
    uiState: ChatUiState,
    onEvent: (ChatEvent) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size, uiState.streamingContent) {
        val count = uiState.messages.size + if (uiState.streamingContent.isNotEmpty()) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatBg)
    ) {
        // ── Top Bar ──────────────────────────────────────────────────────────
        TopAppBar(
            title = {
                Text(
                    "KMP Gemini Clone",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            },
            actions = {
                IconButton(onClick = { onEvent(ChatEvent.OnClearChat) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear chat", tint = TextSecondary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SidebarBg)
        )

        // ── Messages List ─────────────────────────────────────────────────────
        Box(modifier = Modifier.weight(1f)) {
            if (uiState.messages.isEmpty() && uiState.streamingContent.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(uiState.messages) { message ->
                        MessageBubble(message = message)
                    }
                    if (uiState.streamingContent.isNotEmpty()) {
                        item {
                            StreamingBubble(content = uiState.streamingContent)
                        }
                    }
                    if (uiState.isLoading && uiState.streamingContent.isEmpty()) {
                        item { TypingIndicator() }
                    }
                }
            }
        }

        // ── Error Banner ──────────────────────────────────────────────────────
        if (uiState.errorMessage != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF5C0000)
            ) {
                Text(
                    text = uiState.errorMessage,
                    color = Color(0xFFFF8080),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 13.sp
                )
            }
        }

        // ── Input Area ────────────────────────────────────────────────────────
        InputArea(
            input = uiState.currentInput,
            isLoading = uiState.isLoading,
            onInputChange = { onEvent(ChatEvent.OnInputChanged(it)) },
            onSend = { onEvent(ChatEvent.OnSendMessage) }
        )
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🤖", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "KMP Gemini Clone",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Powered by Google AI Studio (Gemini)",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Android • iOS • Desktop",
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MessageBubble(message: Message) {
    val isUser = message.role == MessageRole.USER
    val bgColor = if (isUser) UserMsgBg else AssistantMsgBg
    val align = if (isUser) Alignment.End else Alignment.Start

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            RoleAvatar(isUser = false)
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f, fill = false).widthIn(max = 680.dp)) {
            Text(
                text = message.content,
                color = TextPrimary,
                fontSize = 15.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily.Default
            )
        }
        if (isUser) {
            Spacer(Modifier.width(12.dp))
            RoleAvatar(isUser = true)
        }
    }
}

@Composable
private fun StreamingBubble(content: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AssistantMsgBg)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        RoleAvatar(isUser = false)
        Spacer(Modifier.width(12.dp))
        Text(
            text = content + "▌",
            color = TextPrimary,
            fontSize = 15.sp,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun TypingIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AssistantMsgBg)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoleAvatar(isUser = false)
        Spacer(Modifier.width(12.dp))
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = AccentGreen,
            strokeWidth = 2.dp
        )
    }
}

@Composable
private fun RoleAvatar(isUser: Boolean) {
    val bg = if (isUser) Color(0xFF5436DA) else AccentGreen
    val label = if (isUser) "U" else "AI"
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun InputArea(
    input: String,
    isLoading: Boolean,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SidebarBg,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp)),
                placeholder = {
                    Text("Send a message…", color = TextSecondary, fontSize = 14.sp)
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = InputBg,
                    unfocusedContainerColor = InputBg,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 5,
                enabled = !isLoading
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onSend,
                enabled = input.isNotBlank() && !isLoading,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (input.isNotBlank() && !isLoading) AccentGreen else BorderColor)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = if (input.isNotBlank() && !isLoading) Color.White else TextSecondary
                )
            }
        }
    }
}
