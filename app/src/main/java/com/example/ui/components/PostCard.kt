package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Mood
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
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralWarm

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
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    var showReactionPicker by remember { mutableStateOf(false) }

    val reactionCounts = remember(post.userReactions) {
        post.userReactions.values.groupingBy { it }.eachCount()
    }
    val totalReactions = post.userReactions.size
    val myReactionKey = post.userReactions[currentUserId]
    val myReaction = SngineReaction.fromKey(myReactionKey)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("post_card_${post.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (post.pinned || post.boosted || !post.published || post.postType == "reel" || post.postType == "video") {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (post.pinned) {
                        StatusBadgePill(Icons.Filled.PushPin, "Pinned", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                    }
                    if (post.boosted) {
                        StatusBadgePill(Icons.Filled.Campaign, "Boosted", CoralWarm, CoralWarm.copy(alpha = 0.14f))
                    }
                    if (!post.published) {
                        StatusBadgePill(Icons.Filled.Schedule, "Scheduled", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiaryContainer)
                    }
                    if (post.postType == "reel") {
                        StatusBadgePill(Icons.Filled.Movie, "Reel", BrandIndigo, BrandIndigo.copy(alpha = 0.12f))
                    } else if (post.postType == "video") {
                        StatusBadgePill(Icons.Filled.PlayCircle, "Watch", BrandIndigo, BrandIndigo.copy(alpha = 0.12f))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    fullName = post.authorName,
                    avatarUrl = post.authorAvatar,
                    online = false,
                    size = 44.dp,
                    onClick = { onAuthorClick(post.authorId) }
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleMedium,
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
                            text = "at ${post.location}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Post options")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (isSaved) "Remove from Saved" else "Save Post") },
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
                                text = { Text("Delete Post") },
                                leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("Report Post") },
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

            if (post.postType == "colored" && post.text.isNotBlank()) {
                val (startColor, endColor) = patternGradientColors(post.patternId)
                val patternRes = patternDrawableByIndex(post.patternId)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 170.dp)
                        .clip(RoundedCornerShape(16.dp))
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
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                if (post.text.isNotBlank()) {
                    HighlightedSocialText(
                        text = post.text,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (post.mediaUrl.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    if (post.postType == "reel" || post.postType == "video") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayCircle,
                                    contentDescription = "Media clip",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (post.postType == "reel") "Reel Attachment" else "Video Attachment",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = post.mediaUrl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        AsyncImage(
                            model = post.mediaUrl,
                            contentDescription = "Post media",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp, max = 300.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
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
                                    ReactionBadgeImage(key = key, size = 20.dp)
                                }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$totalReactions",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (post.commentsCount > 0) {
                            Text(
                                text = "${post.commentsCount} comments",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable(onClick = onOpenComments)
                            )
                        }
                        if (post.sharesCount > 0) {
                            Text(
                                text = "${post.sharesCount} shares",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showReactionPicker) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SngineReaction.entries.forEach { reaction ->
                            IconButton(
                                onClick = {
                                    onReact(reaction.key)
                                    showReactionPicker = false
                                },
                                modifier = Modifier.testTag("react_${reaction.key}_${post.id}")
                            ) {
                                ReactionBadgeImage(key = reaction.key, size = 28.dp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = { onReact(myReaction?.key ?: SngineReaction.LIKE.key) },
                            onLongClick = { showReactionPicker = !showReactionPicker }
                        )
                        .testTag("react_button_${post.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (myReaction != null) {
                        ReactionBadgeImage(key = myReaction.key, size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = myReaction.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(myReaction.colorHex),
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Mood,
                            contentDescription = "React",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "React",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = { showReactionPicker = !showReactionPicker },
                    modifier = Modifier.testTag("reaction_picker_toggle_${post.id}")
                ) {
                    Text(
                        text = if (showReactionPicker) "×" else "+",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenComments)
                        .testTag("comment_button_${post.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Comment",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onShare)
                        .testTag("share_button_${post.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Share",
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
                        contentDescription = if (isSaved) "Saved" else "Save post",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
        }
    }
}

@Composable
private fun HighlightedSocialText(text: String, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val annotated = remember(text, primary) {
        buildAnnotatedString {
            val tokens = Regex("(#\\w+|@\\w+)")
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
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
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
                text = if (hasVoted) "$totalVotes total votes" else "$totalVotes total votes · Tap an option to vote",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
