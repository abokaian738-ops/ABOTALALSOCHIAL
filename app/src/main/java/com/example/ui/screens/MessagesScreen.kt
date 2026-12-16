package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Badge
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CallLogItem
import com.example.data.model.ChatMessageItem
import com.example.data.model.ConversationItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandIndigo

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessagesScreen(
    currentUser: UserPublic,
    mePrivate: UserPrivate?,
    allUsers: List<UserPublic>,
    conversations: List<ConversationItem>,
    activeConversationId: String?,
    activeMessages: List<ChatMessageItem>,
    callLogs: List<CallLogItem>,
    onOpenConversation: (ConversationItem) -> Unit,
    onCloseConversation: () -> Unit,
    onStartChatWithUser: (UserPublic) -> Unit,
    onSendMessage: (text: String, mediaUrl: String, voiceDurationSec: Long) -> Unit,
    onReactMessage: (ChatMessageItem, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onLogCall: (UserPublic, String) -> Unit
) {
    val activeConv = conversations.firstOrNull { it.id == activeConversationId }
    val blocked = mePrivate?.blockedIds ?: emptyList()

    if (activeConv != null) {
        BackHandler { onCloseConversation() }
        val peerId = activeConv.participantIds.firstOrNull { it != currentUser.userId }
        val peer = allUsers.firstOrNull { it.userId == peerId }
        val peerName = peer?.fullName ?: activeConv.participantNames[peerId] ?: "Conversation"

        var draft by remember { mutableStateOf("") }
        var mediaUrl by remember { mutableStateOf("") }
        var selectedMsgForActions by remember { mutableStateOf<ChatMessageItem?>(null) }

        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) mediaUrl = uri.toString()
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCloseConversation) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to inbox")
                    }
                    UserAvatar(fullName = peerName, avatarUrl = peer?.avatarUrl ?: "", online = peer?.online ?: false, size = 40.dp, showOnlineDot = true)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(peerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(if (peer?.online == true) "Active now" else "Offline", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (peer != null) {
                        IconButton(onClick = { onLogCall(peer, "audio") }) {
                            Icon(Icons.Filled.Call, contentDescription = "Audio call")
                        }
                        IconButton(onClick = { onLogCall(peer, "video") }) {
                            Icon(Icons.Filled.Videocam, contentDescription = "Video call")
                        }
                    }
                }
            }
            HorizontalDivider()

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(activeMessages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUser.userId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Column(horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isMine) BrandIndigo else MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.combinedClickable(
                                    onClick = {},
                                    onLongClick = { selectedMsgForActions = msg }
                                )
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    if (msg.deleted) {
                                        Text("Message removed", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    } else {
                                        if (msg.mediaUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = msg.mediaUrl,
                                                contentDescription = "Attachment",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .width(190.dp)
                                                    .height(130.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                            Spacer(Modifier.height(6.dp))
                                        }
                                        if (msg.voiceDurationSec > 0L) {
                                            Text("Voice note · ${msg.voiceDurationSec}s", color = if (isMine) Color.White else MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                                        }
                                        if (msg.text.isNotBlank()) {
                                            Text(msg.text, color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (msg.reactions.isNotEmpty()) {
                                    Text(msg.reactions.values.distinct().joinToString(" "), style = MaterialTheme.typography.labelSmall)
                                }
                                Text(formatTimestamp(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (isMine && peerId != null && peerId in activeConv.seenBy) {
                                    Icon(Icons.Filled.DoneAll, contentDescription = "Seen", tint = BrandIndigo, modifier = Modifier.padding(start = 2.dp))
                                }
                            }
                        }
                    }
                }
            }

            selectedMsgForActions?.let { target ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("👍", "❤️", "😂", "🔥").forEach { emoji ->
                                FilterChip(
                                    selected = target.reactions[currentUser.userId] == emoji,
                                    onClick = {
                                        onReactMessage(target, emoji)
                                        selectedMsgForActions = null
                                    },
                                    label = { Text(emoji) }
                                )
                            }
                        }
                        if (target.senderId == currentUser.userId && !target.deleted) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    onDeleteMessage(target.id)
                                    selectedMsgForActions = null
                                },
                                label = { Text("Delete") }
                            )
                        }
                    }
                }
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Attach photo")
                }
                IconButton(onClick = { onSendMessage("", "", 5L) }) {
                    Icon(Icons.Filled.Mic, contentDescription = "Send 5s voice marker")
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (mediaUrl.isNotBlank()) "Caption for attached photo..." else "Write a message...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("chat_message_input")
                )
                IconButton(
                    onClick = {
                        onSendMessage(draft, mediaUrl, 0L)
                        draft = ""
                        mediaUrl = ""
                    },
                    enabled = draft.isNotBlank() || mediaUrl.isNotBlank(),
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = BrandIndigo)
                }
            }
        }
        return
    }

    var inboxTab by remember { mutableIntStateOf(0) }
    val peers = allUsers.filter { it.userId != currentUser.userId && it.userId !in blocked }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = inboxTab) {
            Tab(selected = inboxTab == 0, onClick = { inboxTab = 0 }, text = { Text("Chats (${conversations.size})") })
            Tab(selected = inboxTab == 1, onClick = { inboxTab = 1 }, text = { Text("Calls (${callLogs.size})") })
        }

        if (inboxTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (peers.isNotEmpty()) {
                    item {
                        Text("Start New Chat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(peers, key = { it.userId }) { peer ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.clickable { onStartChatWithUser(peer) }
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        UserAvatar(fullName = peer.fullName, avatarUrl = peer.avatarUrl, online = peer.online, size = 32.dp, showOnlineDot = true)
                                        Spacer(Modifier.width(8.dp))
                                        Text(peer.fullName, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                if (conversations.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.ChatBubbleOutline,
                            title = "No conversations yet",
                            subtitle = "Pick a member above or from Explore -> People to start a real conversation."
                        )
                    }
                } else {
                    items(conversations, key = { it.id }) { conv ->
                        val peerId = conv.participantIds.firstOrNull { it != currentUser.userId }
                        val peer = allUsers.firstOrNull { it.userId == peerId }
                        val title = peer?.fullName ?: conv.participantNames[peerId] ?: conv.title.ifBlank { "Chat" }
                        val unread = currentUser.userId in conv.unreadFor

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth().clickable { onOpenConversation(conv) }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                UserAvatar(fullName = title, avatarUrl = peer?.avatarUrl ?: "", online = peer?.online ?: false, size = 48.dp, showOnlineDot = true)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(conv.lastMessage.ifBlank { "Tap to send a message" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (unread) Badge { Text("New") }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (callLogs.isEmpty()) {
                    item { EmptyStateCard(Icons.Filled.Call, "No call history", "Audio and video call logs initiated from chats appear here.") }
                } else {
                    items(callLogs, key = { it.id }) { call ->
                        val isCaller = call.callerId == currentUser.userId
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (call.callType == "video") Icons.Filled.Videocam else Icons.Filled.Call, contentDescription = null, tint = BrandIndigo)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (isCaller) "Outgoing to ${call.receiverName}" else "Incoming from ${call.callerName}", style = MaterialTheme.typography.titleMedium)
                                    Text("${call.callType.uppercase()} · ${call.status} · ${formatTimestamp(call.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
