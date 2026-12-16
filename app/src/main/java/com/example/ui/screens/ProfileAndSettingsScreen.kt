package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.MeritAwardItem
import com.example.data.model.PostItem
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.components.meritDrawable
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.BrandIndigo

@Composable
fun ProfileAndSettingsScreen(
    profileUser: UserPublic,
    currentUser: UserPublic,
    mePrivate: UserPrivate?,
    allUsers: List<UserPublic>,
    isOwnProfile: Boolean,
    isAdmin: Boolean,
    nightMode: Boolean,
    language: String,
    userPosts: List<PostItem>,
    receivedMerits: List<MeritAwardItem>,
    onBack: (() -> Unit)?,
    onToggleNightMode: () -> Unit,
    onChangeLanguage: (String) -> Unit,
    onSignOut: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onUpdateProfile: (first: String, last: String, user: String, bio: String, work: String, edu: String, loc: String, web: String, gender: String, rel: String, avatar: String, cover: String) -> Unit,
    onUpdatePrivacyAndSecurity: (phone: String, birthday: String, twoFa: Boolean, privProfile: String, privMsg: String, privFriends: String, nLikes: Boolean, nComments: Boolean, nMsg: Boolean, nSound: Boolean) -> Unit,
    onAddAddress: (String) -> Unit,
    onRemoveAddress: (String) -> Unit,
    onApplyReferral: (String) -> Unit,
    onSubmitVerification: (String, String) -> Unit,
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
    onReportPost: (PostItem) -> Unit
) {
    if (onBack != null) BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showVerifyDialog by remember { mutableStateOf(false) }
    var showDownloadDataDialog by remember { mutableStateOf(false) }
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
                    Box(modifier = Modifier.fillMaxWidth().height(130.dp).background(Brush.linearGradient(listOf(BrandIndigo, AccentViolet)))) {
                        if (profileUser.coverUrl.isNotBlank()) {
                            AsyncImage(model = profileUser.coverUrl, contentDescription = "Cover photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        }
                        if (onBack != null) {
                            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            UserAvatar(fullName = profileUser.fullName, avatarUrl = profileUser.avatarUrl, online = profileUser.online, size = 68.dp, showOnlineDot = true)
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
                        if (profileUser.location.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                Text(profileUser.location, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            StatPill("Posts", profileUser.postsCount.toString())
                            StatPill("Friends", profileUser.friendsCount.toString())
                            StatPill("Followers", profileUser.followersCount.toString())
                            StatPill("Merits", profileUser.meritsReceived.toString())
                        }

                        if (isOwnProfile) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { showEditDialog = true }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Edit Profile")
                                }
                                if (!profileUser.verified) {
                                    OutlinedButton(onClick = { showVerifyDialog = true }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Get Verified")
                                    }
                                }
                            }
                            if (isAdmin) {
                                Button(
                                    onClick = onOpenAdminPanel,
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentViolet),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profile_admin_panel_button")
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Open Admin Control Panel")
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onStartChat(profileUser) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Text("Message")
                                }
                                OutlinedButton(onClick = { onToggleFollow(profileUser.userId) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                    Text(if (isFollowing) "Following" else "Follow")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!isFriend) {
                                    OutlinedButton(onClick = { onSendFriendRequest(profileUser) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                        Text("Add Friend")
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
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Merits") })
                        if (isOwnProfile) {
                            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Settings") }, modifier = Modifier.testTag("profile_tab_settings"))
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
                            EmptyStateCard(Icons.Filled.DynamicFeed, "No posts yet", "Published posts by ${profileUser.fullName} appear here.")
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
                                onReport = { onReportPost(post) }
                            )
                        }
                    }
                }
            }
            1 -> {
                if (receivedMerits.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            EmptyStateCard(Icons.Filled.WorkspacePremium, "No merits received yet", "Merit badges awarded by community members appear here.")
                        }
                    }
                } else {
                    items(receivedMerits, key = { it.id }) { m ->
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Image(painter = painterResource(id = meritDrawable(m.category)), contentDescription = m.category, modifier = Modifier.size(36.dp))
                                Column {
                                    Text("+${m.points} ${m.category} from ${m.senderName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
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
                        mePublic = profileUser,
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
                        onDownloadData = { showDownloadDataDialog = true },
                        onDeleteAccount = { showDeleteConfirm = true },
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            user = profileUser,
            onDismiss = { showEditDialog = false },
            onSave = { f, l, u, bio, work, edu, loc, web, gen, rel, av, cov ->
                onUpdateProfile(f, l, u, bio, work, edu, loc, web, gen, rel, av, cov)
                showEditDialog = false
            }
        )
    }

    if (showVerifyDialog) {
        VerificationRequestDialog(
            onDismiss = { showVerifyDialog = false },
            onSubmit = { docInfo, reason ->
                onSubmitVerification(docInfo, reason)
                showVerifyDialog = false
            }
        )
    }

    if (showDownloadDataDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadDataDialog = false },
            title = { Text("My Account Data Export") },
            text = {
                Text(
                    buildString {
                        appendLine("{")
                        appendLine("  \"userId\": \"${profileUser.userId}\",")
                        appendLine("  \"username\": \"${profileUser.username}\",")
                        appendLine("  \"fullName\": \"${profileUser.fullName}\",")
                        appendLine("  \"email\": \"${mePrivate?.email ?: ""}\",")
                        appendLine("  \"walletBalance\": ${mePrivate?.walletBalance ?: 0.0},")
                        appendLine("  \"pointsBalance\": ${mePrivate?.pointsBalance ?: 0L},")
                        appendLine("  \"friendsCount\": ${profileUser.friendsCount},")
                        appendLine("  \"postsCount\": ${userPosts.size}")
                        append("}")
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showDownloadDataDialog = false }) { Text("Close") }
            }
        )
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
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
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
    mePublic: UserPublic,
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
                Text("Display & Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Night Mode")
                    Switch(checked = nightMode, onCheckedChange = { onToggleNightMode() })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("system" to "Auto", "en" to "English", "ar" to "العربية").forEach { (code, label) ->
                        FilterChip(selected = language == code, onClick = { onChangeLanguage(code) }, label = { Text(label) })
                    }
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Account, Privacy & Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Email: ${mePrivate?.email ?: "-"}", style = MaterialTheme.typography.bodySmall)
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
                Text("Who can message you", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("everyone", "friends").forEach { opt ->
                        FilterChip(selected = privMsg == opt, onClick = { privMsg = opt }, label = { Text(opt) })
                    }
                }
                Text("Notification Preferences", style = MaterialTheme.typography.labelLarge)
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
                ) { Text("Save Settings") }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Shipping Addresses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                (mePrivate?.addresses ?: emptyList()).forEach { addr ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(addr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { onRemoveAddress(addr) }) { Text("Remove") }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = newAddress, onValueChange = { newAddress = it }, label = { Text("Add address") }, singleLine = true, modifier = Modifier.weight(1f))
                    Button(
                        onClick = { onAddAddress(newAddress); newAddress = "" },
                        enabled = newAddress.isNotBlank(),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Add") }
                }
            }
        }

        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Affiliates & Referrals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Your Referral Code: ${mePrivate?.referralCode ?: "N/A"}", style = MaterialTheme.typography.titleSmall, color = BrandIndigo)
                if ((mePrivate?.referredBy ?: "").isBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = referralInput, onValueChange = { referralInput = it }, label = { Text("Enter inviter code") }, singleLine = true, modifier = Modifier.weight(1f))
                        Button(onClick = { onApplyReferral(referralInput); referralInput = "" }, enabled = referralInput.length >= 4, modifier = Modifier.heightIn(min = 48.dp)) { Text("Apply") }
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
            Text("Sign Out")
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

@Composable
private fun EditProfileDialog(
    user: UserPublic,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    var first by remember { mutableStateOf(user.firstName) }
    var last by remember { mutableStateOf(user.lastName) }
    var username by remember { mutableStateOf(user.username) }
    var bio by remember { mutableStateOf(user.bio) }
    var work by remember { mutableStateOf(user.workTitle) }
    var edu by remember { mutableStateOf(user.education) }
    var loc by remember { mutableStateOf(user.location) }
    var web by remember { mutableStateOf(user.website) }
    var gender by remember { mutableStateOf(user.gender) }
    var rel by remember { mutableStateOf(user.relationship) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Edit Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("First Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Last Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = work, onValueChange = { work = it }, label = { Text("Work Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = edu, onValueChange = { edu = it }, label = { Text("Education") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = web, onValueChange = { web = it }, label = { Text("Website") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = rel, onValueChange = { rel = it }, label = { Text("Relationship Status") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onSave(first, last, username, bio, work, edu, loc, web, gender, rel, user.avatarUrl, user.coverUrl) },
                        enabled = username.trim().length >= 2,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Save") }
                }
            }
        }
    }
}

@Composable
private fun VerificationRequestDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var docInfo by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Request Verification Badge", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = docInfo, onValueChange = { docInfo = it }, label = { Text("Official Website / Social Proof / ID Ref") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Why should this account be verified?") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(onClick = { onSubmit(docInfo, reason) }, enabled = reason.trim().length >= 3, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Submit")
                    }
                }
            }
        }
    }
}
