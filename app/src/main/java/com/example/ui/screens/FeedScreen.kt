package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firestore.UiState
import com.example.data.model.AdCampaignItem
import com.example.data.model.PostItem
import com.example.data.model.SiteSettings
import com.example.data.model.StoryItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.parseColorHex
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.CoralWarm
import com.example.ui.theme.EmeraldSuccess

@Composable
fun FeedScreen(
    currentUser: UserPublic,
    mePrivate: UserPrivate?,
    siteSettings: SiteSettings,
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
    onReact: (PostItem, String) -> Unit,
    onVotePoll: (PostItem, Int) -> Unit,
    onOpenComments: (PostItem) -> Unit,
    onSharePost: (PostItem) -> Unit,
    onToggleSavePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (PostItem) -> Unit
) {
    val savedIds = mePrivate?.savedPostIds ?: emptyList()

    val filters = remember(siteSettings) {
        buildList {
            add("all" to "Recent")
            add("popular" to "Popular")
            if (siteSettings.reelsEnabled) add("reels" to "Reels")
            if (siteSettings.watchEnabled) add("watch" to "Watch")
            add("saved" to "Saved")
            add("scheduled" to "Scheduled")
            add("boosted" to "Boosted")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search posts, #hashtags, or members") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_search_input")
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.stories),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        CreateStoryTile(onClick = onOpenCreateStory)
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

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenPublisher("text") }
                            .padding(vertical = 4.dp)
                            .testTag("feed_quick_composer"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            fullName = currentUser.fullName,
                            avatarUrl = currentUser.avatarUrl,
                            online = true,
                            size = 42.dp,
                            showOnlineDot = true
                        )
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.whats_on_your_mind),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(6.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            ComposerModeChip(Icons.Filled.PhotoLibrary, "Photo", EmeraldSuccess) { onOpenPublisher("photo") }
                        }
                        if (siteSettings.reelsEnabled) {
                            item {
                                ComposerModeChip(Icons.Filled.Movie, "Reel", BrandIndigo) { onOpenPublisher("reel") }
                            }
                        }
                        item {
                            ComposerModeChip(Icons.Filled.Poll, "Poll", CoralWarm) { onOpenPublisher("poll") }
                        }
                        item {
                            ComposerModeChip(Icons.Filled.Palette, "Colored", MaterialTheme.colorScheme.secondary) { onOpenPublisher("colored") }
                        }
                        if (siteSettings.meritsEnabled) {
                            item {
                                ComposerModeChip(Icons.Filled.WorkspacePremium, "Merit", BrandIndigo, onOpenSendMerit)
                            }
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

        if (siteSettings.adsEnabled && activeAds.isNotEmpty()) {
            item {
                val ad = activeAds.first()
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sponsored · ${ad.ownerName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(ad.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            if (ad.targetUrl.isNotBlank()) {
                                Text(ad.targetUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        if (postsState is UiState.Loading && filteredPosts.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            }
        } else if (postsState is UiState.Error && filteredPosts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.DynamicFeed,
                    title = "Could not load feed",
                    subtitle = postsState.message
                )
            }
        } else if (filteredPosts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.DynamicFeed,
                    title = "No posts in this view",
                    subtitle = "Publish a post, photo, reel, or poll to start the conversation."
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
                    onReport = { onReportPost(post) }
                )
            }
        }
    }
}

@Composable
private fun ComposerModeChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun CreateStoryTile(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .width(96.dp)
            .height(142.dp)
            .clip(RoundedCornerShape(16.dp))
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
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Story", tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.add_story),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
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
    val bg = parseColorHex(story.bgColorHex)
    Box(
        modifier = Modifier
            .width(96.dp)
            .height(142.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(bg, bg.copy(alpha = 0.72f), Color(0xFF101824))))
            .border(
                width = if (isViewed) 1.dp else 2.5.dp,
                color = if (isViewed) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            UserAvatar(
                fullName = story.authorName,
                avatarUrl = story.authorAvatar,
                size = 34.dp
            )
            Text(
                text = story.authorName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
