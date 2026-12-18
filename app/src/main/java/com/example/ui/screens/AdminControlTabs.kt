package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.UploadFile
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SiteSettings
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.data.model.WalletTransactionItem
import com.example.data.model.WithdrawalRequestItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.formatTimestamp
import com.example.ui.components.parseColorHex
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldSuccess
import java.io.File

@Composable
fun AdminWalletControlTab(
    current: SiteSettings,
    allUsers: List<UserPublic>,
    allUsersPrivate: List<UserPrivate>,
    transactions: List<WalletTransactionItem>,
    withdrawals: List<WithdrawalRequestItem>,
    onSaveSettings: (SiteSettings) -> Unit,
    onAdjustUserWallet: (targetUid: String, targetName: String, verified: Boolean, banned: Boolean, proPkg: String, walletDelta: Double, pointsDelta: Long, note: String) -> Unit
) {
    val strings = LocalStrings.current
    var state by remember(current) { mutableStateOf(current) }
    val privMap = remember(allUsersPrivate) { allUsersPrivate.associateBy { it.userId } }
    val totalPlatformBalance = remember(allUsersPrivate) { allUsersPrivate.sumOf { it.walletBalance } }
    val totalPlatformPoints = remember(allUsersPrivate) { allUsersPrivate.sumOf { it.pointsBalance } }
    val pendingWithdrawals = remember(withdrawals) { withdrawals.count { it.status == "pending" } }

    var selectedUser by remember(allUsers) { mutableStateOf(allUsers.firstOrNull()) }
    var walletDelta by remember { mutableStateOf("10") }
    var pointsDelta by remember { mutableStateOf("0") }
    var auditNote by remember { mutableStateOf("Admin balance grant") }

    val currency = state.currencySymbol.ifBlank { "$" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiSurface(
                    label = "Total Wallet Funds",
                    value = "$currency${"%.2f".format(totalPlatformBalance)}",
                    tint = BrandBlue,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiSurface(
                    label = "Platform Points",
                    value = "$totalPlatformPoints",
                    tint = EmeraldSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiSurface(
                    label = "Pending Payouts",
                    value = "$pendingWithdrawals",
                    tint = CrimsonRed,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiSurface(
                    label = "Ledger Entries",
                    value = "${transactions.size}",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Wallet Policies Card
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.walletSettingsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.currencySymbol,
                            onValueChange = { state = state.copy(currencySymbol = it) },
                            label = { Text("Currency") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = state.pointsPerCurrency.toString(),
                            onValueChange = { state = state.copy(pointsPerCurrency = (it.toLongOrNull() ?: 100L).coerceAtLeast(10L)) },
                            label = { Text("Pts / $currency 1") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.minWithdrawal.toString(),
                            onValueChange = { state = state.copy(minWithdrawal = it.toDoubleOrNull() ?: 10.0) },
                            label = { Text("Min Withdraw") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = state.transferFeePercent.toString(),
                            onValueChange = { state = state.copy(transferFeePercent = it.toDoubleOrNull() ?: 0.0) },
                            label = { Text("Fee %") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = state.welcomeBonus.toString(),
                        onValueChange = { state = state.copy(welcomeBonus = it.toDoubleOrNull() ?: 0.0) },
                        label = { Text("Welcome Bonus ($currency)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AdminToggleRow("Wallet System Active", state.walletEnabled) { state = state.copy(walletEnabled = it) }
                    AdminToggleRow("Points Rewards Active", state.pointsEnabled) { state = state.copy(pointsEnabled = it) }
                    AdminToggleRow("Merits System Active", state.meritsEnabled) { state = state.copy(meritsEnabled = it) }
                    Button(
                        onClick = { onSaveSettings(state) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("admin_save_wallet_settings")
                    ) { Text(strings.saveSettingsBtn, fontWeight = FontWeight.Bold) }
                }
            }
        }

        // Direct Credit / Deduct per Member
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.creditDeductWallet, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(allUsers, key = { it.userId }) { u ->
                            val bal = privMap[u.userId]?.walletBalance ?: 0.0
                            FilterChip(
                                selected = selectedUser?.userId == u.userId,
                                onClick = { selectedUser = u },
                                label = { Text("${u.fullName} ($currency${"%.0f".format(bal)})") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = walletDelta,
                            onValueChange = { walletDelta = it },
                            label = { Text("Wallet (+/-)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pointsDelta,
                            onValueChange = { pointsDelta = it },
                            label = { Text("Points (+/-)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = auditNote,
                        onValueChange = { auditNote = it },
                        label = { Text("Audit Ledger Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            selectedUser?.let { u ->
                                onAdjustUserWallet(
                                    u.userId,
                                    u.fullName,
                                    u.verified,
                                    u.banned,
                                    u.proPackage,
                                    walletDelta.toDoubleOrNull() ?: 0.0,
                                    pointsDelta.toLongOrNull() ?: 0L,
                                    auditNote
                                )
                            }
                        },
                        enabled = selectedUser != null,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) { Text(strings.confirmBtn, fontWeight = FontWeight.Bold) }
                }
            }
        }

        // Global Audit Ledger
        item {
            Text("${strings.walletLedgerTitle} (${transactions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (transactions.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.AccountBalanceWallet, strings.walletLedgerTitle, "No wallet ledger records yet.")
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${tx.type.uppercase()} · ${tx.senderName} → ${tx.receiverName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            if (tx.note.isNotBlank()) Text(tx.note, style = MaterialTheme.typography.bodySmall)
                            Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "$currency${"%.2f".format(tx.amount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.amount >= 0.0) BrandBlue else CrimsonRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminIdentityFontsColorsTab(
    current: SiteSettings,
    onCustomFontSaved: (localPath: String, fontName: String) -> Unit,
    onSave: (SiteSettings) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var state by remember(current) { mutableStateOf(current) }
    var fontMessage by remember { mutableStateOf<String?>(null) }

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                var displayName = "CustomFont.ttf"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx >= 0) {
                        displayName = cursor.getString(nameIdx) ?: displayName
                    }
                }
                val dest = File(context.filesDir, "custom_abotalal_font.ttf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                onCustomFontSaved(dest.absolutePath, displayName)
                state = state.copy(fontFamilyKey = "custom", customFontName = displayName)
                fontMessage = "Loaded font: $displayName"
            }.onFailure {
                fontMessage = it.localizedMessage ?: "Invalid font file"
            }
        }
    }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) state = state.copy(logoUrl = uri.toString())
    }

    val colorPresets = listOf(
        Triple("ABOTALAL Royal", "#1565C0", "#D32F2F"),
        Triple("Midnight Ruby", "#0D47A1", "#C62828"),
        Triple("Azure Gold", "#1E88E5", "#F59E0B"),
        Triple("Emerald Crimson", "#0F766E", "#DC2626")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Identity
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("App Brand Identity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = state.siteTitle, onValueChange = { state = state.copy(siteTitle = it) }, label = { Text("App Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = state.siteTagline, onValueChange = { state = state.copy(siteTagline = it) }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = state.footerText, onValueChange = { state = state.copy(footerText = it) }, label = { Text(strings.footerTextLabel) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Logo")
                    }
                    OutlinedTextField(value = state.logoUrl, onValueChange = { state = state.copy(logoUrl = it) }, label = { Text("Logo URL") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        // Fonts & Custom Font Uploader
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.FontDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(strings.bundledFontsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        listOf(
                            "cairo" to "Cairo (Arabic)",
                            "tajawal" to "Tajawal",
                            "almarai" to "Almarai",
                            "poppins" to "Poppins",
                            "custom" to (state.customFontName.ifBlank { "Custom" })
                        )
                    ) { (key, label) ->
                        FilterChip(
                            selected = state.fontFamilyKey == key,
                            onClick = { state = state.copy(fontFamilyKey = key) },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*")) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("admin_upload_font_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.uploadCustomFont)
                }
                fontMessage?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                }
            }
        }

        // Color System & Live Preview
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(strings.colorSystemTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                // Live Preview Strip
                val pColor = parseColorHex(state.primaryColorHex, BrandBlue)
                val sColor = parseColorHex(state.secondaryColorHex, CrimsonRed)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = parseColorHex(state.surfaceColorHex, Color.White),
                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(pColor, sColor))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.siteTitle.ifBlank { "ABOTALAL" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = pColor)
                            Text(state.siteTagline, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(pColor, sColor)))
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(colorPresets) { (name, prim, sec) ->
                        FilterChip(
                            selected = state.primaryColorHex.equals(prim, true) && state.secondaryColorHex.equals(sec, true),
                            onClick = { state = state.copy(primaryColorHex = prim, secondaryColorHex = sec) },
                            label = { Text(name) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.primaryColorHex, onValueChange = { state = state.copy(primaryColorHex = it) }, label = { Text(strings.primaryColorLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = state.secondaryColorHex, onValueChange = { state = state.copy(secondaryColorHex = it) }, label = { Text(strings.accentRedLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.backgroundColorHex, onValueChange = { state = state.copy(backgroundColorHex = it) }, label = { Text(strings.bgColorLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = state.surfaceColorHex, onValueChange = { state = state.copy(surfaceColorHex = it) }, label = { Text(strings.surfaceColorLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        Button(
            onClick = { onSave(state) },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("admin_save_identity_button")
        ) { Text(strings.saveSettingsBtn, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun AdminPagesScreensTab(
    current: SiteSettings,
    onSave: (SiteSettings) -> Unit
) {
    val strings = LocalStrings.current
    var state by remember(current) { mutableStateOf(current) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(strings.adminPagesScreens, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = state.siteEmail, onValueChange = { state = state.copy(siteEmail = it) }, label = { Text("System Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = state.maxPostLength.toString(), onValueChange = { state = state.copy(maxPostLength = it.toLongOrNull() ?: 5000L) }, label = { Text("Max Post Characters") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = state.censoredWords, onValueChange = { state = state.copy(censoredWords = it) }, label = { Text("Censored Words (comma-separated)") }, modifier = Modifier.fillMaxWidth())

        Text("Feed & Social Screens", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        AdminToggleRow("Stories Carousel (${strings.storiesTitle})", state.storiesEnabled) { state = state.copy(storiesEnabled = it) }
        AdminToggleRow("Friend Suggestions (${strings.friendSuggestionsTitle})", state.friendSuggestionsEnabled) { state = state.copy(friendSuggestionsEnabled = it) }
        AdminToggleRow("6 Animated Reactions", state.reactionsEnabled) { state = state.copy(reactionsEnabled = it) }
        AdminToggleRow("Reels (${strings.reelsFilter})", state.reelsEnabled) { state = state.copy(reelsEnabled = it) }
        AdminToggleRow("Watch Videos", state.watchEnabled) { state = state.copy(watchEnabled = it) }

        Text("Modules & Services Screens", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        AdminToggleRow("Maintenance Mode", state.maintenanceMode) { state = state.copy(maintenanceMode = it) }
        AdminToggleRow("Registration Open", state.registrationOpen) { state = state.copy(registrationOpen = it) }
        AdminToggleRow("Ads Campaigns", state.adsEnabled) { state = state.copy(adsEnabled = it) }
        AdminToggleRow("Pro Packages", state.packagesEnabled) { state = state.copy(packagesEnabled = it) }
        AdminToggleRow("Marketplace", state.marketplaceEnabled) { state = state.copy(marketplaceEnabled = it) }
        AdminToggleRow("Blogs", state.blogsEnabled) { state = state.copy(blogsEnabled = it) }
        AdminToggleRow("Forums", state.forumsEnabled) { state = state.copy(forumsEnabled = it) }
        AdminToggleRow("Jobs", state.jobsEnabled) { state = state.copy(jobsEnabled = it) }
        AdminToggleRow("Courses", state.coursesEnabled) { state = state.copy(coursesEnabled = it) }
        AdminToggleRow("Funding", state.fundingEnabled) { state = state.copy(fundingEnabled = it) }
        AdminToggleRow("Offers", state.offersEnabled) { state = state.copy(offersEnabled = it) }
        AdminToggleRow("Movies", state.moviesEnabled) { state = state.copy(moviesEnabled = it) }
        AdminToggleRow("Games", state.gamesEnabled) { state = state.copy(gamesEnabled = it) }
        AdminToggleRow("Directory", state.directoryEnabled) { state = state.copy(directoryEnabled = it) }
        AdminToggleRow("Live Rooms", state.liveEnabled) { state = state.copy(liveEnabled = it) }
        AdminToggleRow("Support Desk", state.supportEnabled) { state = state.copy(supportEnabled = it) }

        Button(
            onClick = { onSave(state) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("admin_save_pages_button")
        ) { Text(strings.saveSettingsBtn, fontWeight = FontWeight.Bold) }
    }
}

/**
 * Full-Screen Member & Wallet Management Screen (replaces AdminEditUserDialog)
 */
@Composable
fun AdminManageUserScreen(
    user: UserPublic,
    userPrivate: UserPrivate?,
    onBack: () -> Unit,
    onSave: (verified: Boolean, banned: Boolean, proPackage: String, walletDelta: Double, pointsDelta: Long, meritsDelta: Long, note: String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var verified by remember(user.userId) { mutableStateOf(user.verified) }
    var banned by remember(user.userId) { mutableStateOf(user.banned) }
    var proPackage by remember(user.userId) { mutableStateOf(user.proPackage) }
    var walletDelta by remember { mutableStateOf("0") }
    var pointsDelta by remember { mutableStateOf("0") }
    var meritsDelta by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("Admin adjustment") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text("${strings.manageUserTitle}: ${user.fullName}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("@${user.username} · ${userPrivate?.email ?: ""}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Wallet: $${"%.2f".format(userPrivate?.walletBalance ?: 0.0)} · Points: ${userPrivate?.pointsBalance ?: 0L} · Merits: ${user.meritsBalance}", style = MaterialTheme.typography.bodySmall)
                }
            }
            AdminToggleRow("Verified Badge", verified) { verified = it }
            AdminToggleRow("Banned", banned) { banned = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("free", "pro", "vip").forEach { pkg ->
                    FilterChip(selected = proPackage == pkg, onClick = { proPackage = pkg }, label = { Text(pkg.uppercase()) })
                }
            }
            OutlinedTextField(value = walletDelta, onValueChange = { walletDelta = it }, label = { Text("Adjust Wallet Balance (+/-)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = pointsDelta, onValueChange = { pointsDelta = it }, label = { Text("Adjust Points (+/-)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = meritsDelta, onValueChange = { meritsDelta = it }, label = { Text("Adjust Merits (+/-)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Audit Reason") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSave(
                        verified, banned, proPackage,
                        walletDelta.toDoubleOrNull() ?: 0.0,
                        pointsDelta.toLongOrNull() ?: 0L,
                        meritsDelta.toLongOrNull() ?: 0L,
                        note
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.confirmBtn, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun AdminKpiSurface(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = tint)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
