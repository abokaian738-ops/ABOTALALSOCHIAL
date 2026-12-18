package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SiteSettings
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.VerifiedAndProBadges
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue
import com.example.ui.viewmodel.AdminViewModel

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    siteSettings: SiteSettings,
    onCustomFontSaved: (localPath: String, fontName: String) -> Unit,
    onOpenManageUser: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current

    val allUsers by adminViewModel.allUsers.collectAsStateWithLifecycle()
    val allUsersPrivate by adminViewModel.allUsersPrivate.collectAsStateWithLifecycle()
    val adminRecords by adminViewModel.adminRecords.collectAsStateWithLifecycle()
    val allPosts by adminViewModel.allPosts.collectAsStateWithLifecycle()
    val reports by adminViewModel.reports.collectAsStateWithLifecycle()
    val verifications by adminViewModel.verificationRequests.collectAsStateWithLifecycle()
    val communities by adminViewModel.allCommunities.collectAsStateWithLifecycle()
    val orders by adminViewModel.allOrders.collectAsStateWithLifecycle()
    val withdrawals by adminViewModel.withdrawals.collectAsStateWithLifecycle()
    val walletTransactions by adminViewModel.walletTransactions.collectAsStateWithLifecycle()
    val packages by adminViewModel.packages.collectAsStateWithLifecycle()
    val ads by adminViewModel.adsCampaigns.collectAsStateWithLifecycle()
    val tickets by adminViewModel.supportTickets.collectAsStateWithLifecycle()
    val contacts by adminViewModel.contactMessages.collectAsStateWithLifecycle()
    val categories by adminViewModel.categories.collectAsStateWithLifecycle()
    val staticPages by adminViewModel.staticPages.collectAsStateWithLifecycle()

    var section by remember { mutableIntStateOf(0) }

    val sections = listOf(
        strings.adminOverview,
        strings.adminWalletControl,
        strings.adminIdentityFontsColors,
        strings.adminPagesScreens,
        strings.adminUsers,
        strings.adminModeration,
        strings.adminVerifications,
        strings.adminCommunities,
        strings.adminOrdersPayouts,
        strings.adminPackagesAds,
        strings.adminSupportCms
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 98.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(strings.adminTitle, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
            1 -> AdminWalletControlTab(
                current = siteSettings,
                allUsers = allUsers,
                allUsersPrivate = allUsersPrivate,
                transactions = walletTransactions,
                withdrawals = withdrawals,
                onSaveSettings = adminViewModel::saveSiteSettings,
                onAdjustUserWallet = { uid, name, ver, ban, pkg, wDelta, pDelta, note ->
                    adminViewModel.updateUserAdmin(uid, ver, ban, pkg, wDelta, pDelta, 0L, name, note)
                }
            )
            2 -> AdminIdentityFontsColorsTab(
                current = siteSettings,
                onCustomFontSaved = onCustomFontSaved,
                onSave = adminViewModel::saveSiteSettings
            )
            3 -> AdminPagesScreensTab(
                current = siteSettings,
                onSave = adminViewModel::saveSiteSettings
            )
            4 -> {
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
                                    if (role != null) Text(role.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                                }
                                Text("@${u.username} · ${priv?.email ?: ""} · Wallet: $${priv?.walletBalance ?: 0.0} · Pts: ${priv?.pointsBalance ?: 0L} · ${if (u.banned) "BANNED" else "Active"}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onOpenManageUser(u.userId) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(strings.manageUserTitle) }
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
            5 -> AdminPostsAndReportsTab(
                posts = allPosts,
                reports = reports,
                onPinOrBoost = adminViewModel::pinOrBoostPost,
                onDeletePost = adminViewModel::deletePost,
                onResolveReport = adminViewModel::resolveReport
            )
            6 -> AdminVerificationsTab(
                requests = verifications,
                onReview = adminViewModel::reviewVerification
            )
            7 -> AdminCommunitiesTab(
                communities = communities,
                onVerifyBoost = adminViewModel::verifyCommunity,
                onDelete = adminViewModel::deleteCommunity
            )
            8 -> AdminOrdersAndWithdrawalsTab(
                orders = orders,
                withdrawals = withdrawals,
                onProcessWithdrawal = adminViewModel::processWithdrawal
            )
            9 -> AdminPackagesAndAdsTab(
                packages = packages,
                ads = ads,
                onSavePackage = adminViewModel::savePackage,
                onDeletePackage = adminViewModel::deletePackage,
                onUpdateAdStatus = adminViewModel::updateAdStatus
            )
            10 -> AdminSupportAndCmsTab(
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
                            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = BrandBlue)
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
