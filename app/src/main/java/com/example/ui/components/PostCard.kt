package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.PostItem
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.extractYoutubeVideoId
import com.example.ui.i18n.youtubeThumbnailUrl
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PostCard(
    post: PostItem,
    currentUserId: String,
    isSaved: Boolean,
    onAuthorClick: (String) -> Unit,
    onReact: (String) -> Unit,
    onVotePoll: (Int) -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onToggleSave: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onOpenMedia: (PostItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var showMenu by remember { mutableStateOf(false) }
    var showReactionPicker by remember { mutableStateOf(false) }
    var isTextExpanded by remember(post.id) { mutableStateOf(false) }

    val reactionCounts = remember(post.userReactions) {
        post.userReactions.values.groupingBy { it }.eachCount()
    }
    val totalReactions = post.userReactions.size
    val myReactionKey = post.userReactions[currentUserId]
    val myReaction = SngineReaction.fromKey(myReactionKey)

    val isYoutube = post.postType == "youtube" || extractYoutubeVideoId(post.mediaUrl) != null
    val isVideoOrReel = post.postType == "reel" || post.postType == "video" || isYoutube

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("post_card_${post.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (post.pinned || post.boosted || !post.published || post.postType == "reel" || post.postType == "video" || isYoutube) {
                Row(
                    modifier = Modifier.padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.pinned) {
                        StatusBadgePill(Icons.Filled.PushPin, "مثبت", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                    }
                    if (post.boosted) {
                        StatusBadgePill(Icons.Filled.Campaign, "مموّل", CrimsonRed, CrimsonRed.copy(alpha = 0.14f))
                    }
                    if (!post.published) {
                        StatusBadgePill(Icons.Filled.Schedule, strings.scheduleBtn, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiaryContainer)
                    }
                    if (post.postType == "reel") {
                        StatusBadgePill(Icons.Filled.Movie, strings.addReelBtn, BrandBlue, BrandBlue.copy(alpha = 0.12f))
                    } else if (isYoutube) {
                        StatusBadgePill(Icons.Filled.OndemandVideo, strings.addYoutubeBtn, CrimsonRed, CrimsonRed.copy(alpha = 0.12f))
                    } else if (post.postType == "video") {
                        StatusBadgePill(Icons.Filled.PlayCircle, strings.addVideoBtn, BrandBlue, BrandBlue.copy(alpha = 0.12f))
                    }
                }
            }

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    fullName = post.authorName,
                    avatarUrl = post.authorAvatar,
                    online = false,
                    size = 46.dp,
                    onClick = { onAuthorClick(post.authorId) }
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { onAuthorClick(post.authorId) }
                        )
                        VerifiedAndProBadges(verified = post.authorVerified, proPackage = "")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = formatTimestamp(post.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Icon(
                            imageVector = when (post.privacy) {
                                "friends" -> Icons.Filled.Group
                                "only_me" -> Icons.Filled.Lock
                                else -> Icons.Filled.Public
                            },
                            contentDescription = post.privacy,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        if (post.feeling.isNotBlank()) {
                            Text(
                                text = "· ${post.feeling}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (post.location.isNotBlank()) {
                        Text(
                            text = post.location,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Options")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (isSaved) strings.savedPost else strings.savePost) },
                            leadingIcon = {
                                Icon(
                                    if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                showMenu = false
                                onToggleSave()
                            }
                        )
                        if (post.authorId == currentUserId) {
                            DropdownMenuItem(
                                text = { Text(strings.deleteBtn) },
                                leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text(strings.reportPost) },
                                leadingIcon = { Icon(Icons.Filled.Flag, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onReport()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Post Body
            if (post.postType == "colored" && post.text.isNotBlank()) {
                val (startColor, endColor) = patternGradientColors(post.patternId)
                val patternRes = patternDrawableByIndex(post.patternId)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 175.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(startColor, endColor))),
                    contentAlignment = Alignment.Center
                ) {
                    if (patternRes != null) {
                        Image(
                            painter = painterResource(id = patternRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.25f,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Text(
                        text = post.text,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                if (post.text.isNotBlank()) {
                    val isLong = post.text.length > 180 || post.text.lines().size > 4
                    val displayedText = if (isLong && !isTextExpanded) {
                        post.text.take(180).trimEnd() + "..."
                    } else {
                        post.text
                    }
                    HighlightedSocialText(
                        text = displayedText,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isLong) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isTextExpanded) strings.showLess else strings.readMore,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isTextExpanded = !isTextExpanded }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("read_more_${post.id}")
                        )
                    }
                }

                if (post.mediaUrl.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    if (isVideoOrReel) {
                        val ytThumb = youtubeThumbnailUrl(post.mediaUrl)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0A2E6E), BrandBlue, CrimsonRed.copy(alpha = 0.8f))
                                    )
                                )
                                .clickable { onOpenMedia(post) }
                                .testTag("post_video_card_${post.id}")
                        ) {
                            if (ytThumb != null) {
                                AsyncImage(
                                    model = ytThumb,
                                    contentDescription = strings.openVideoPlayer,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.34f))
                            )
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(if (isYoutube) CrimsonRed else MaterialTheme.colorScheme.primary)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = strings.openVideoPlayer,
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.Black.copy(alpha = 0.6f)
                                ) {
                                    Text(
                                        text = when {
                                            post.postType == "reel" -> strings.openReelViewer
                                            isYoutube -> "YouTube · ${strings.openVideoPlayer}"
                                            else -> strings.openVideoPlayer
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenMedia(post) }
                                .testTag("post_image_card_${post.id}")
                        ) {
                            AsyncImage(
                                model = post.mediaUrl,
                                contentDescription = strings.openImageViewer,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 190.dp, max = 320.dp)
                            )
                        }
                    }
                }

                if (post.postType == "poll" && post.pollOptions.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    PostPollBlock(
                        options = post.pollOptions,
                        votes = post.pollVotes,
                        hasVoted = currentUserId in post.pollVoterIds,
                        onVote = onVotePoll
                    )
                }
            }

            // Summary Stats Row
            if (totalReactions > 0 || post.commentsCount > 0 || post.sharesCount > 0) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (totalReactions > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((-4).dp)
                        ) {
                            reactionCounts.entries
                                .sortedByDescending { it.value }
                                .take(3)
                                .forEach { (key, _) ->
                                    ReactionBadgeImage(key = key, size = 21.dp)
                                }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$totalReactions",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (post.commentsCount > 0) {
                            Text(
                                text = "${post.commentsCount} ${strings.comment}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable(onClick = onOpenComments)
                            )
                        }
                        if (post.sharesCount > 0) {
                            Text(
                                text = "${post.sharesCount} ${strings.share}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Animated Luxury 6-Reaction Popup Bar
            AnimatedVisibility(
                visible = showReactionPicker,
                enter = fadeIn() + scaleIn(initialScale = 0.85f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                exit = fadeOut() + scaleOut(targetScale = 0.9f)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SngineReaction.entries.forEach { reaction ->
                            val isSelected = myReaction == reaction
                            val scale by animateFloatAsState(
                                targetValue = if (isSelected) 1.18f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "react_scale_${reaction.key}"
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onReact(reaction.key)
                                        showReactionPicker = false
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .scale(scale)
                                    .testTag("react_${reaction.key}_${post.id}")
                            ) {
                                ReactionBadgeImage(key = reaction.key, size = 28.dp)
                                Text(
                                    text = reaction.localizedLabel(strings),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(reaction.colorHex),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(4.dp))

            // Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tap opens/toggles 6-reaction luxury picker OR quick-likes, long-press toggles picker cleanly
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .combinedClickable(
                            onClick = { showReactionPicker = !showReactionPicker },
                            onLongClick = { showReactionPicker = true }
                        )
                        .testTag("react_button_${post.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (myReaction != null) {
                        ReactionBadgeImage(key = myReaction.key, size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = myReaction.localizedLabel(strings),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(myReaction.colorHex),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.ThumbUp,
                            contentDescription = strings.reactionLike,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.reactionLike,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenComments)
                        .testTag("comment_button_${post.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = strings.comment,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.comment,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onShare)
                        .testTag("share_button_${post.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = strings.share,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.share,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("save_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isSaved) strings.savedPost else strings.savePost,
                        tint = if (isSaved) CrimsonRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    container: Color
) {
    Surface(shape = RoundedCornerShape(8.dp), color = container) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HighlightedSocialText(text: String, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val annotated = remember(text, primary) {
        buildAnnotatedString {
            val tokens = Regex("(#\\S+|@\\S+)")
            var lastIndex = 0
            for (match in tokens.findAll(text)) {
                if (match.range.first > lastIndex) append(text.substring(lastIndex, match.range.first))
                withStyle(SpanStyle(color = primary, fontWeight = FontWeight.SemiBold)) {
                    append(match.value)
                }
                lastIndex = match.range.last + 1
            }
            if (lastIndex < text.length) append(text.substring(lastIndex))
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

@Composable
private fun PostPollBlock(
    options: List<String>,
    votes: List<Long>,
    hasVoted: Boolean,
    onVote: (Int) -> Unit
) {
    val totalVotes = votes.sum().coerceAtLeast(0L)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val count = votes.getOrElse(idx) { 0L }
                val fraction = if (totalVotes > 0L) count.toFloat() / totalVotes.toFloat() else 0f
                val animatedFraction by animateFloatAsState(targetValue = fraction, label = "poll_bar")

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .clickable(enabled = !hasVoted) { onVote(idx) }
                ) {
                    if (hasVoted) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .fillMaxWidth(animatedFraction)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (hasVoted) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (hasVoted) {
                            Text(
                                text = "${(fraction * 100).toInt()}% ($count)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            Text(
                text = "$totalVotes صوت",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
