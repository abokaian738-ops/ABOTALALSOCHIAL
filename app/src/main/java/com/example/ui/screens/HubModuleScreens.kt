package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryItem
import com.example.data.model.HubEntryItem
import com.example.data.model.HubItem
import com.example.data.model.MeritAwardItem
import com.example.data.model.StaticPageItem
import com.example.data.model.SupportTicketItem
import com.example.data.model.UserPublic
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.components.meritDrawable
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue

@Composable
fun HubModuleScreen(
    initialKind: String,
    currentUser: UserPublic,
    allUsers: List<UserPublic>,
    hubItems: List<HubItem>,
    selectedItemEntries: List<HubEntryItem>,
    merits: List<MeritAwardItem>,
    supportTickets: List<SupportTicketItem>,
    staticPages: List<StaticPageItem>,
    onSelectHubItem: (HubItem?) -> Unit,
    onOpenCreateHubItem: (String) -> Unit,
    onAddHubEntry: (HubItem, entryType: String, text: String, amount: Double) -> Unit,
    onUpdateEntryStatus: (itemId: String, entryId: String, status: String) -> Unit,
    onOpenSendMerit: () -> Unit,
    onCreateSupportTicket: (subject: String, category: String, message: String) -> Unit,
    onSubmitContactMessage: (name: String, email: String, subject: String, message: String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var activeKind by remember(initialKind) { mutableStateOf(initialKind) }
    var activeDetailItem by remember { mutableStateOf<HubItem?>(null) }

    BackHandler {
        if (activeDetailItem != null) {
            activeDetailItem = null
            onSelectHubItem(null)
        } else {
            onBack()
        }
    }

    LaunchedEffect(activeDetailItem?.id) {
        onSelectHubItem(activeDetailItem)
    }

    val titleMap = mapOf(
        "blog" to "Blogs",
        "forum_thread" to "Forums",
        "job" to "Jobs",
        "course" to "Courses",
        "funding" to "Funding Campaigns",
        "offer" to "Offers & Coupons",
        "movie" to "Movies",
        "game" to "Games",
        "directory" to "Directory",
        "live_room" to "Live Rooms",
        "merits" to strings.merits,
        "support" to "Support & Contact Us",
        "static_pages" to "Site Information Pages"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    if (activeDetailItem != null) {
                        activeDetailItem = null
                        onSelectHubItem(null)
                    } else {
                        onBack()
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Text(
                    text = activeDetailItem?.title ?: (titleMap[activeKind] ?: strings.hubsNav),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                if (activeDetailItem == null && activeKind !in listOf("merits", "support", "static_pages")) {
                    IconButton(onClick = { onOpenCreateHubItem(activeKind) }, modifier = Modifier.testTag("hub_create_button")) {
                        Icon(Icons.Filled.Add, contentDescription = strings.createBtn, tint = Color.White)
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }
        }

        if (activeDetailItem != null) {
            HubDetailView(
                item = activeDetailItem!!,
                currentUserId = currentUser.userId,
                entries = selectedItemEntries,
                onSubmitEntry = { type, text, amt -> onAddHubEntry(activeDetailItem!!, type, text, amt) },
                onUpdateStatus = { entryId, status -> onUpdateEntryStatus(activeDetailItem!!.id, entryId, status) }
            )
            return@Column
        }

        when (activeKind) {
            "merits" -> MeritsHubView(allUsers = allUsers, merits = merits, myBalance = currentUser.meritsBalance, onOpenSendMerit = onOpenSendMerit)
            "support" -> SupportAndContactView(
                currentUser = currentUser,
                tickets = supportTickets,
                onCreateTicket = onCreateSupportTicket,
                onSendContact = onSubmitContactMessage
            )
            "static_pages" -> StaticPagesView(staticPages)
            else -> {
                val filtered = hubItems.filter { it.kind == activeKind }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Explore,
                                title = "No ${titleMap[activeKind] ?: activeKind} yet",
                                subtitle = "Tap + in the top bar to publish the first real entry."
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            HubItemCard(item = item, onClick = { activeDetailItem = item })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubItemCard(item: HubItem, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.category, style = MaterialTheme.typography.labelSmall, color = BrandBlue, fontWeight = FontWeight.SemiBold)
                Text(formatTimestamp(item.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (item.summary.isNotBlank()) {
                Text(item.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (item.kind == "funding" && item.priceOrGoal > 0) {
                val pct = (item.raisedAmount / item.priceOrGoal).toFloat().coerceIn(0f, 1f)
                LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth())
                Text("Raised $${item.raisedAmount} of $${item.priceOrGoal}", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
            } else if (item.kind == "offer" && item.discountPercent > 0) {
                Text("${item.discountPercent}% OFF · Code: ${item.couponCode.ifBlank { "ACTIVE" }}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            } else if (item.priceOrGoal > 0) {
                Text("${if (item.kind == "job") "Salary" else "Price"}: $${item.priceOrGoal}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Text("By ${item.authorName} · ${item.repliesCount} responses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HubDetailView(
    item: HubItem,
    currentUserId: String,
    entries: List<HubEntryItem>,
    onSubmitEntry: (entryType: String, text: String, amount: Double) -> Unit,
    onUpdateStatus: (entryId: String, status: String) -> Unit
) {
    var draftText by remember { mutableStateOf("") }
    var donationAmount by remember { mutableStateOf("10") }
    val isOwner = item.authorId == currentUserId

    val entryType = when (item.kind) {
        "job" -> "application"
        "course" -> "enrollment"
        "funding" -> "donation"
        else -> "reply"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${item.kind.uppercase()} · ${item.category}", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                    Text(item.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Published by ${item.authorName} · ${formatTimestamp(item.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (item.location.isNotBlank()) Text("Location: ${item.location}", style = MaterialTheme.typography.bodySmall)
                    if (item.externalUrl.isNotBlank()) Text("Link: ${item.externalUrl}", style = MaterialTheme.typography.bodySmall, color = BrandBlue)
                    if (item.body.isNotBlank()) {
                        HorizontalDivider()
                        Text(item.body, style = MaterialTheme.typography.bodyLarge)
                    } else if (item.summary.isNotBlank()) {
                        Text(item.summary, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        when (entryType) {
                            "application" -> "Apply Privately"
                            "enrollment" -> "Enroll in Course"
                            "donation" -> "Contribute to Funding Campaign"
                            else -> if (item.kind == "live_room") "Live Room Chat" else "Discussion & Replies"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (entryType == "donation") {
                        OutlinedTextField(
                            value = donationAmount,
                            onValueChange = { donationAmount = it },
                            label = { Text("Contribution Amount ($)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        label = {
                            Text(
                                when (entryType) {
                                    "application" -> "Cover note / qualifications"
                                    "enrollment" -> "Enrollment note"
                                    else -> "Write a message..."
                                }
                            )
                        },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val amt = donationAmount.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                            onSubmitEntry(entryType, draftText, amt)
                            draftText = ""
                        },
                        enabled = draftText.isNotBlank() || (entryType == "donation" && (donationAmount.toDoubleOrNull() ?: 0.0) > 0.0),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            when (entryType) {
                                "application" -> "Submit Application"
                                "enrollment" -> "Enroll Now"
                                "donation" -> "Donate"
                                else -> "Post Reply"
                            }
                        )
                    }
                }
            }
        }

        items(entries, key = { it.id }) { entry ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(entry.userName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text("${entry.status.uppercase()} · ${formatTimestamp(entry.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (entry.amount > 0.0) Text("Amount: $${entry.amount}", style = MaterialTheme.typography.labelMedium, color = BrandBlue)
                    if (entry.text.isNotBlank()) Text(entry.text, style = MaterialTheme.typography.bodyMedium)
                    if (isOwner && (entry.entryType == "application" || entry.entryType == "enrollment")) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onUpdateStatus(entry.id, "reviewed") }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("Approve")
                            }
                            OutlinedButton(onClick = { onUpdateStatus(entry.id, "declined") }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("Decline")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MeritsHubView(
    allUsers: List<UserPublic>,
    merits: List<MeritAwardItem>,
    myBalance: Long,
    onOpenSendMerit: () -> Unit
) {
    val strings = LocalStrings.current
    val leaderboard = remember(allUsers) { allUsers.sortedByDescending { it.meritsReceived }.take(15) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(strings.merits, style = MaterialTheme.typography.labelLarge)
                        Text("$myBalance", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = BrandBlue)
                    }
                    Button(onClick = onOpenSendMerit, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(strings.sendMeritBtn)
                    }
                }
            }
        }
        item { Text("Leaderboard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(leaderboard, key = { it.userId }) { user ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    UserAvatar(fullName = user.fullName, avatarUrl = user.avatarUrl, size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(user.fullName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("${user.meritsReceived} pts", style = MaterialTheme.typography.titleMedium, color = BrandBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("Recent Awards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (merits.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.WorkspacePremium, "No merit awards yet", "Recognize helpful community members with merit badges.")
            }
        } else {
            items(merits, key = { it.id }) { m ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(painter = painterResource(id = meritDrawable(m.category)), contentDescription = m.category, modifier = Modifier.size(34.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${m.senderName} → ${m.receiverName} (+${m.points} ${m.category})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            if (m.note.isNotBlank()) Text(m.note, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportAndContactView(
    currentUser: UserPublic,
    tickets: List<SupportTicketItem>,
    onCreateTicket: (String, String, String) -> Unit,
    onSendContact: (String, String, String, String) -> Unit
) {
    var mode by remember { mutableStateOf("ticket") }
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Technical") }
    var message by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == "ticket", onClick = { mode = "ticket" }, label = { Text("Support Ticket") })
                FilterChip(selected = mode == "contact", onClick = { mode = "contact" }, label = { Text("Contact Admins") })
            }
        }
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (mode == "contact") {
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Reply Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    } else {
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (mode == "ticket") onCreateTicket(subject, category, message)
                            else onSendContact(currentUser.fullName, email, subject, message)
                            subject = ""
                            message = ""
                        },
                        enabled = subject.trim().length >= 2 && message.trim().length >= 2,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(if (mode == "ticket") "Open Support Ticket" else "Send Contact Message")
                    }
                }
            }
        }
        item { Text("My Support Tickets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (tickets.isEmpty()) {
            item { EmptyStateCard(Icons.AutoMirrored.Filled.HelpOutline, "No support tickets", "Any ticket you open and Admin replies appear here.") }
        } else {
            items(tickets, key = { it.id }) { t ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(t.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(t.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                        }
                        Text(t.message, style = MaterialTheme.typography.bodyMedium)
                        if (t.adminReply.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
                                Text("Admin Reply: ${t.adminReply}", modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaticPagesView(pages: List<StaticPageItem>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (pages.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Description,
                    title = "No custom pages published",
                    subtitle = "Admins can create Terms, Privacy Policy, or Help pages from the Admin Panel."
                )
            }
        } else {
            items(pages, key = { it.id }) { page ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(page.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("/${page.slug}", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                        Text(page.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

/**
 * Full-Screen Hub Item Creator
 */
@Composable
fun CreateHubItemScreen(
    kind: String,
    categories: List<CategoryItem>,
    onBack: () -> Unit,
    onCreate: (title: String, category: String, summary: String, body: String, location: String, goal: Double, discount: Long, coupon: String, url: String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val catNames = remember(categories, kind) {
        categories.filter { it.module == kind || it.module == "general" }.map { it.name }
    }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(catNames.firstOrNull() ?: "General") }
    var summary by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var priceOrGoal by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf("") }
    var coupon by remember { mutableStateOf("") }
    var externalUrl by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text("Publish ${kind.replace('_', ' ').replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (catNames.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(catNames) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Details / Content") }, minLines = 4, modifier = Modifier.fillMaxWidth())
            if (kind in listOf("job", "directory", "offer")) {
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            if (kind in listOf("job", "course", "funding", "offer")) {
                OutlinedTextField(value = priceOrGoal, onValueChange = { priceOrGoal = it }, label = { Text(if (kind == "funding") "Goal Amount ($)" else "Price / Salary ($)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            if (kind == "offer") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = discount, onValueChange = { discount = it }, label = { Text("Discount %") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = coupon, onValueChange = { coupon = it }, label = { Text("Coupon Code") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
            if (kind in listOf("movie", "game", "directory", "live_room")) {
                OutlinedTextField(value = externalUrl, onValueChange = { externalUrl = it }, label = { Text("External Stream / Link URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            Button(
                onClick = {
                    onCreate(
                        title, category, summary, body, location,
                        priceOrGoal.toDoubleOrNull() ?: 0.0,
                        discount.toLongOrNull() ?: 0L,
                        coupon, externalUrl
                    )
                    onBack()
                },
                enabled = title.trim().length >= 2,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Text(strings.publishPost, fontWeight = FontWeight.Bold)
            }
        }
    }
}
