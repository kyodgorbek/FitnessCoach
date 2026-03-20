package com.yodgorbek.fitnesscoach.feature_chat.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.feature_chat.ui.components.TypingCursor
import com.yodgorbek.fitnesscoach.feature_chat.ui.components.TypingIndicator
import com.yodgorbek.fitnesscoach.feature_chat.viewmodel.ChatIntent
import com.yodgorbek.fitnesscoach.feature_chat.viewmodel.ChatViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(state.messages.size, state.isStreaming) {
        val target = state.messages.size + (if (state.isStreaming) 1 else 0)
        if (target > 0) listState.animateScrollToItem(target - 1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI Coach", style = MaterialTheme.typography.titleMedium)
                        Text("Powered by Groq · llama3-8b",
                             style = MaterialTheme.typography.labelSmall,
                             color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onIntent(ChatIntent.NewSession) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "New session")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            ChatInputBar(
                value           = inputText,
                isLoading       = state.isStreaming,
                isRecording     = state.isRecording,
                onValueChange   = { inputText = it },
                onSend = {
                    if (inputText.isNotBlank()) {
                        viewModel.onIntent(ChatIntent.SendMessage(inputText.trim()))
                        inputText = ""
                    }
                },
                onStartRecording = { viewModel.startRecording() },
                onStopRecording  = { viewModel.stopRecording() }
            )
        }
    ) { padding ->
        if (state.messages.isEmpty() && !state.isStreaming) {
            EmptyCoachPrompt(modifier = Modifier.padding(padding).fillMaxSize())
        } else {
            LazyColumn(
                state               = listState,
                modifier            = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding      = PaddingValues(vertical = 12.dp)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    ChatBubble(message = msg)
                }
                if (state.isStreaming) {
                    item {
                        if (state.streamingContent.isNotBlank()) {
                            ChatBubble(isUser = false, content = state.streamingContent, isStreaming = true)
                        } else {
                            AssistantTypingRow()
                        }
                    }
                }
            }
        }

        state.error?.let { error ->
            Snackbar(
                modifier = Modifier.padding(padding).padding(8.dp),
                action = { TextButton(onClick = { viewModel.onIntent(ChatIntent.ClearError) }) { Text("Dismiss") } }
            ) { Text(error) }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage? = null,
    isUser: Boolean       = message?.role == "user",
    content: String       = message?.content ?: "",
    isStreaming: Boolean  = false
) {
    val bubbleColor = if (isUser)
        MaterialTheme.colorScheme.primary
    else
        MaterialTheme.colorScheme.surfaceVariant

    val textColor = if (isUser)
        MaterialTheme.colorScheme.onPrimary
    else
        MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(
                    topStart    = 16.dp, topEnd    = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd   = if (isUser) 4.dp else 16.dp
                ))
                .background(bubbleColor)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Text(content, color = textColor, style = MaterialTheme.typography.bodyMedium)
                if (isStreaming) {
                    Spacer(Modifier.height(4.dp))
                    TypingCursor()
                }
            }
        }
    }
}

@Composable
fun AssistantTypingRow() {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) { TypingIndicator() }
    }
}

@Composable
fun EmptyCoachPrompt(modifier: Modifier = Modifier) {
    Column(
        modifier              = modifier,
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.Center
    ) {
        Icon(Icons.Default.FitnessCenter, contentDescription = null,
             modifier = Modifier.size(64.dp),
             tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        Spacer(Modifier.height(16.dp))
        Text("Your AI Fitness Coach", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("Ask about workouts, nutrition, or form tips",
             style = MaterialTheme.typography.bodyMedium,
             color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ChatInputBar(
    value: String,
    isLoading: Boolean,
    isRecording: Boolean,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit
) {
    Surface(shadowElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier             = Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalAlignment    = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value         = value,
                onValueChange = onValueChange,
                modifier      = Modifier.weight(1f),
                placeholder   = { Text(if (isRecording) "Listening…" else "Ask your coach…") },
                shape         = RoundedCornerShape(24.dp),
                maxLines      = 4,
                enabled       = !isLoading && !isRecording
            )

            // 🎙️ Mic Button / Send Button Logic
            if (value.isBlank() && !isLoading) {
                FilledIconButton(
                    onClick = { 
                        if (isRecording) onStopRecording() else onStartRecording()
                    },
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isRecording) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(if (isRecording) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = "Voice")
                }
            } else {
                FilledIconButton(
                    onClick = onSend,
                    enabled = value.isNotBlank() && !isLoading
                ) {
                    if (isLoading)
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp,
                                                 color = MaterialTheme.colorScheme.onPrimary)
                    else
                        Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}
