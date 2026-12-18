package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityItem
import com.example.data.model.FriendRequestItem
import com.example.data.model.SiteSettings
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TealInfo

private data class ModuleShortcut(
    val key: String,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun ExploreScreen(
    currentUser: UserPublic,
    mePrivate: UserPrivate?,
    isAdmin: Boolean,
    siteSettings: SiteSettings,
    users: List<UserPublic>,
    friendRequests: List<FriendRequestItem>,
    communities: List<CommunityItem>,
    onSendFriendRequest: (UserPublic) -> Unit,
    onRespondFriendRequest: (FriendRequestItem, Boolean) -> Unit,
    onToggleFollow: (String) -> Unit,
    onStartChat: (UserPublic) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenCreateCommunity: () -> Unit,
    onToggleCommunity: (CommunityItem) -> Unit,
    onOpenHubModule: (String) -> Unit,
    onOpenCommerceModule: (String) -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var peopleQuery by remember { mutableStateOf("") }
    var communityKindFilter by remember { mutableStateOf("all") }

    val hubShortcuts = remember(siteSettings) {
        buildList {
            if (siteSettings.blogsEnabled) add(ModuleShortcut("blog", "Blogs", "Articles & stories", Icons.AutoMirrored.Filled.Article, BrandBlue))
            if (siteSettings.forumsEnabled) add(ModuleShortcut("forum_thread", "Forums", "Threads & discussions", Icons.Filled.Forum, AccentViolet))
            if (siteSettings.jobsEnabled) add(ModuleShortcut("job", "Jobs", "Openings & apply", Icons.Filled.Work, EmeraldSuccess))
            if (siteSettings.coursesEnabled) add(ModuleShortcut("course", "Courses", "Learn & enroll", Icons.Filled.School, TealInfo))
            if (siteSettings.fundingEnabled) add(ModuleShortcut("funding", "Funding", "Campaigns & donate", Icons.Filled.VolunteerActivism, CrimsonRed))
            if (siteSettings.offersEnabled) add(ModuleShortcut("offer", "Offers", "Deals & coupons", Icons.Filled.LocalOffer, AmberGold))
            if (siteSettings.moviesEnabled) add(ModuleShortcut("movie", "Movies", "Featured titles", Icons.Filled.Movie, BrandBlue))
            if (siteSettings.gamesEnabled) add(ModuleShortcut("game", "Games", "Community games", Icons.Filled.SportsEsports, AccentViolet))
            if (siteSettings.directoryEnabled) add(ModuleShortcut("directory", "Directory", "Businesses & links", Icons.Filled.Business, TealInfo))
            if (siteSettings.liveEnabled) add(ModuleShortcut("live_room", "Live Rooms", "Real-time rooms", Icons.Filled.RadioButtonChecked, CrimsonRed))
            if (siteSettings.meritsEnabled) add(ModuleShortcut("merits", strings.merits, "Leaderboard & awards", Icons.Filled.WorkspacePremium, AmberGold))
            if (siteSettings.supportEnabled) add(ModuleShortcut("support", "Support", "Tickets & help desk", Icons.AutoMirrored.Filled.HelpOutline, EmeraldSuccess))
            add(ModuleShortcut("static_pages", "Site Pages", "About, Terms & info", Icons.Filled.Description, BrandBlue))
        }
    }

    val commerceShortcuts = remember(siteSettings, strings) {
        buildList {
            if (siteSettings.marketplaceEnabled) add(ModuleShortcut("market", strings.marketplaceNav, "Buy, sell & orders", Icons.Filled.ShoppingBag, CrimsonRed))
            if (siteSettings.walletEnabled || siteSettings.pointsEnabled) add(ModuleShortcut("wallet", strings.walletAndMerits, "Balance & transfers", Icons.Filled.AccountBalanceWallet, EmeraldSuccess))
            if (siteSettings.packagesEnabled) add(ModuleShortcut("packages", "Pro Packages", "Memberships & perks", Icons.Filled.Star, AmberGold))
            if (siteSettings.adsEnabled) add(ModuleShortcut("ads", strings.campaignsNav, "Promote campaigns", Icons.Filled.Campaign, BrandBlue))
            add(ModuleShortcut("monetization", "Creator Monetization", "Subscriber plans", Icons.Filled.VolunteerActivism, AccentViolet))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.hubsNav) }, modifier = Modifier.testTag("explore_tab_modules"))
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.friendSuggestionsTitle) }, modifier = Modifier.testTag("explore_tab_people"))
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Pages & Groups") }, modifier = Modifier.testTag("explore_tab_communities"))
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isAdmin) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = BrandBlue.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenAdminPanel)
                                    .testTag("explore_admin_panel_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(34.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(strings.adminPanelNav, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BrandBlue)
                                        Text(strings.adminTitle, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    if (commerceShortcuts.isNotEmpty()) {
                        item {
                            Text(strings.campaignsNav, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(commerceShortcuts.chunked(2)) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { shortcut ->
                                    ModuleTile(shortcut, Modifier.weight(1f)) {
                                        onOpenCommerceModule(shortcut.key)
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(strings.hubsNav, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(hubShortcuts.chunked(2)) { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { shortcut ->
                                ModuleTile(shortcut, Modifier.weight(1f)) {
                                    onOpenHubModule(shortcut.key)
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            1 -> {
                val blocked = mePrivate?.blockedIds ?: emptyList()
                val friends = mePrivate?.friendIds ?: emptyList()
                val following = mePrivate?.followingIds ?: emptyList()
                val incomingPending = friendRequests.filter { it.receiverId == currentUser.userId && it.status == "pending" }
                val outgoingPendingTargets = friendRequests.filter { it.senderId == currentUser.userId && it.status == "pending" }.map { it.receiverId }.toSet()

                val otherUsers = users.filter {
                    it.userId != currentUser.userId &&
                        it.userId !in blocked &&
                        (peopleQuery.isBlank() || it.fullName.contains(peopleQuery, true) || it.username.contains(peopleQuery, true))
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = peopleQuery,
                            onValueChange = { peopleQuery = it },
                            placeholder = { Text(strings.usernameOrEmail) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (incomingPending.isNotEmpty()) {
                        item {
                            Text("${strings.notifFriendRequest} (${incomingPending.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(incomingPending, key = { it.id }) { req ->
                            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(fullName = req.senderName, avatarUrl = req.senderAvatar, size = 42.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(req.senderName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    OutlinedButton(onClick = { onRespondFriendRequest(req, false) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text(strings.cancelBtn)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Button(onClick = { onRespondFriendRequest(req, true) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text(strings.confirmBtn)
                                    }
                                }
                            }
                        }
                    }

                    if (otherUsers.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Group,
                                title = strings.friendSuggestionsTitle,
                                subtitle = strings.mutualOrCityMatch
                            )
                        }
                    } else {
                        items(otherUsers, key = { it.userId }) { person ->
                            val isFriend = person.userId in friends
                            val isFollowing = person.userId in following
                            val isPendingOut = person.userId in outgoingPendingTargets

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth().clickable { onOpenProfile(person.userId) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(
                                        fullName = person.fullName,
                                        avatarUrl = person.avatarUrl,
                                        online = person.online,
                                        size = 48.dp,
                                        showOnlineDot = true
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(person.fullName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            VerifiedAndProBadges(person.verified, person.proPackage)
                                        }
                                        val loc = listOfNotNull(person.city.takeIf { it.isNotBlank() }, person.country.takeIf { it.isNotBlank() }).joinToString(", ")
                                        Text("@${person.username} · ${loc.ifBlank { "${person.friendsCount} friends" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onToggleFollow(person.userId) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(if (isFollowing) strings.followingUser else strings.followUser)
                                        }
                                        when {
                                            isFriend -> Button(onClick = { onStartChat(person) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Icon(Icons.Filled.ChatBubble, contentDescription = strings.navMessages, modifier = Modifier.size(18.dp))
                                            }
                                            isPendingOut -> OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Text(strings.friendAdded)
                                            }
                                            else -> Button(onClick = { onSendFriendRequest(person) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Icon(Icons.Filled.PersonAdd, contentDescription = strings.addFriend, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                val filtered = communities.filter { communityKindFilter == "all" || it.kind == communityKindFilter }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                items(listOf("all" to strings.allPostsFilter, "page" to "Pages", "group" to "Groups", "event" to "Events")) { (key, label) ->
                                    FilterChip(selected = communityKindFilter == key, onClick = { communityKindFilter = key }, label = { Text(label) })
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = onOpenCreateCommunity, modifier = Modifier.heightIn(min = 48.dp).testTag("open_create_community_btn")) {
                                Text(strings.createBtn)
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Groups,
                                title = "No Pages, Groups, or Events yet",
                                subtitle = "Create the first Page, Group, or Event for the community."
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            val isMember = currentUser.userId in item.memberIds
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(
                                                imageVector = when (item.kind) {
                                                    "page" -> Icons.Filled.Flag
                                                    "event" -> Icons.Filled.Event
                                                    else -> Icons.Filled.Groups
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            VerifiedAndProBadges(item.verified, if (item.boosted) "pro" else "free")
                                        }
                                        Text(item.kind.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    if (item.description.isNotBlank()) {
                                        Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.memberIds.size} member(s)" +
                                                if (item.eventDateText.isNotBlank()) " · ${item.eventDateText}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isMember) {
                                            OutlinedButton(onClick = { onToggleCommunity(item) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Text(if (item.kind == "page") "Liked" else if (item.kind == "event") "Going" else "Joined")
                                            }
                                        } else {
                                            Button(onClick = { onToggleCommunity(item) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Text(if (item.kind == "page") "Like Page" else if (item.kind == "event") "RSVP" else "Join Group")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleTile(
    shortcut: ModuleShortcut,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .heightIn(min = 98.dp)
            .clickable(onClick = onClick)
            .testTag("explore_module_${shortcut.key}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(shortcut.icon, contentDescription = shortcut.label, tint = shortcut.tint, modifier = Modifier.size(26.dp))
            Text(shortcut.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(shortcut.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Full-Screen Community (Page / Group / Event) Creation Screen
 */
@Composable
fun CreateCommunityScreen(
    onBack: () -> Unit,
    onCreate: (kind: String, title: String, category: String, description: String, location: String, eventDate: String, privacy: String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var kind by remember { mutableStateOf("group") }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf("") }
    var privacy by remember { mutableStateOf("public") }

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
                Text(strings.createBtn, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("page" to "Page", "group" to "Group", "event" to "Event").forEach { (k, l) ->
                    FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(l) })
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (kind == "event") {
                OutlinedTextField(value = eventDate, onValueChange = { eventDate = it }, label = { Text("Event Date & Time") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("public" to "Public", "private" to "Private").forEach { (p, label) ->
                    FilterChip(selected = privacy == p, onClick = { privacy = p }, label = { Text(label) })
                }
            }
            Button(
                onClick = {
                    onCreate(kind, title, category, description, location, eventDate, privacy)
                    onBack()
                },
                enabled = title.trim().length >= 2,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Text(strings.createBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}
