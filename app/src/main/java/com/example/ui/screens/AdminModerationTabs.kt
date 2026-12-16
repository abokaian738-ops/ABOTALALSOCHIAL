package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdCampaignItem
import com.example.data.model.CategoryItem
import com.example.data.model.CommunityItem
import com.example.data.model.ContactMessageItem
import com.example.data.model.MarketplaceOrder
import com.example.data.model.PostItem
import com.example.data.model.ProPackageItem
import com.example.data.model.ReportItem
import com.example.data.model.StaticPageItem
import com.example.data.model.SupportTicketItem
import com.example.data.model.VerificationRequestItem
import com.example.data.model.WithdrawalRequestItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.BrandIndigo

@Composable
fun AdminPostsAndReportsTab(
    posts: List<PostItem>,
    reports: List<ReportItem>,
    onPinOrBoost: (String, Boolean, Boolean) -> Unit,
    onDeletePost: (String) -> Unit,
    onResolveReport: (ReportItem, String, String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Reports Queue (${reports.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (reports.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.Flag, "No reports", "User-submitted moderation reports appear here.") }
        } else {
            items(reports, key = { it.id }) { rep ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${rep.targetType.uppercase()} (${rep.targetId}) · ${rep.status.uppercase()}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Reported by ${rep.reporterName}: ${rep.reason}", style = MaterialTheme.typography.bodySmall)
                        if (rep.status == "open") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onResolveReport(rep, "resolved", "Action taken") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Resolve") }
                                OutlinedButton(onClick = { onResolveReport(rep, "dismissed", "Dismissed") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Dismiss") }
                            }
                        }
                    }
                }
            }
        }
        item { Text("All Posts Moderation (${posts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(posts, key = { it.id }) { post ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${post.authorName} · ${post.postType} (${post.privacy})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(post.text.ifBlank { post.mediaUrl }, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onPinOrBoost(post.id, !post.pinned, post.boosted) }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(if (post.pinned) "Unpin" else "Pin")
                        }
                        OutlinedButton(onClick = { onPinOrBoost(post.id, post.pinned, !post.boosted) }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(if (post.boosted) "Unboost" else "Boost")
                        }
                        OutlinedButton(onClick = { onDeletePost(post.id) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Delete") }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminVerificationsTab(
    requests: List<VerificationRequestItem>,
    onReview: (VerificationRequestItem, Boolean, String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (requests.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.Verified, "No verification requests", "Pending badge verification requests appear here.") }
        } else {
            items(requests, key = { it.id }) { req ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${req.fullName} (@${req.username}) · ${req.status.uppercase()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (req.documentInfo.isNotBlank()) Text("Proof: ${req.documentInfo}", style = MaterialTheme.typography.bodySmall)
                        Text(req.reason, style = MaterialTheme.typography.bodyMedium)
                        if (req.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onReview(req, true, "Verified by Admin") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Approve") }
                                OutlinedButton(onClick = { onReview(req, false, "Insufficient proof") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Decline") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCommunitiesTab(
    communities: List<CommunityItem>,
    onVerifyBoost: (String, Boolean, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(communities, key = { it.id }) { c ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${c.kind.uppercase()}: ${c.title} (${c.memberIds.size} members)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onVerifyBoost(c.id, !c.verified, c.boosted) }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(if (c.verified) "Unverify" else "Verify")
                        }
                        OutlinedButton(onClick = { onVerifyBoost(c.id, c.verified, !c.boosted) }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(if (c.boosted) "Unboost" else "Boost")
                        }
                        OutlinedButton(onClick = { onDelete(c.id) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Delete") }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminOrdersAndWithdrawalsTab(
    orders: List<MarketplaceOrder>,
    withdrawals: List<WithdrawalRequestItem>,
    onProcessWithdrawal: (WithdrawalRequestItem, String, String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Withdrawal Requests (${withdrawals.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(withdrawals, key = { it.id }) { wd ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("@${wd.username} · $${wd.amount} (${wd.method}) · ${wd.status.uppercase()}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Account: ${wd.accountDetails}", style = MaterialTheme.typography.bodySmall)
                    if (wd.status == "pending") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onProcessWithdrawal(wd, "paid", "Processed") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Mark Paid") }
                            OutlinedButton(onClick = { onProcessWithdrawal(wd, "declined", "Refunded") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Decline & Refund") }
                        }
                    }
                }
            }
        }
        item { Text("Marketplace Orders (${orders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(orders, key = { it.id }) { ord ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("${ord.productTitle} x${ord.quantity} · $${ord.totalAmount} · ${ord.status.uppercase()}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("${ord.buyerName} -> ${ord.sellerName}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun AdminPackagesAndAdsTab(
    packages: List<ProPackageItem>,
    ads: List<AdCampaignItem>,
    onSavePackage: (String, Double, Long, Boolean, Long, String) -> Unit,
    onDeletePackage: (String) -> Unit,
    onUpdateAdStatus: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("9.99") }
    var days by remember { mutableStateOf("30") }
    var boostQuota by remember { mutableStateOf("5") }
    var features by remember { mutableStateOf("Verified badge + Priority Boosts") }
    var verified by remember { mutableStateOf(true) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create Pro Package", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Package Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Days") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = boostQuota, onValueChange = { boostQuota = it }, label = { Text("Boosts") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = features, onValueChange = { features = it }, label = { Text("Features") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Includes Verified Badge"); Switch(checked = verified, onCheckedChange = { verified = it })
                    }
                    Button(
                        onClick = { onSavePackage(name, price.toDoubleOrNull() ?: 0.0, days.toLongOrNull() ?: 30L, verified, boostQuota.toLongOrNull() ?: 0L, features); name = "" },
                        enabled = name.trim().length >= 2,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Publish Package") }
                }
            }
        }
        items(packages, key = { it.id }) { pkg ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${pkg.name} ($${pkg.price} / ${pkg.periodDays}d)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(pkg.features, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = { onDeletePackage(pkg.id) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Delete") }
                }
            }
        }
        item { Text("Ads Campaigns Moderation (${ads.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(ads, key = { it.id }) { ad ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${ad.title} · $${ad.budget} · ${ad.status.uppercase()}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { onUpdateAdStatus(ad.id, "active") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Approve") }
                        OutlinedButton(onClick = { onUpdateAdStatus(ad.id, "paused") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Pause") }
                        OutlinedButton(onClick = { onUpdateAdStatus(ad.id, "rejected") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Reject") }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSupportAndCmsTab(
    tickets: List<SupportTicketItem>,
    contacts: List<ContactMessageItem>,
    categories: List<CategoryItem>,
    staticPages: List<StaticPageItem>,
    onReplyTicket: (String, String, String) -> Unit,
    onMarkContactReviewed: (String) -> Unit,
    onSaveCategory: (String, String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveStaticPage: (String, String, String) -> Unit,
    onDeleteStaticPage: (String) -> Unit
) {
    var catModule by remember { mutableStateOf("marketplace") }
    var catName by remember { mutableStateOf("") }
    var pageSlug by remember { mutableStateOf("") }
    var pageTitle by remember { mutableStateOf("") }
    var pageContent by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Support Tickets (${tickets.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(tickets, key = { it.id }) { t ->
            var reply by remember(t.id) { mutableStateOf(t.adminReply) }
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${t.subject} (${t.status}) - ${t.userName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(t.message, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Admin Reply") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onReplyTicket(t.id, "in_progress", reply) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Send Reply") }
                        OutlinedButton(onClick = { onReplyTicket(t.id, "closed", reply) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Close") }
                    }
                }
            }
        }

        item { Text("Contact Messages (${contacts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(contacts, key = { it.id }) { msg ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${msg.subject} (${msg.status})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${msg.name} · ${msg.email}: ${msg.message}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (msg.status == "new") {
                        OutlinedButton(onClick = { onMarkContactReviewed(msg.id) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Reviewed") }
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Categories Manager (${categories.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = catModule, onValueChange = { catModule = it }, label = { Text("Module") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = catName, onValueChange = { catName = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = { onSaveCategory(catModule, catName, ""); catName = "" },
                        enabled = catName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Add Category") }
                    categories.forEach { cat ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${cat.module} / ${cat.name}", style = MaterialTheme.typography.bodySmall, color = BrandIndigo)
                            OutlinedButton(onClick = { onDeleteCategory(cat.id) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Delete") }
                        }
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Static CMS Pages (${staticPages.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = pageSlug, onValueChange = { pageSlug = it }, label = { Text("Slug (e.g. terms, privacy)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pageTitle, onValueChange = { pageTitle = it }, label = { Text("Page Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pageContent, onValueChange = { pageContent = it }, label = { Text("Page Content") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { onSaveStaticPage(pageSlug, pageTitle, pageContent); pageSlug = ""; pageTitle = ""; pageContent = "" },
                        enabled = pageSlug.trim().length >= 2 && pageTitle.trim().length >= 2 && pageContent.trim().length >= 2,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Save Static Page") }
                    staticPages.forEach { pg ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${pg.title} (/${pg.slug})", style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = { onDeleteStaticPage(pg.id) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}
