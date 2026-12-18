package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.PostComment
import com.example.data.model.PostItem
import com.example.data.model.UserPublic
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.LuxuryWaveLoadingBar
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.components.meritDrawable
import com.example.ui.components.parseColorHex
import com.example.ui.components.patternGradientColors
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.extractYoutubeVideoId
import com.example.ui.i18n.youtubeThumbnailUrl
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen luxury Post, Reel, Video, YouTube, Poll & Colored composer.
 * Replaces bottom sheets/dialogs with a complete dedicated page.
 */
@Composable
fun CreatePostScreen(
    currentUser: UserPublic,
    initialMode: String = "text",
    maxPostLength: Int = 5000,
    onBack: () -> Unit,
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
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()

    var postType by remember(initialMode) { mutableStateOf(initialMode) }
    var text by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var feeling by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var privacy by remember { mutableStateOf("public") }
    var patternId by remember { mutableLongStateOf(1L) }
    var scheduleHours by remember { mutableIntStateOf(0) }
    var isImportingMedia by remember { mutableStateOf(false) }
    val pollOptions = remember { mutableStateListOf("", "") }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                isImportingMedia = true
                delay(550)
                mediaUrl = uri.toString()
                if (postType == "text") postType = "photo"
                isImportingMedia = false
            }
        }
    }

    val detectedYtId = extractYoutubeVideoId(mediaUrl)
    val ytThumb = youtubeThumbnailUrl(mediaUrl)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 98.dp) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("create_post_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Text(
                    text = strings.createPostTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.size(48.dp))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Author & Privacy
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(fullName = currentUser.fullName, avatarUrl = currentUser.avatarUrl, size = 46.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(currentUser.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("public" to "Public", "friends" to strings.friendsFilter, "only_me" to "Private")) { (key, label) ->
                            FilterChip(selected = privacy == key, onClick = { privacy = key }, label = { Text(label) })
                        }
                    }
                }
            }

            // Mode Picker
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val modes = listOf(
                    "text" to "Text",
                    "photo" to strings.addPhotoBtn,
                    "video" to strings.addVideoBtn,
                    "reel" to strings.addReelBtn,
                    "youtube" to strings.addYoutubeBtn,
                    "poll" to strings.addPollBtn,
                    "colored" to strings.coloredPostBtn
                )
                items(modes) { (key, label) ->
                    FilterChip(
                        selected = postType == key,
                        onClick = { postType = key },
                        label = { Text(label) },
                        modifier = Modifier.testTag("composer_mode_$key")
                    )
                }
            }

            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= maxPostLength) text = it },
                label = { Text(strings.whatsOnYourMind) },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("publisher_text_input")
            )

            // Colored Background Patterns
            if (postType == "colored") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (1L..5L).forEach { idx ->
                        val (s, e) = patternGradientColors(idx)
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(s, e)))
                                .border(
                                    width = if (patternId == idx) 3.dp else 1.dp,
                                    color = if (patternId == idx) CrimsonRed else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { patternId = idx }
                        )
                    }
                }
            }

            // YouTube Studio Card
            if (postType == "youtube") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, Color(0xFFFF0000).copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.PlayCircleFilled, contentDescription = null, tint = Color(0xFFFF0000))
                            Text(strings.addYoutubeBtn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = mediaUrl,
                            onValueChange = { mediaUrl = it },
                            label = { Text(strings.youtubeLinkLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("youtube_url_input")
                        )
                        if (detectedYtId != null && ytThumb != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                Text(strings.youtubePreviewReady, style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                            }
                            AsyncImage(
                                model = ytThumb,
                                contentDescription = strings.youtubePreviewReady,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }
                }
            }

            // Photo / Video / Reel Import Studio
            if (postType in listOf("photo", "video", "reel")) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val visualType = when (postType) {
                                    "photo" -> ActivityResultContracts.PickVisualMedia.ImageOnly
                                    "video", "reel" -> ActivityResultContracts.PickVisualMedia.VideoOnly
                                    else -> ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                }
                                mediaPicker.launch(PickVisualMediaRequest(visualType))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (postType == "reel") CrimsonRed else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("pick_media_button")
                        ) {
                            Icon(
                                if (postType == "photo") Icons.Filled.PhotoLibrary else Icons.Filled.UploadFile,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.pickFromDevice)
                        }

                        if (isImportingMedia) {
                            LuxuryWaveLoadingBar(label = strings.importingVideoLabel)
                        }

                        OutlinedTextField(
                            value = mediaUrl,
                            onValueChange = { mediaUrl = it },
                            label = { Text(strings.pasteVideoUrl) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("media_url_input")
                        )

                        if (mediaUrl.isNotBlank()) {
                            if (postType == "photo") {
                                AsyncImage(
                                    model = mediaUrl,
                                    contentDescription = "Preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = BrandBlue.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Movie, contentDescription = null, tint = BrandBlue)
                                        Text(
                                            text = mediaUrl,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Poll Builder
            if (postType == "poll") {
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
                    TextButton(onClick = { pollOptions.add("") }) { Text("+ Option") }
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

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.scheduleBtn, style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(0 to "Now", 1 to "+1h", 6 to "+6h", 24 to "+24h")) { (hrs, label) ->
                        FilterChip(selected = scheduleHours == hrs, onClick = { scheduleHours = hrs }, label = { Text(label) })
                    }
                }
            }

            val canPublish = text.isNotBlank() || mediaUrl.isNotBlank() ||
                (postType == "poll" && pollOptions.count { it.isNotBlank() } >= 2)

            Button(
                onClick = {
                    val scheduledMillis = if (scheduleHours > 0) System.currentTimeMillis() + scheduleHours * 3600L * 1000L else 0L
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
                    onBack()
                },
                enabled = canPublish,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("publish_post_button")
            ) {
                Text(strings.publishPost, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Full-Screen Story Creator
 */
@Composable
fun CreateStoryScreen(
    onBack: () -> Unit,
    onCreateStory: (text: String, mediaUrl: String, bgColorHex: String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var text by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var selectedHex by remember { mutableStateOf("#1565C0") }
    val palette = listOf("#1565C0", "#D32F2F", "#0D47A1", "#1E88E5", "#2DCE89", "#172B4D")

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) mediaUrl = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Text(strings.addStory, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Story Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(parseColorHex(selectedHex), Color(0xFF0A1931)))),
                contentAlignment = Alignment.Center
            ) {
                if (mediaUrl.isNotBlank()) {
                    AsyncImage(model = mediaUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                if (text.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.45f), modifier = Modifier.padding(16.dp)) {
                        Text(text, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(14.dp))
                    }
                }
            }

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(strings.whatsOnYourMind) },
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
                    Text(strings.pickFromDevice)
                }
                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = { Text("URL") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                palette.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(parseColorHex(hex))
                            .border(
                                width = if (selectedHex == hex) 3.dp else 1.dp,
                                color = if (selectedHex == hex) CrimsonRed else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedHex = hex }
                    )
                }
            }
            Button(
                onClick = {
                    onCreateStory(text, mediaUrl, selectedHex)
                    onBack()
                },
                enabled = text.isNotBlank() || mediaUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Text(strings.publishPost, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Full-Screen Send Merit Screen
 */
@Composable
fun SendMeritScreen(
    recipients: List<UserPublic>,
    remainingBalance: Long,
    onBack: () -> Unit,
    onSend: (receiver: UserPublic, category: String, points: Long, note: String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val categories = listOf("Collaboration", "Integrity", "Quality", "Respect")
    var selectedUser by remember { mutableStateOf(recipients.firstOrNull()) }
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var points by remember { mutableLongStateOf(1L) }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Text(strings.sendMeritBtn, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text("${strings.merits}: $remainingBalance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            if (recipients.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recipients, key = { it.userId }) { user ->
                        FilterChip(selected = selectedUser?.userId == user.userId, onClick = { selectedUser = user }, label = { Text(user.fullName) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            leadingIcon = { Image(painter = painterResource(id = meritDrawable(cat)), contentDescription = null, modifier = Modifier.size(18.dp)) },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1L, 2L, 3L, 5L).forEach { amt ->
                        FilterChip(selected = points == amt, onClick = { points = amt }, enabled = amt <= remainingBalance, label = { Text("+$amt") })
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(strings.whatsOnYourMind) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        selectedUser?.let {
                            onSend(it, selectedCategory, points, note)
                            onBack()
                        }
                    },
                    enabled = selectedUser != null && remainingBalance >= points,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) { Text(strings.sendMeritBtn, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

/**
 * Full-Screen Report Target Screen
 */
@Composable
fun ReportTargetScreen(
    targetLabel: String,
    onBack: () -> Unit,
    onSubmit: (String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var reason by remember { mutableStateOf("") }
    val presets = listOf("Spam or misleading", "Harassment or hate", "Inappropriate content", "Scam / fraud")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Text(strings.reportPost, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Flag, contentDescription = null, tint = CrimsonRed)
                Text(targetLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { p ->
                    FilterChip(selected = reason == p, onClick = { reason = p }, label = { Text(p) })
                }
            }
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text(strings.reportPost) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onSubmit(reason.trim())
                    onBack()
                },
                enabled = reason.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.confirmBtn, fontWeight = FontWeight.Bold) }
        }
    }
}

/**
 * Full-Screen Comments Screen
 */
@Composable
fun CommentsScreen(
    post: PostItem?,
    comments: List<PostComment>,
    currentUserId: String,
    onBack: () -> Unit,
    onAddComment: (String) -> Unit,
    onLikeComment: (PostComment) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Text("${strings.commentsTitle} (${comments.size})", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        if (post != null && post.text.isNotBlank()) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(post.authorName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(post.text, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                }
            }
            HorizontalDivider()
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (comments.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.Send,
                        title = strings.commentsTitle,
                        subtitle = strings.writeComment
                    )
                }
            } else {
                items(comments, key = { it.id }) { comment ->
                    val liked = currentUserId in comment.likedBy
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        UserAvatar(fullName = comment.authorName, avatarUrl = comment.authorAvatar, size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(comment.authorName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(formatTimestamp(comment.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(comment.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        IconButton(onClick = { onLikeComment(comment) }) {
                            Icon(
                                imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = strings.reactionLove,
                                tint = if (liked) CrimsonRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(strings.writeComment) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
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
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
