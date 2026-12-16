package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SiteSettings
import com.example.data.model.UserPublic
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.theme.BrandIndigo
import com.example.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    siteSettings: SiteSettings,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val allUsers by adminViewModel.allUsers.collectAsStateWithLifecycle()
    val allUsersPrivate by adminViewModel.allUsersPrivate.collectAsStateWithLifecycle()
    val adminRecords by adminViewModel.adminRecords.collectAsStateWithLifecycle()
    val allPosts by adminViewModel.allPosts.collectAsStateWithLifecycle()
    val reports by adminViewModel.reports.collectAsStateWithLifecycle()
    val verifications by adminViewModel.verificationRequests.collectAsStateWithLifecycle()
    val communities by adminViewModel.allCommunities.collectAsStateWithLifecycle()
    val orders by adminViewModel.allOrders.collectAsStateWithLifecycle()
    val withdrawals by adminViewModel.withdrawals.collectAsStateWithLifecycle()
    val packages by adminViewModel.packages.collectAsStateWithLifecycle()
    val ads by adminViewModel.adsCampaigns.collectAsStateWithLifecycle()
    val tickets by adminViewModel.supportTickets.collectAsStateWithLifecycle()
    val contacts by adminViewModel.contactMessages.collectAsStateWithLifecycle()
    val categories by adminViewModel.categories.collectAsStateWithLifecycle()
    val staticPages by adminViewModel.staticPages.collectAsStateWithLifecycle()

    var section by remember { mutableIntStateOf(0) }
    var editingUser by remember { mutableStateOf<UserPublic?>(null) }

    val sections = listOf(
        "Overview", "Site Settings", "Users & Roles",
        "Posts & Reports", "Verifications", "Communities",
        "Orders & Payouts", "Packages & Ads", "Support & CMS"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = BrandIndigo)
                    Spacer(Modifier.width(8.dp))
                    Text("Admin Control Panel", fontWeight = FontWeight.Bold)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit admin panel")
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections.indices.toList()) { idx ->
                FilterChip(
                    selected = section == idx,
                    onClick = { section = idx },
                    label = { Text(sections[idx]) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (section) {
            0 -> AdminOverviewTab(
                usersCount = allUsers.size,
                postsCount = allPosts.size,
                openReportsCount = reports.count { it.status == "open" },
                pendingVerificationsCount = verifications.count { it.status == "pending" },
                pendingWithdrawalsCount = withdrawals.count { it.status == "pending" },
                pendingAdsCount = ads.count { it.status == "pending" },
                openTicketsCount = tickets.count { it.status == "open" },
                ordersCount = orders.size,
                onBroadcast = adminViewModel::broadcastAnnouncement
            )
            1 -> AdminSettingsTab(
                current = siteSettings,
                onSave = adminViewModel::saveSiteSettings
            )
            2 -> {
                var query by remember { mutableStateOf("") }
                val adminMap = remember(adminRecords) { adminRecords.associateBy { it.userId } }
                val privMap = remember(allUsersPrivate) { allUsersPrivate.associateBy { it.userId } }
                val filtered = allUsers.filter { query.isBlank() || it.fullName.contains(query, true) || it.username.contains(query, true) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search users") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    items(filtered, key = { it.userId }) { u ->
                        val priv = privMap[u.userId]
                        val role = adminMap[u.userId]?.role
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(u.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        VerifiedAndProBadges(u.verified, u.proPackage)
                                    }
                                    if (role != null) Text(role.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrandIndigo)
                                }
                                Text("@${u.username} · ${priv?.email ?: ""} · Wallet: $${priv?.walletBalance ?: 0.0} · Pts: ${priv?.pointsBalance ?: 0L} · ${if (u.banned) "BANNED" else "Active"}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { editingUser = u }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Manage") }
                                    if (role == null) {
                                        OutlinedButton(
                                            onClick = { adminViewModel.grantAdmin(u.userId, priv?.email ?: "user@abotalal.social", "moderator") },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) { Text("Grant Moderator") }
                                    } else {
                                        OutlinedButton(onClick = { adminViewModel.revokeAdmin(u.userId) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                            Text("Revoke Role")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            3 -> AdminPostsAndReportsTab(
                posts = allPosts,
                reports = reports,
                onPinOrBoost = adminViewModel::pinOrBoostPost,
                onDeletePost = adminViewModel::deletePost,
                onResolveReport = adminViewModel::resolveReport
            )
            4 -> AdminVerificationsTab(
                requests = verifications,
                onReview = adminViewModel::reviewVerification
            )
            5 -> AdminCommunitiesTab(
                communities = communities,
                onVerifyBoost = adminViewModel::verifyCommunity,
                onDelete = adminViewModel::deleteCommunity
            )
            6 -> AdminOrdersAndWithdrawalsTab(
                orders = orders,
                withdrawals = withdrawals,
                onProcessWithdrawal = adminViewModel::processWithdrawal
            )
            7 -> AdminPackagesAndAdsTab(
                packages = packages,
                ads = ads,
                onSavePackage = adminViewModel::savePackage,
                onDeletePackage = adminViewModel::deletePackage,
                onUpdateAdStatus = adminViewModel::updateAdStatus
            )
            8 -> AdminSupportAndCmsTab(
                tickets = tickets,
                contacts = contacts,
                categories = categories,
                staticPages = staticPages,
                onReplyTicket = adminViewModel::replySupportTicket,
                onMarkContactReviewed = adminViewModel::markContactReviewed,
                onSaveCategory = adminViewModel::saveCategory,
                onDeleteCategory = adminViewModel::deleteCategory,
                onSaveStaticPage = adminViewModel::saveStaticPage,
                onDeleteStaticPage = adminViewModel::deleteStaticPage
            )
        }
    }

    editingUser?.let { target ->
        AdminEditUserDialog(
            user = target,
            onDismiss = { editingUser = null },
            onSave = { verified, banned, proPkg, wDelta, pDelta, mDelta ->
                adminViewModel.updateUserAdmin(target.userId, verified, banned, proPkg, wDelta, pDelta, mDelta)
                editingUser = null
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    usersCount: Int,
    postsCount: Int,
    openReportsCount: Int,
    pendingVerificationsCount: Int,
    pendingWithdrawalsCount: Int,
    pendingAdsCount: Int,
    openTicketsCount: Int,
    ordersCount: Int,
    onBroadcast: (String) -> Unit
) {
    var announcement by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val kpis = listOf(
            "Members" to "$usersCount",
            "Posts" to "$postsCount",
            "Open Reports" to "$openReportsCount",
            "Pending Verifications" to "$pendingVerificationsCount",
            "Pending Withdrawals" to "$pendingWithdrawalsCount",
            "Pending Ads" to "$pendingAdsCount",
            "Open Tickets" to "$openTicketsCount",
            "Orders" to "$ordersCount"
        )
        items(kpis.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (label, value) ->
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = BrandIndigo)
                            Text(label, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mass Broadcast Notification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("Announcement to all members") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { onBroadcast(announcement); announcement = "" },
                        enabled = announcement.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Send Broadcast") }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    current: SiteSettings,
    onSave: (SiteSettings) -> Unit
) {
    var state by remember(current) { mutableStateOf(current) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("General Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = state.siteTitle, onValueChange = { state = state.copy(siteTitle = it) }, label = { Text("Site Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = state.siteTagline, onValueChange = { state = state.copy(siteTagline = it) }, label = { Text("Site Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = state.siteEmail, onValueChange = { state = state.copy(siteEmail = it) }, label = { Text("System Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = state.currencySymbol, onValueChange = { state = state.copy(currencySymbol = it) }, label = { Text("Currency") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = state.maxPostLength.toString(), onValueChange = { state = state.copy(maxPostLength = it.toLongOrNull() ?: 5000L) }, label = { Text("Max Post Chars") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = state.censoredWords, onValueChange = { state = state.copy(censoredWords = it) }, label = { Text("Censored Words (comma-separated)") }, modifier = Modifier.fillMaxWidth())

        Text("System & Module Toggles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        ToggleRow("Maintenance Mode", state.maintenanceMode) { state = state.copy(maintenanceMode = it) }
        ToggleRow("Registration Open", state.registrationOpen) { state = state.copy(registrationOpen = it) }
        ToggleRow("Wallet", state.walletEnabled) { state = state.copy(walletEnabled = it) }
        ToggleRow("Points", state.pointsEnabled) { state = state.copy(pointsEnabled = it) }
        ToggleRow("Merits", state.meritsEnabled) { state = state.copy(meritsEnabled = it) }
        ToggleRow("Ads Manager", state.adsEnabled) { state = state.copy(adsEnabled = it) }
        ToggleRow("Pro Packages", state.packagesEnabled) { state = state.copy(packagesEnabled = it) }
        ToggleRow("Marketplace", state.marketplaceEnabled) { state = state.copy(marketplaceEnabled = it) }
        ToggleRow("Reels", state.reelsEnabled) { state = state.copy(reelsEnabled = it) }
        ToggleRow("Watch", state.watchEnabled) { state = state.copy(watchEnabled = it) }
        ToggleRow("Blogs", state.blogsEnabled) { state = state.copy(blogsEnabled = it) }
        ToggleRow("Forums", state.forumsEnabled) { state = state.copy(forumsEnabled = it) }
        ToggleRow("Jobs", state.jobsEnabled) { state = state.copy(jobsEnabled = it) }
        ToggleRow("Courses", state.coursesEnabled) { state = state.copy(coursesEnabled = it) }
        ToggleRow("Funding", state.fundingEnabled) { state = state.copy(fundingEnabled = it) }
        ToggleRow("Offers", state.offersEnabled) { state = state.copy(offersEnabled = it) }
        ToggleRow("Movies", state.moviesEnabled) { state = state.copy(moviesEnabled = it) }
        ToggleRow("Games", state.gamesEnabled) { state = state.copy(gamesEnabled = it) }
        ToggleRow("Directory", state.directoryEnabled) { state = state.copy(directoryEnabled = it) }
        ToggleRow("Live Rooms", state.liveEnabled) { state = state.copy(liveEnabled = it) }
        ToggleRow("Support Desk", state.supportEnabled) { state = state.copy(supportEnabled = it) }

        Button(
            onClick = { onSave(state) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("admin_save_settings_button")
        ) { Text("Save Global Settings") }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun AdminEditUserDialog(
    user: UserPublic,
    onDismiss: () -> Unit,
    onSave: (Boolean, Boolean, String, Double, Long, Long) -> Unit
) {
    var verified by remember { mutableStateOf(user.verified) }
    var banned by remember { mutableStateOf(user.banned) }
    var proPackage by remember { mutableStateOf(user.proPackage) }
    var walletDelta by remember { mutableStateOf("0") }
    var pointsDelta by remember { mutableStateOf("0") }
    var meritsDelta by remember { mutableStateOf("0") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Manage: ${user.fullName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                ToggleRow("Verified Badge", verified) { verified = it }
                ToggleRow("Banned", banned) { banned = it }
                OutlinedTextField(value = proPackage, onValueChange = { proPackage = it }, label = { Text("Pro Package (free / pro / vip)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = walletDelta, onValueChange = { walletDelta = it }, label = { Text("Adjust Wallet Balance (+/-)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pointsDelta, onValueChange = { pointsDelta = it }, label = { Text("Adjust Points (+/-)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = meritsDelta, onValueChange = { meritsDelta = it }, label = { Text("Adjust Merits (+/-)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            onSave(
                                verified, banned, proPackage,
                                walletDelta.toDoubleOrNull() ?: 0.0,
                                pointsDelta.toLongOrNull() ?: 0L,
                                meritsDelta.toLongOrNull() ?: 0L
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Apply") }
                }
            }
        }
    }
}
