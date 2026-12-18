package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.firestore.UiState
import com.example.data.model.AdCampaignItem
import com.example.data.model.FriendRequestItem
import com.example.data.model.PostItem
import com.example.data.model.SiteSettings
import com.example.data.model.StoryItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.domain.FeedRankingEngine
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.components.parseColorHex
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldSuccess

@Composable
fun FeedScreen(
    currentUser: UserPublic,
    mePrivate: UserPrivate?,
    siteSettings: SiteSettings,
    allUsers: List<UserPublic>,
    friendRequests: List<FriendRequestItem>,
    postsState: UiState<List<PostItem>>,
    filteredPosts: List<PostItem>,
    stories: List<StoryItem>,
    activeAds: List<AdCampaignItem>,
    selectedFilter: String,
    searchQuery: String,
    onSelectFilter: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenPublisher: (String) -> Unit,
    onOpenStoryViewer: (Int) -> Unit,
    onOpenCreateStory: () -> Unit,
    onOpenSendMerit: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onSendFriendRequest: (UserPublic) -> Unit,
    onToggleFollow: (String) -> Unit,
    onReact: (PostItem, String) -> Unit,
    onVotePoll: (PostItem, Int) -> Unit,
    onOpenComments: (PostItem) -> Unit,
    onSharePost: (PostItem) -> Unit,
    onToggleSavePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (PostItem) -> Unit,
    onOpenMedia: (PostItem) -> Unit,
    onRecordAdClick: (AdCampaignItem) -> Unit
) {
    val strings = LocalStrings.current
    val uriHandler = LocalUriHandler.current
    val savedIds = mePrivate?.savedPostIds ?: emptyList()
    val pendingSentIds = remember(friendRequests, currentUser.userId) {
        friendRequests
            .filter { it.senderId == currentUser.userId && it.status == "pending" }
            .map { it.receiverId }
            .toSet()
    }
    val suggestedFriends = remember(currentUser, mePrivate, allUsers, pendingSentIds) {
        FeedRankingEngine.rankFriendSuggestions(
            candidates = allUsers,
            currentUser = currentUser,
            currentPrivate = mePrivate,
            pendingRequestUserIds = pendingSentIds
        ).take(12)
    }

    val filters = remember(siteSettings, strings) {
        buildList {
            add("all" to strings.allPostsFilter)
            add("friends" to strings.friendsFilter)
            if (siteSettings.reelsEnabled) add("reels" to strings.reelsFilter)
            add("youtube" to strings.youtubeFilter)
            if (siteSettings.watchEnabled) add("watch" to strings.watchNav)
            add("saved" to strings.savedPost)
            add("boosted" to "Boosted")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.smartFeedTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = strings.rankedByAbotalal,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(strings.whatsOnYourMind) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = strings.cancelBtn)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_search_input")
            )
        }

        if (siteSettings.storiesEnabled) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.storiesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item {
                            CreateStoryTile(label = strings.addStory, onClick = onOpenCreateStory)
                        }
                        itemsIndexed(stories, key = { _, item -> item.id }) { idx, story ->
                            StoryTile(
                                story = story,
                                isViewed = currentUser.userId in story.viewerIds,
                                onClick = { onOpenStoryViewer(idx) }
                            )
                        }
                    }
                }
            }
        }

        // Luxury Composer Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenPublisher("text") }
                            .padding(vertical = 4.dp)
                            .testTag("feed_quick_composer"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            fullName = currentUser.fullName,
                            avatarUrl = currentUser.avatarUrl,
                            online = true,
                            size = 44.dp,
                            showOnlineDot = true
                        )
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = strings.whatsOnYourMind,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Spacer(Modifier.height(8.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            LuxuryComposerButton(
                                icon = Icons.Filled.PhotoLibrary,
                                label = strings.addPhotoBtn,
                                tint = EmeraldSuccess
                            ) { onOpenPublisher("photo") }
                        }
                        item {
                            LuxuryComposerButton(
                                icon = Icons.Filled.Videocam,
                                label = strings.addVideoBtn,
                                tint = BrandBlue
                            ) { onOpenPublisher("video") }
                        }
                        if (siteSettings.reelsEnabled) {
                            item {
                                LuxuryComposerButton(
                                    icon = Icons.Filled.Movie,
                                    label = strings.addReelBtn,
                                    tint = CrimsonRed
                                ) { onOpenPublisher("reel") }
                            }
                        }
                        item {
                            LuxuryComposerButton(
                                icon = Icons.Filled.PlayCircleFilled,
                                label = strings.addYoutubeBtn,
                                tint = Color(0xFFFF0000)
                            ) { onOpenPublisher("youtube") }
                        }
                        item {
                            LuxuryComposerButton(
                                icon = Icons.Filled.Poll,
                                label = strings.addPollBtn,
                                tint = Color(0xFFE65100)
                            ) { onOpenPublisher("poll") }
                        }
                        item {
                            LuxuryComposerButton(
                                icon = Icons.Filled.Palette,
                                label = strings.coloredPostBtn,
                                tint = Color(0xFF6A1B9A)
                            ) { onOpenPublisher("colored") }
                        }
                        if (siteSettings.meritsEnabled) {
                            item {
                                LuxuryComposerButton(
                                    icon = Icons.Filled.WorkspacePremium,
                                    label = strings.sendMeritBtn,
                                    tint = BrandBlue,
                                    onClick = onOpenSendMerit
                                )
                            }
                        }
                    }
                }
            }
        }

        // Smart Friend Suggestions Carousel ("اقتراحات الأصدقاء")
        if (siteSettings.friendSuggestionsEnabled && suggestedFriends.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.friendSuggestionsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.mutualOrCityMatch,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(suggestedFriends, key = { it.userId }) { person ->
                            val isFollowing = person.userId in (mePrivate?.followingIds ?: emptyList())
                            val isRequested = person.userId in pendingSentIds
                            FriendSuggestionCard(
                                user = person,
                                isFollowing = isFollowing,
                                isRequested = isRequested,
                                addFriendLabel = if (isRequested) strings.friendAdded else strings.addFriend,
                                followLabel = if (isFollowing) strings.followingUser else strings.followUser,
                                onOpenProfile = { onOpenProfile(person.userId) },
                                onAddFriend = { onSendFriendRequest(person) },
                                onToggleFollow = { onToggleFollow(person.userId) }
                            )
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { (key, label) ->
                    val selected = selectedFilter == key
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("feed_filter_$key")
                    )
                }
            }
        }

        // Sponsored Campaign Banner
        if (siteSettings.adsEnabled && activeAds.isNotEmpty()) {
            item {
                val ad = activeAds.first()
                SponsoredCampaignCard(
                    ad = ad,
                    onOpen = {
                        onRecordAdClick(ad)
                        if (ad.targetUrl.startsWith("http", ignoreCase = true)) {
                            runCatching { uriHandler.openUri(ad.targetUrl) }
                        }
                    }
                )
            }
        }

        if (postsState is UiState.Loading && filteredPosts.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (postsState is UiState.Error && filteredPosts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.DynamicFeed,
                    title = strings.emptyFeedTitle,
                    subtitle = postsState.message
                )
            }
        } else if (filteredPosts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.DynamicFeed,
                    title = strings.emptyFeedTitle,
                    subtitle = strings.emptyFeedSubtitle
                )
            }
        } else {
            items(filteredPosts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    currentUserId = currentUser.userId,
                    isSaved = post.id in savedIds,
                    onAuthorClick = onOpenProfile,
                    onReact = { reactionKey -> onReact(post, reactionKey) },
                    onVotePoll = { idx -> onVotePoll(post, idx) },
                    onOpenComments = { onOpenComments(post) },
                    onShare = { onSharePost(post) },
                    onToggleSave = { onToggleSavePost(post.id) },
                    onDelete = { onDeletePost(post.id) },
                    onReport = { onReportPost(post) },
                    onOpenMedia = onOpenMedia
                )
            }
        }
    }
}

@Composable
private fun LuxuryComposerButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FriendSuggestionCard(
    user: UserPublic,
    isFollowing: Boolean,
    isRequested: Boolean,
    addFriendLabel: String,
    followLabel: String,
    onOpenProfile: () -> Unit,
    onAddFriend: () -> Unit,
    onToggleFollow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .width(190.dp)
            .clickable(onClick = onOpenProfile)
            .testTag("friend_suggestion_${user.userId}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UserAvatar(
                fullName = user.fullName,
                avatarUrl = user.avatarUrl,
                online = user.online,
                size = 56.dp,
                showOnlineDot = true
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                VerifiedAndProBadges(user.verified, user.proPackage)
            }
            val subText = listOfNotNull(
                user.city.takeIf { it.isNotBlank() },
                user.country.takeIf { it.isNotBlank() }
            ).joinToString(" · ").ifBlank { "@${user.username}" }
            Text(
                text = subText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Button(
                onClick = onAddFriend,
                enabled = !isRequested,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(addFriendLabel, maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = onToggleFollow,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(followLabel, maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun SponsoredCampaignCard(
    ad: AdCampaignItem,
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)
    ) {
        Column {
            if (ad.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = ad.imageUrl,
                    contentDescription = ad.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(170.dp)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${ad.ownerName} · Sponsored",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(ad.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (ad.description.isNotBlank()) {
                    Text(ad.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ad.targetAudience.ifBlank { ad.placement.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onOpen, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(ad.ctaLabel.ifBlank { "Learn More" })
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateStoryTile(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(BrandBlue, CrimsonRed))),
        modifier = Modifier
            .width(102.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("create_story_tile")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(BrandBlue, CrimsonRed))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = label, tint = Color.White)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StoryTile(
    story: StoryItem,
    isViewed: Boolean,
    onClick: () -> Unit
) {
    val bg = parseColorHex(story.bgColorHex, BrandBlue)
    Box(
        modifier = Modifier
            .width(102.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(bg, bg.copy(alpha = 0.72f), Color(0xFF0B1320))))
            .border(
                width = if (isViewed) 1.dp else 2.5.dp,
                brush = if (isViewed) Brush.linearGradient(listOf(Color.Gray, Color.Gray)) else Brush.linearGradient(listOf(BrandBlue, CrimsonRed)),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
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
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.65f))))
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            UserAvatar(
                fullName = story.authorName,
                avatarUrl = story.authorAvatar,
                size = 36.dp
            )
            Text(
                text = story.authorName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
