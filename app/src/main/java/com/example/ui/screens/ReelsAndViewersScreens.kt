package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.data.model.PostItem
import com.example.data.model.StoryItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.ReactionBadgeImage
import com.example.ui.components.SngineReaction
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.components.parseColorHex
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.extractYoutubeVideoId
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed

@OptIn(UnstableApi::class)
@Composable
fun ExoVideoPlayerSurface(
    mediaUrl: String,
    isActive: Boolean,
    muted: Boolean,
    showControls: Boolean,
    resizeCrop: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isBuffering by remember(mediaUrl) { mutableStateOf(true) }

    val exoPlayer = remember(mediaUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(mediaUrl))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }

    LaunchedEffect(exoPlayer, isActive, muted) {
        exoPlayer.volume = if (muted) 0f else 1f
        exoPlayer.playWhenReady = isActive
        if (isActive && exoPlayer.playbackState == Player.STATE_IDLE) {
            exoPlayer.prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = showControls
                    resizeMode = if (resizeCrop) {
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    } else {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                view.player = exoPlayer
                view.useController = showControls
            },
            modifier = Modifier.fillMaxSize()
        )
        if (isBuffering) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YoutubeEmbedPlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val embedHtml = remember(videoId) {
        """
        <html><body style="margin:0;padding:0;background:#000;">
        <iframe width="100%" height="100%"
          src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0"
          frameborder="0"
          allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
          allowfullscreen></iframe>
        </body></html>
        """.trimIndent()
    }
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                setBackgroundColor(android.graphics.Color.BLACK)
                loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "utf-8", null)
            }
        },
        modifier = modifier
    )
}

/**
 * Facebook-grade swipeable Reels VerticalPager with account details, follow, 6 reactions, comments, share & save.
 */
@Composable
fun ReelsScreen(
    reels: List<PostItem>,
    currentUserId: String,
    followingIds: List<String>,
    savedPostIds: List<String>,
    initialPostId: String? = null,
    onBack: () -> Unit,
    onOpenCreateReel: () -> Unit,
    onOpenAuthor: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onReact: (PostItem, String) -> Unit,
    onOpenComments: (PostItem) -> Unit,
    onShare: (PostItem) -> Unit,
    onToggleSave: (String) -> Unit
) {
    val strings = LocalStrings.current
    var muted by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (reels.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize()) {
                LuxuryWaveHeader(minHeight = 96.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                        }
                        Text(strings.reelsTitle, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        IconButton(onClick = onOpenCreateReel) {
                            Icon(Icons.Filled.Add, contentDescription = strings.createReel, tint = Color.White)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EmptyStateCard(
                            icon = Icons.Filled.Movie,
                            title = strings.noReelsYet,
                            subtitle = strings.noReelsSubtitle
                        )
                        Button(
                            onClick = onOpenCreateReel,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                            modifier = Modifier.heightIn(min = 50.dp).testTag("reels_create_first_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.createReel)
                        }
                    }
                }
            }
        } else {
            val initialIdx = remember(reels, initialPostId) {
                if (initialPostId.isNullOrBlank()) 0
                else reels.indexOfFirst { it.id == initialPostId }.coerceAtLeast(0)
            }
            val pagerState = rememberPagerState(initialPage = initialIdx, pageCount = { reels.size })

            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val reel = reels[page]
                val isCurrentPage = pagerState.currentPage == page
                val ytId = extractYoutubeVideoId(reel.mediaUrl)
                val isFollowing = reel.authorId in followingIds
                val isSaved = reel.id in savedPostIds
                val myReaction = SngineReaction.fromKey(reel.userReactions[currentUserId])
                var showReactionBar by remember(reel.id) { mutableStateOf(false) }

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        ytId != null -> {
                            YoutubeEmbedPlayer(
                                videoId = ytId,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        reel.mediaUrl.isNotBlank() -> {
                            ExoVideoPlayerSurface(
                                mediaUrl = reel.mediaUrl,
                                isActive = isCurrentPage,
                                muted = muted,
                                showControls = false,
                                resizeCrop = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(BrandBlue, Color(0xFF0A1931), CrimsonRed))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = reel.text,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(32.dp)
                                )
                            }
                        }
                    }

                    // Bottom Gradient Scrim
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                )
                            )
                    )

                    // Right/End Vertical Engagement Rail
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 12.dp, bottom = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { showReactionBar = !showReactionBar },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .testTag("reel_react_${reel.id}")
                            ) {
                                if (myReaction != null) {
                                    ReactionBadgeImage(key = myReaction.key, size = 26.dp)
                                } else {
                                    Icon(Icons.Outlined.ThumbUp, contentDescription = strings.react, tint = Color.White)
                                }
                            }
                            Text(
                                text = "${reel.userReactions.size}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { onOpenComments(reel) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .testTag("reel_comment_${reel.id}")
                            ) {
                                Icon(Icons.Filled.ChatBubbleOutline, contentDescription = strings.comment, tint = Color.White)
                            }
                            Text(
                                text = "${reel.commentsCount}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { onShare(reel) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .testTag("reel_share_${reel.id}")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = strings.share, tint = Color.White)
                            }
                            Text(
                                text = "${reel.sharesCount}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = { onToggleSave(reel.id) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .testTag("reel_save_${reel.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = strings.savePost,
                                tint = if (isSaved) CrimsonRed else Color.White
                            )
                        }

                        IconButton(
                            onClick = { muted = !muted },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                contentDescription = "Audio",
                                tint = Color.White
                            )
                        }
                    }

                    // Bottom Author Info + Caption
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, end = 86.dp, bottom = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedVisibility(visible = showReactionBar) {
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = Color.Black.copy(alpha = 0.78f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SngineReaction.entries.forEach { reaction ->
                                        IconButton(
                                            onClick = {
                                                onReact(reel, reaction.key)
                                                showReactionBar = false
                                            }
                                        ) {
                                            ReactionBadgeImage(key = reaction.key, size = 26.dp)
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatar(
                                fullName = reel.authorName,
                                avatarUrl = reel.authorAvatar,
                                size = 42.dp,
                                onClick = { onOpenAuthor(reel.authorId) }
                            )
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = reel.authorName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { onOpenAuthor(reel.authorId) }
                                    )
                                    VerifiedAndProBadges(verified = reel.authorVerified, proPackage = "")
                                }
                            }
                            if (reel.authorId != currentUserId) {
                                OutlinedButton(
                                    onClick = { onToggleFollow(reel.authorId) },
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = if (isFollowing) strings.followingUser else strings.followUser,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                        if (reel.text.isNotBlank()) {
                            Text(
                                text = reel.text,
                                color = Color.White.copy(alpha = 0.94f),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Floating Top Bar over Reels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = strings.reelsTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = onOpenCreateReel,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CrimsonRed)
                        .testTag("reels_top_add_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.createReel, tint = Color.White)
                }
            }
        }
    }
}

/**
 * Standalone full-screen Video / YouTube Player screen like Facebook Watch player.
 */
@Composable
fun VideoViewerScreen(
    post: PostItem,
    currentUserId: String,
    isSaved: Boolean,
    onBack: () -> Unit,
    onOpenAuthor: (String) -> Unit,
    onReact: (String) -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onToggleSave: () -> Unit
) {
    val strings = LocalStrings.current
    val ytId = extractYoutubeVideoId(post.mediaUrl)
    val myReaction = SngineReaction.fromKey(post.userReactions[currentUserId])

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("video_viewer_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
            }
            UserAvatar(
                fullName = post.authorName,
                avatarUrl = post.authorAvatar,
                size = 38.dp,
                onClick = { onOpenAuthor(post.authorId) }
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(post.authorName, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    VerifiedAndProBadges(verified = post.authorVerified, proPackage = "")
                }
                Text(strings.videoPlayerTitle, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            }
        }

        // Player Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when {
                ytId != null -> {
                    YoutubeEmbedPlayer(
                        videoId = ytId,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                post.mediaUrl.isNotBlank() -> {
                    ExoVideoPlayerSurface(
                        mediaUrl = post.mediaUrl,
                        isActive = true,
                        muted = false,
                        showControls = true,
                        resizeCrop = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Text(post.text, color = Color.White, modifier = Modifier.padding(24.dp))
                }
            }
        }

        // Caption + Luxury Engagement Footer
        Surface(
            color = Color(0xFF0D1522),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (post.text.isNotBlank()) {
                    Text(
                        text = post.text,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { onReact(myReaction?.key ?: "like") }) {
                        if (myReaction != null) {
                            ReactionBadgeImage(key = myReaction.key, size = 24.dp)
                        } else {
                            Icon(Icons.Filled.ThumbUp, contentDescription = strings.reactionLike, tint = Color.White)
                        }
                    }
                    IconButton(onClick = onOpenComments) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = strings.comment, tint = Color.White)
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = strings.share, tint = Color.White)
                    }
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = strings.savePost,
                            tint = if (isSaved) CrimsonRed else Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Standalone Full-Screen Zoomable Image Viewer with Pinch + Double-Tap zoom & engagement actions.
 */
@Composable
fun ImageViewerScreen(
    post: PostItem,
    currentUserId: String,
    isSaved: Boolean,
    onBack: () -> Unit,
    onReact: (String) -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onToggleSave: () -> Unit
) {
    val strings = LocalStrings.current
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val myReaction = SngineReaction.fromKey(post.userReactions[currentUserId])

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        AsyncImage(
            model = post.mediaUrl,
            contentDescription = strings.imageViewerTitle,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (scale > 1.2f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                scale = 2.5f
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 4.5f)
                        if (scale > 1f) {
                            offset = Offset(offset.x + pan.x, offset.y + pan.y)
                        } else {
                            offset = Offset.Zero
                        }
                    }
                }
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        )

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("image_viewer_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(post.authorName, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(strings.zoomHint, color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
            }
        }

        // Bottom Bar
        Surface(
            color = Color.Black.copy(alpha = 0.72f),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (post.text.isNotBlank()) {
                    Text(
                        text = post.text,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { onReact(myReaction?.key ?: "like") }) {
                        if (myReaction != null) ReactionBadgeImage(key = myReaction.key, size = 24.dp)
                        else Icon(Icons.Filled.ThumbUp, contentDescription = strings.reactionLike, tint = Color.White)
                    }
                    IconButton(onClick = onOpenComments) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = strings.comment, tint = Color.White)
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = strings.share, tint = Color.White)
                    }
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = strings.savePost,
                            tint = if (isSaved) CrimsonRed else Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-Screen Luxury Story Viewer
 */
@Composable
fun StoryViewerScreen(
    story: StoryItem,
    onBack: () -> Unit,
    onPrev: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null
) {
    val strings = LocalStrings.current
    val bg = parseColorHex(story.bgColorHex, BrandBlue)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bg, Color(0xFF0A1931), Color.Black)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (story.mediaUrl.isNotBlank()) {
            AsyncImage(
                model = story.mediaUrl,
                contentDescription = story.authorName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        }

        // Tap left/right zones for prev/next
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(enabled = onPrev != null) { onPrev?.invoke() }
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable(enabled = onNext != null) { onNext?.invoke() }
            )
        }

        // Top Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Brush.horizontalGradient(listOf(Color.White, CrimsonRed)))
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                UserAvatar(fullName = story.authorName, avatarUrl = story.authorAvatar, size = 40.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(story.authorName, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${story.viewerIds.size} مشاهدة", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (story.text.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.5f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = story.text,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }
}
