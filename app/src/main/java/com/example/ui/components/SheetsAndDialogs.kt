package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.PostComment
import com.example.data.model.PostItem
import com.example.data.model.StoryItem
import com.example.data.model.UserPublic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostPublisherSheet(
    currentUser: UserPublic,
    initialMode: String = "text",
    maxPostLength: Int = 5000,
    onDismiss: () -> Unit,
    onPublish: (
        postType: String,
        text: String,
        mediaUrl: String,
        patternId: Long,
        feeling: String,
        location: String,
        privacy: String,
        pollOptions: List<String>,
        scheduledForMillis: Long
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var postType by remember { mutableStateOf(initialMode) }
    var text by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var feeling by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var privacy by remember { mutableStateOf("public") }
    var patternId by remember { mutableLongStateOf(1L) }
    var scheduleHours by remember { mutableIntStateOf(0) }
    val pollOptions = remember { mutableStateListOf("", "") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            mediaUrl = uri.toString()
            if (postType == "text") postType = "photo"
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Create Post", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close publisher")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(fullName = currentUser.fullName, avatarUrl = currentUser.avatarUrl, size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(currentUser.fullName, style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("public" to "Public", "friends" to "Friends", "only_me" to "Only Me")) { (key, label) ->
                            FilterChip(
                                selected = privacy == key,
                                onClick = { privacy = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val modes = listOf(
                    "text" to "Text",
                    "photo" to "Photo",
                    "reel" to "Reel",
                    "video" to "Video",
                    "poll" to "Poll",
                    "colored" to "Colored"
                )
                items(modes) { (key, label) ->
                    FilterChip(
                        selected = postType == key,
                        onClick = { postType = key },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= maxPostLength) text = it },
                label = {
                    Text(
                        when (postType) {
                            "poll" -> "Poll question"
                            "reel" -> "Reel caption (#hashtags)"
                            "video" -> "Video description"
                            else -> "What's on your mind? #Hashtag @Mention"
                        }
                    )
                },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("publisher_text_input")
            )

            if (postType == "colored") {
                Text("Select Background Pattern", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (1L..5L).forEach { idx ->
                        val (s, e) = patternGradientColors(idx)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(s, e)))
                                .border(
                                    width = if (patternId == idx) 3.dp else 1.dp,
                                    color = if (patternId == idx) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { patternId = idx }
                        )
                    }
                }
            }

            if (postType == "photo" || postType == "reel" || postType == "video") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    if (postType == "photo") ActivityResultContracts.PickVisualMedia.ImageOnly
                                    else ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                )
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Media")
                    }
                    OutlinedTextField(
                        value = mediaUrl,
                        onValueChange = { mediaUrl = it },
                        label = { Text("Or Media URL") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (mediaUrl.isNotBlank() && postType == "photo") {
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = "Selected media preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }

            if (postType == "poll") {
                Text("Poll Options (up to 6)", style = MaterialTheme.typography.labelLarge)
                pollOptions.forEachIndexed { idx, value ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { pollOptions[idx] = it },
                        label = { Text("Option ${idx + 1}") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (pollOptions.size < 6) {
                    TextButton(onClick = { pollOptions.add("") }) {
                        Text("+ Add option")
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = feeling,
                    onValueChange = { feeling = it },
                    label = { Text("Feeling") },
                    leadingIcon = { Icon(Icons.Filled.Mood, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Schedule:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(0 to "Now", 1 to "+1h", 6 to "+6h", 24 to "+24h")) { (hrs, label) ->
                        FilterChip(
                            selected = scheduleHours == hrs,
                            onClick = { scheduleHours = hrs },
                            label = { Text(label) }
                        )
                    }
                }
            }

            val canPublish = text.isNotBlank() || mediaUrl.isNotBlank() ||
                (postType == "poll" && pollOptions.count { it.isNotBlank() } >= 2)

            Button(
                onClick = {
                    val scheduledMillis = if (scheduleHours > 0) {
                        System.currentTimeMillis() + scheduleHours * 3600L * 1000L
                    } else 0L
                    onPublish(
                        postType,
                        text,
                        mediaUrl,
                        if (postType == "colored") patternId else 0L,
                        feeling,
                        location,
                        privacy,
                        if (postType == "poll") pollOptions.toList() else emptyList(),
                        scheduledMillis
                    )
                    onDismiss()
                },
                enabled = canPublish,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("publish_post_button")
            ) {
                Text(if (scheduleHours > 0) "Schedule Post" else "Publish Now")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: PostItem,
    comments: List<PostComment>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit,
    onLikeComment: (PostComment) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 560.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Comments (${comments.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close comments")
                }
            }
            HorizontalDivider()
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (comments.isEmpty()) {
                    item {
                        Text(
                            "No comments yet. Be the first to reply.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                }
                items(comments, key = { it.id }) { comment ->
                    val liked = currentUserId in comment.likedBy
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        UserAvatar(
                            fullName = comment.authorName,
                            avatarUrl = comment.authorAvatar,
                            size = 36.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(comment.authorName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    Text(formatTimestamp(comment.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(comment.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        IconButton(onClick = { onLikeComment(comment) }) {
                            Icon(
                                imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like comment",
                                tint = if (liked) Color(0xFFF5365C) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a comment...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAddComment(draft.trim())
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send comment")
                }
            }
        }
    }
}

@Composable
fun StoryViewerDialog(
    stories: List<StoryItem>,
    initialIndex: Int,
    onViewed: (StoryItem) -> Unit,
    onDismiss: () -> Unit
) {
    var index by remember { mutableIntStateOf(initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0))) }
    val current = stories.getOrNull(index) ?: return

    LaunchedEffect(current.id) {
        onViewed(current)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val bg = parseColorHex(current.bgColorHex)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(bg, Color.Black)))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = { (index + 1).toFloat() / stories.size.toFloat() },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(fullName = current.authorName, avatarUrl = current.authorAvatar, size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(current.authorName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text("${formatTimestamp(current.createdAt)} · ${current.viewerIds.size} views", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close story", tint = Color.White)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (current.mediaUrl.isNotBlank()) {
                    AsyncImage(
                        model = current.mediaUrl,
                        contentDescription = "Story image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
                if (current.text.isNotBlank()) {
                    Text(
                        text = current.text,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { if (index > 0) index-- },
                    enabled = index > 0,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Previous", color = Color.White)
                }
                Button(
                    onClick = { if (index < stories.lastIndex) index++ else onDismiss() },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (index < stories.lastIndex) "Next" else "Done")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStorySheet(
    onDismiss: () -> Unit,
    onCreateStory: (text: String, mediaUrl: String, bgColorHex: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var selectedHex by remember { mutableStateOf("#5E72E4") }
    val palette = listOf("#5E72E4", "#825EE4", "#2DCE89", "#FB6340", "#F5365C", "#172B4D")

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) mediaUrl = uri.toString()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Publish 24h Story", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Story caption or thought") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Photo")
                }
                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = { Text("Photo URL") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Text("Background Gradient", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                palette.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(parseColorHex(hex))
                            .border(
                                width = if (selectedHex == hex) 3.dp else 1.dp,
                                color = if (selectedHex == hex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedHex = hex }
                    )
                }
            }
            Button(
                onClick = {
                    onCreateStory(text, mediaUrl, selectedHex)
                    onDismiss()
                },
                enabled = text.isNotBlank() || mediaUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text("Share Story")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun SendMeritDialog(
    recipients: List<UserPublic>,
    remainingBalance: Long,
    onDismiss: () -> Unit,
    onSend: (receiver: UserPublic, category: String, points: Long, note: String) -> Unit
) {
    val categories = listOf("Collaboration", "Integrity", "Quality", "Respect")
    var selectedUser by remember { mutableStateOf(recipients.firstOrNull()) }
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var points by remember { mutableLongStateOf(1L) }
    var note by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Send Merit Badge", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Text("Available balance: $remainingBalance merits", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)

                if (recipients.isEmpty()) {
                    Text("No other active members available yet.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text("Recipient", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recipients, key = { it.userId }) { user ->
                            FilterChip(
                                selected = selectedUser?.userId == user.userId,
                                onClick = { selectedUser = user },
                                label = { Text(user.fullName) }
                            )
                        }
                    }

                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(id = meritDrawable(cat)),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Text("Merits Amount", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1L, 2L, 3L, 5L).forEach { amt ->
                            FilterChip(
                                selected = points == amt,
                                onClick = { points = amt },
                                enabled = amt <= remainingBalance,
                                label = { Text("+$amt") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Appreciation note") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            selectedUser?.let {
                                onSend(it, selectedCategory, points, note)
                                onDismiss()
                            }
                        },
                        enabled = selectedUser != null && remainingBalance >= points,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Send Merit")
                    }
                }
            }
        }
    }
}

@Composable
fun ReportDialog(
    targetLabel: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    val presets = listOf("Spam or misleading", "Harassment or hate", "Inappropriate content", "Scam / fraud")

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Report $targetLabel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { p ->
                        FilterChip(selected = reason == p, onClick = { reason = p }, label = { Text(p) })
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Describe the issue") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            onSubmit(reason.trim())
                            onDismiss()
                        },
                        enabled = reason.trim().length >= 2,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Submit Report")
                    }
                }
            }
        }
    }
}
