package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MeritAwardItem
import com.example.data.model.PostItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.components.meritDrawable
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed

@Composable
fun ProfileAndSettingsScreen(
    profileUser: UserPublic,
    currentUser: UserPublic,
    mePrivate: UserPrivate?,
    allUsers: List<UserPublic>,
    isOwnProfile: Boolean,
    isAdmin: Boolean,
    initialTab: Int = 0,
    nightMode: Boolean,
    language: String,
    userPosts: List<PostItem>,
    receivedMerits: List<MeritAwardItem>,
    onBack: (() -> Unit)?,
    onToggleNightMode: () -> Unit,
    onChangeLanguage: (String) -> Unit,
    onSignOut: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenVerification: () -> Unit,
    onOpenDataExport: () -> Unit,
    onUpdatePrivacyAndSecurity: (phone: String, birthday: String, twoFa: Boolean, privProfile: String, privMsg: String, privFriends: String, nLikes: Boolean, nComments: Boolean, nMsg: Boolean, nSound: Boolean) -> Unit,
    onAddAddress: (String) -> Unit,
    onRemoveAddress: (String) -> Unit,
    onApplyReferral: (String) -> Unit,
    onDeleteAccount: () -> Unit,
    onSendFriendRequest: (UserPublic) -> Unit,
    onToggleFollow: (String) -> Unit,
    onToggleBlock: (String) -> Unit,
    onStartChat: (UserPublic) -> Unit,
    onOpenProfile: (String) -> Unit,
    onReact: (PostItem, String) -> Unit,
    onVotePoll: (PostItem, Int) -> Unit,
    onOpenComments: (PostItem) -> Unit,
    onSharePost: (PostItem) -> Unit,
    onToggleSavePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (PostItem) -> Unit,
    onOpenMedia: (PostItem) -> Unit
) {
    if (onBack != null) BackHandler { onBack() }
    val strings = LocalStrings.current

    var selectedTab by remember(initialTab) { mutableIntStateOf(if (isOwnProfile) initialTab.coerceIn(0, 2) else 0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val savedIds = mePrivate?.savedPostIds ?: emptyList()
    val isFriend = profileUser.userId in (mePrivate?.friendIds ?: emptyList())
    val isFollowing = profileUser.userId in (mePrivate?.followingIds ?: emptyList())
    val isBlocked = profileUser.userId in (mePrivate?.blockedIds ?: emptyList())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(136.dp).background(Brush.linearGradient(listOf(BrandBlue, CrimsonRed)))) {
                        if (profileUser.coverUrl.isNotBlank()) {
                            AsyncImage(model = profileUser.coverUrl, contentDescription = "Cover", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        if (onBack != null) {
                            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            UserAvatar(fullName = profileUser.fullName, avatarUrl = profileUser.avatarUrl, online = profileUser.online, size = 70.dp, showOnlineDot = true)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(profileUser.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                    VerifiedAndProBadges(profileUser.verified, profileUser.proPackage)
                                }
                                Text("@${profileUser.username} · ${profileUser.proPackage.uppercase()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        if (profileUser.bio.isNotBlank()) Text(profileUser.bio, style = MaterialTheme.typography.bodyMedium)
                        if (profileUser.workTitle.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Work, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                Text(profileUser.workTitle, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (profileUser.education.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                Text(profileUser.education, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        val fullLoc = listOfNotNull(
                            profileUser.city.takeIf { it.isNotBlank() },
                            profileUser.country.takeIf { it.isNotBlank() },
                            profileUser.location.takeIf { it.isNotBlank() && !profileUser.location.contains(profileUser.city) }
                        ).joinToString(", ")
                        if (fullLoc.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                Text(fullLoc, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            StatPill("Posts", profileUser.postsCount.toString())
                            StatPill(strings.friendsFilter, profileUser.friendsCount.toString())
                            StatPill("Followers", profileUser.followersCount.toString())
                            StatPill(strings.merits, profileUser.meritsReceived.toString())
                        }

                        if (isOwnProfile) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onOpenEditProfile, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.editBtn)
                                }
                                if (!profileUser.verified) {
                                    OutlinedButton(onClick = onOpenVerification, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Verify")
                                    }
                                }
                            }
                            if (isAdmin) {
                                Button(
                                    onClick = onOpenAdminPanel,
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profile_admin_panel_button")
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.adminPanelNav)
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onStartChat(profileUser) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Text(strings.navMessages)
                                }
                                OutlinedButton(onClick = { onToggleFollow(profileUser.userId) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Text(if (isFollowing) strings.followingUser else strings.followUser)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!isFriend) {
                                    OutlinedButton(onClick = { onSendFriendRequest(profileUser) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Text(strings.addFriend)
                                    }
                                }
                                OutlinedButton(onClick = { onToggleBlock(profileUser.userId) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isBlocked) "Unblock" else "Block")
                                }
                            }
                        }
                    }

                    TabRow(selectedTabIndex = selectedTab) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Posts") })
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.merits) })
                        if (isOwnProfile) {
                            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(strings.settingsNav) }, modifier = Modifier.testTag("profile_tab_settings"))
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (userPosts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            EmptyStateCard(Icons.Filled.DynamicFeed, strings.emptyFeedTitle, strings.emptyFeedSubtitle)
                        }
                    }
                } else {
                    items(userPosts, key = { it.id }) { post ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PostCard(
                                post = post,
                                currentUserId = currentUser.userId,
                                isSaved = post.id in savedIds,
                                onAuthorClick = onOpenProfile,
                                onReact = { onReact(post, it) },
                                onVotePoll = { onVotePoll(post, it) },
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
            1 -> {
                if (receivedMerits.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            EmptyStateCard(Icons.Filled.WorkspacePremium, strings.merits, "Merit badges awarded by community members appear here.")
                        }
                    }
                } else {
                    items(receivedMerits, key = { it.id }) { m ->
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Image(painter = painterResource(id = meritDrawable(m.category)), contentDescription = m.category, modifier = Modifier.size(36.dp))
                                Column {
                                    Text("+${m.points} ${m.category} · ${m.senderName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    if (m.note.isNotBlank()) Text(m.note, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                item {
                    SettingsSuiteSection(
                        mePrivate = mePrivate,
                        allUsers = allUsers,
                        nightMode = nightMode,
                        language = language,
                        onToggleNightMode = onToggleNightMode,
                        onChangeLanguage = onChangeLanguage,
                        onSavePrivacySecurity = onUpdatePrivacyAndSecurity,
                        onAddAddress = onAddAddress,
                        onRemoveAddress = onRemoveAddress,
                        onApplyReferral = onApplyReferral,
                        onUnblock = onToggleBlock,
                        onDownloadData = onOpenDataExport,
                        onDeleteAccount = { showDeleteConfirm = true },
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account?") },
            text = { Text("This deletes your public and private account profiles from Firestore and signs you out.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.deleteBtn) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancelBtn) }
            }
        )
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsSuiteSection(
    mePrivate: UserPrivate?,
    allUsers: List<UserPublic>,
    nightMode: Boolean,
    language: String,
    onToggleNightMode: () -> Unit,
    onChangeLanguage: (String) -> Unit,
    onSavePrivacySecurity: (String, String, Boolean, String, String, String, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onAddAddress: (String) -> Unit,
    onRemoveAddress: (String) -> Unit,
    onApplyReferral: (String) -> Unit,
    onUnblock: (String) -> Unit,
    onDownloadData: () -> Unit,
    onDeleteAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    var phone by remember(mePrivate?.phone) { mutableStateOf(mePrivate?.phone ?: "") }
    var birthday by remember(mePrivate?.birthday) { mutableStateOf(mePrivate?.birthday ?: "") }
    var twoFa by remember(mePrivate?.twoFactorEnabled) { mutableStateOf(mePrivate?.twoFactorEnabled ?: false) }
    var privProfile by remember(mePrivate?.privacyProfile) { mutableStateOf(mePrivate?.privacyProfile ?: "public") }
    var privMsg by remember(mePrivate?.privacyMessages) { mutableStateOf(mePrivate?.privacyMessages ?: "everyone") }
    var privFriends by remember(mePrivate?.privacyFriends) { mutableStateOf(mePrivate?.privacyFriends ?: "public") }
    var nLikes by remember(mePrivate?.notifyLikes) { mutableStateOf(mePrivate?.notifyLikes ?: true) }
    var nComments by remember(mePrivate?.notifyComments) { mutableStateOf(mePrivate?.notifyComments ?: true) }
    var nMsg by remember(mePrivate?.notifyMessages) { mutableStateOf(mePrivate?.notifyMessages ?: true) }
    var nSound by remember(mePrivate?.notifySound) { mutableStateOf(mePrivate?.notifySound ?: true) }
    var newAddress by remember { mutableStateOf("") }
    var referralInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.settingsNav, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (nightMode) strings.nightMode else strings.dayMode)
                    Switch(checked = nightMode, onCheckedChange = { onToggleNightMode() })
                }
                Text(strings.languageLabel, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ar" to strings.arabicLang, "en" to strings.englishLang).forEach { (code, label) ->
                        FilterChip(selected = language == code || (language == "system" && code == "ar"), onClick = { onChangeLanguage(code) }, label = { Text(label) })
                    }
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Account, Privacy & Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${strings.emailLabel}: ${mePrivate?.email ?: "-"}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = birthday, onValueChange = { birthday = it }, label = { Text("Birthday (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Two-Factor Security Shield")
                    Switch(checked = twoFa, onCheckedChange = { twoFa = it })
                }
                Text("Profile Visibility", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("public", "friends", "only_me").forEach { opt ->
                        FilterChip(selected = privProfile == opt, onClick = { privProfile = opt }, label = { Text(opt) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Reaction Alerts"); Switch(checked = nLikes, onCheckedChange = { nLikes = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Comment Alerts"); Switch(checked = nComments, onCheckedChange = { nComments = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Message Alerts"); Switch(checked = nMsg, onCheckedChange = { nMsg = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Alert Sounds"); Switch(checked = nSound, onCheckedChange = { nSound = it })
                }
                Button(
                    onClick = { onSavePrivacySecurity(phone, birthday, twoFa, privProfile, privMsg, privFriends, nLikes, nComments, nMsg, nSound) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text(strings.saveBtn) }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Shipping Addresses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                (mePrivate?.addresses ?: emptyList()).forEach { addr ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(addr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { onRemoveAddress(addr) }) { Text(strings.deleteBtn) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = newAddress, onValueChange = { newAddress = it }, label = { Text("Add address") }, singleLine = true, modifier = Modifier.weight(1f))
                    Button(onClick = { onAddAddress(newAddress); newAddress = "" }, enabled = newAddress.isNotBlank(), modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.createBtn) }
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Affiliates & Referrals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Referral Code: ${mePrivate?.referralCode ?: "N/A"}", style = MaterialTheme.typography.titleSmall, color = BrandBlue)
                if ((mePrivate?.referredBy ?: "").isBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = referralInput, onValueChange = { referralInput = it }, label = { Text("Inviter code") }, singleLine = true, modifier = Modifier.weight(1f))
                        Button(onClick = { onApplyReferral(referralInput); referralInput = "" }, enabled = referralInput.length >= 4, modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.confirmBtn) }
                    }
                } else {
                    Text("Referred by: ${mePrivate?.referredBy}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        val blockedIds = mePrivate?.blockedIds ?: emptyList()
        if (blockedIds.isNotEmpty()) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Blocked Users (${blockedIds.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    blockedIds.forEach { bid ->
                        val name = allUsers.firstOrNull { it.userId == bid }?.fullName ?: bid
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(name, style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { onUnblock(bid) }) { Text("Unblock") }
                        }
                    }
                }
            }
        }

        OutlinedButton(onClick = onDownloadData, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Download My Data")
        }
        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sign_out_button")) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(strings.signOut)
        }
        OutlinedButton(
            onClick = onDeleteAccount,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.DeleteForever, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Delete Account")
        }
    }
}

/**
 * Full-Screen Profile Editor (including Country & City)
 */
@Composable
fun EditProfileScreen(
    user: UserPublic,
    onBack: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var first by remember { mutableStateOf(user.firstName) }
    var last by remember { mutableStateOf(user.lastName) }
    var username by remember { mutableStateOf(user.username) }
    var bio by remember { mutableStateOf(user.bio) }
    var work by remember { mutableStateOf(user.workTitle) }
    var edu by remember { mutableStateOf(user.education) }
    var country by remember { mutableStateOf(user.country) }
    var city by remember { mutableStateOf(user.city) }
    var loc by remember { mutableStateOf(user.location) }
    var web by remember { mutableStateOf(user.website) }
    var gender by remember { mutableStateOf(user.gender) }
    var rel by remember { mutableStateOf(user.relationship) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text(strings.editBtn, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text(strings.firstNameLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text(strings.lastNameLabel) }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text(strings.usernameLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text(strings.bioLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text(strings.countryLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text(strings.cityLabel) }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = gender == "male", onClick = { gender = "male" }, label = { Text(strings.genderMale) })
                FilterChip(selected = gender == "female", onClick = { gender = "female" }, label = { Text(strings.genderFemale) })
            }
            OutlinedTextField(value = work, onValueChange = { work = it }, label = { Text("Work Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = edu, onValueChange = { edu = it }, label = { Text("Education") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = web, onValueChange = { web = it }, label = { Text("Website") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = rel, onValueChange = { rel = it }, label = { Text("Relationship Status") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val combinedLoc = loc.ifBlank { listOf(city, country).filter { it.isNotBlank() }.joinToString(", ") }
                    onSave(first, last, username, bio, work, edu, combinedLoc, web, gender, rel, user.avatarUrl, user.coverUrl, country, city)
                    onBack()
                },
                enabled = username.trim().length >= 2,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.saveBtn, fontWeight = FontWeight.Bold) }
        }
    }
}

/**
 * Full-Screen Verification Request Screen
 */
@Composable
fun VerificationRequestScreen(
    onBack: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var docInfo by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text("Request Verification Badge", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = docInfo, onValueChange = { docInfo = it }, label = { Text("Official Website / Proof / ID Ref") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Why should this account be verified?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSubmit(docInfo, reason)
                    onBack()
                },
                enabled = reason.trim().length >= 3,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.confirmBtn, fontWeight = FontWeight.Bold) }
        }
    }
}

/**
 * Full-Screen Account Data Export Screen
 */
@Composable
fun AccountDataExportScreen(
    profileUser: UserPublic,
    mePrivate: UserPrivate?,
    postsCount: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val jsonExport = buildString {
        appendLine("{")
        appendLine("  \"userId\": \"${profileUser.userId}\",")
        appendLine("  \"username\": \"${profileUser.username}\",")
        appendLine("  \"fullName\": \"${profileUser.fullName}\",")
        appendLine("  \"country\": \"${profileUser.country}\",")
        appendLine("  \"city\": \"${profileUser.city}\",")
        appendLine("  \"email\": \"${mePrivate?.email ?: ""}\",")
        appendLine("  \"walletBalance\": ${mePrivate?.walletBalance ?: 0.0},")
        appendLine("  \"pointsBalance\": ${mePrivate?.pointsBalance ?: 0L},")
        appendLine("  \"friendsCount\": ${profileUser.friendsCount},")
        appendLine("  \"postsCount\": $postsCount")
        append("}")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text("My Account Data Export", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Text(jsonExport, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
            }
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Text(strings.back)
            }
        }
    }
}
