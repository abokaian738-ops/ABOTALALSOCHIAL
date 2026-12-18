package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AdCampaignItem
import com.example.data.model.MarketplaceOrder
import com.example.data.model.MarketplaceProduct
import com.example.data.model.MonetizationPlanItem
import com.example.data.model.ProPackageItem
import com.example.data.model.SiteSettings
import com.example.data.model.UserPrivate
import com.example.data.model.UserPublic
import com.example.data.model.WalletTransactionItem
import com.example.data.model.WithdrawalRequestItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.components.formatTimestamp
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldSuccess

@Composable
fun CommerceHubScreen(
    initialTab: String,
    currentUser: UserPublic,
    mePrivate: UserPrivate,
    siteSettings: SiteSettings,
    products: List<MarketplaceProduct>,
    orders: List<MarketplaceOrder>,
    walletTransactions: List<WalletTransactionItem>,
    withdrawals: List<WithdrawalRequestItem>,
    packages: List<ProPackageItem>,
    adsCampaigns: List<AdCampaignItem>,
    monetizationPlans: List<MonetizationPlanItem>,
    onOpenCreateProduct: () -> Unit,
    onOpenCheckout: (MarketplaceProduct) -> Unit,
    onUpdateOrderStatus: (MarketplaceOrder, String) -> Unit,
    onClaimIncomingTransfers: () -> Unit,
    onOpenTransfer: () -> Unit,
    onConvertPoints: (Long) -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenCreateCampaign: () -> Unit,
    onToggleAdOwnerStatus: (AdCampaignItem) -> Unit,
    onRecordAdClick: (AdCampaignItem) -> Unit,
    onRequestProPackage: (ProPackageItem) -> Unit,
    onOpenCreatePlan: () -> Unit,
    onSubscribeMonetizationPlan: (MonetizationPlanItem) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    val currency = siteSettings.currencySymbol.ifBlank { "$" }
    val pointsPerCurrency = siteSettings.pointsPerCurrency.coerceAtLeast(10L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 98.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White)
                }
                Text(
                    text = when (activeTab) {
                        "market" -> strings.marketplaceNav
                        "wallet" -> strings.walletAndMerits
                        "packages" -> "Pro Packages"
                        "ads" -> strings.campaignsTitle
                        else -> "Creator Monetization"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                when (activeTab) {
                    "market" -> IconButton(onClick = onOpenCreateProduct) { Icon(Icons.Filled.Add, contentDescription = strings.createBtn, tint = Color.White) }
                    "ads" -> IconButton(onClick = onOpenCreateCampaign, modifier = Modifier.testTag("campaigns_topbar_add")) { Icon(Icons.Filled.Add, contentDescription = strings.createCampaignTitle, tint = Color.White) }
                    "monetization" -> IconButton(onClick = onOpenCreatePlan) { Icon(Icons.Filled.Add, contentDescription = strings.createBtn, tint = Color.White) }
                    else -> Spacer(Modifier.padding(24.dp))
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                listOf(
                    "ads" to strings.campaignsNav,
                    "wallet" to strings.walletAndMerits,
                    "market" to strings.marketplaceNav,
                    "packages" to "Packages",
                    "monetization" to "Monetization"
                )
            ) { (key, label) ->
                FilterChip(selected = activeTab == key, onClick = { activeTab = key }, label = { Text(label) })
            }
        }

        when (activeTab) {
            "market" -> MarketplaceView(
                currentUserId = currentUser.userId,
                currency = currency,
                products = products,
                orders = orders,
                onCheckout = onOpenCheckout,
                onUpdateOrderStatus = onUpdateOrderStatus
            )
            "wallet" -> WalletView(
                currentUserId = currentUser.userId,
                mePrivate = mePrivate,
                currency = currency,
                pointsPerCurrency = pointsPerCurrency,
                transactions = walletTransactions,
                withdrawals = withdrawals,
                onClaim = onClaimIncomingTransfers,
                onOpenTransfer = onOpenTransfer,
                onConvertPoints = onConvertPoints,
                onOpenWithdraw = onOpenWithdraw
            )
            "packages" -> PackagesView(
                currentPackage = currentUser.proPackage,
                currency = currency,
                packages = packages,
                onSelectPackage = onRequestProPackage
            )
            "ads" -> CampaignsStudioView(
                currentUserId = currentUser.userId,
                currency = currency,
                ads = adsCampaigns,
                onOpenCreate = onOpenCreateCampaign,
                onToggleOwnerStatus = onToggleAdOwnerStatus,
                onRecordAdClick = onRecordAdClick
            )
            "monetization" -> MonetizationView(
                currentUserId = currentUser.userId,
                currency = currency,
                plans = monetizationPlans,
                onSubscribe = onSubscribeMonetizationPlan,
                onOpenCreate = onOpenCreatePlan
            )
        }
    }
}

@Composable
private fun CampaignsStudioView(
    currentUserId: String,
    currency: String,
    ads: List<AdCampaignItem>,
    onOpenCreate: () -> Unit,
    onToggleOwnerStatus: (AdCampaignItem) -> Unit,
    onRecordAdClick: (AdCampaignItem) -> Unit
) {
    val strings = LocalStrings.current
    val uriHandler = LocalUriHandler.current
    val myAds = ads.filter { it.ownerId == currentUserId }
    val totalBudget = myAds.sumOf { it.budget }
    val activeCount = ads.count { it.status == "active" }
    val impressions = ads.sumOf { it.views }
    val clicks = ads.sumOf { it.clicks }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampaignKpiCard(strings.totalBudget, "$currency${"%.2f".format(totalBudget)}", BrandBlue, Modifier.weight(1f))
                CampaignKpiCard(strings.activeCampaigns, "$activeCount", EmeraldSuccess, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampaignKpiCard(strings.totalImpressions, "$impressions", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                CampaignKpiCard(strings.totalClicks, "$clicks", CrimsonRed, Modifier.weight(1f))
            }
        }
        item {
            Button(
                onClick = onOpenCreate,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("create_campaign_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.createCampaignTitle, fontWeight = FontWeight.Bold)
            }
        }
        if (ads.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.Campaign, strings.campaignsTitle, strings.liveAdPreview) }
        } else {
            items(ads, key = { it.id }) { ad ->
                val isMine = ad.ownerId == currentUserId
                val ctr = if (ad.views > 0) (ad.clicks.toDouble() / ad.views) * 100.0 else 0.0
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (ad.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = ad.imageUrl,
                                contentDescription = ad.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(160.dp)
                            )
                        }
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(ad.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (ad.status == "active") EmeraldSuccess.copy(alpha = 0.14f) else BrandBlue.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = ad.status.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ad.status == "active") EmeraldSuccess else BrandBlue,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (ad.description.isNotBlank()) {
                                Text(ad.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "$currency${ad.budget} · ${ad.durationDays}d · ${ad.placement.uppercase()} · ${ad.targetAudience}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${strings.totalImpressions}: ${ad.views} · ${strings.totalClicks}: ${ad.clicks} · CTR: ${"%.1f".format(ctr)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isMine && ad.status in listOf("active", "paused")) {
                                    OutlinedButton(
                                        onClick = { onToggleOwnerStatus(ad) },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) {
                                        Icon(if (ad.status == "active") Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (ad.status == "active") strings.pauseCampaign else strings.resumeCampaign)
                                    }
                                }
                                Button(
                                    onClick = {
                                        onRecordAdClick(ad)
                                        if (ad.targetUrl.startsWith("http", true)) {
                                            runCatching { uriHandler.openUri(ad.targetUrl) }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text(ad.ctaLabel.ifBlank { "Open" }, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
private fun CampaignKpiCard(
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
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = tint)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MarketplaceView(
    currentUserId: String,
    currency: String,
    products: List<MarketplaceProduct>,
    orders: List<MarketplaceOrder>,
    onCheckout: (MarketplaceProduct) -> Unit,
    onUpdateOrderStatus: (MarketplaceOrder, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Active Listings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (products.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.ShoppingBag, "No listings yet", "Tap + in the top bar to list an item for sale.") }
        } else {
            items(products, key = { it.id }) { prod ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(prod.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("$currency${prod.price}", style = MaterialTheme.typography.titleMedium, color = BrandBlue, fontWeight = FontWeight.Bold)
                        }
                        Text("${prod.category} · ${prod.condition} · Stock: ${prod.stock}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (prod.description.isNotBlank()) Text(prod.description, style = MaterialTheme.typography.bodyMedium)
                        if (prod.sellerId != currentUserId && prod.stock > 0 && prod.status == "active") {
                            Button(onClick = { onCheckout(prod) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("Buy with Wallet")
                            }
                        } else if (prod.sellerId == currentUserId) {
                            Text("Your listing (${prod.status})", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                        }
                    }
                }
            }
        }

        if (orders.isNotEmpty()) {
            item { Text("My Orders (${orders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(orders, key = { it.id }) { ord ->
                val isSeller = ord.sellerId == currentUserId
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${ord.productTitle} x${ord.quantity}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(ord.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                        }
                        Text("Total: $currency${ord.totalAmount} · Ship to: ${ord.shippingAddress}", style = MaterialTheme.typography.bodySmall)
                        if (isSeller && ord.status == "pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdateOrderStatus(ord, "shipped") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Mark Shipped") }
                                OutlinedButton(onClick = { onUpdateOrderStatus(ord, "cancelled") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
                            }
                        } else if (!isSeller && ord.status == "shipped") {
                            Button(onClick = { onUpdateOrderStatus(ord, "delivered") }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Confirm Delivered") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletView(
    currentUserId: String,
    mePrivate: UserPrivate,
    currency: String,
    pointsPerCurrency: Long,
    transactions: List<WalletTransactionItem>,
    withdrawals: List<WithdrawalRequestItem>,
    onClaim: () -> Unit,
    onOpenTransfer: () -> Unit,
    onConvertPoints: (Long) -> Unit,
    onOpenWithdraw: () -> Unit
) {
    val unclaimedCount = transactions.count { it.receiverId == currentUserId && !it.claimed && it.amount > 0.0 }
    val convertibleChunk = (mePrivate.pointsBalance / pointsPerCurrency) * pointsPerCurrency
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Wallet Balance", style = MaterialTheme.typography.labelLarge)
                    Text("$currency${"%.2f".format(mePrivate.walletBalance)}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = BrandBlue)
                    Text("Points Balance: ${mePrivate.pointsBalance} pts ($pointsPerCurrency pts = ${currency}1.00)", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onOpenTransfer, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Send Money") }
                        OutlinedButton(onClick = onOpenWithdraw, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Withdraw") }
                    }
                    if (convertibleChunk >= pointsPerCurrency) {
                        OutlinedButton(onClick = { onConvertPoints(convertibleChunk) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text("Convert $convertibleChunk Points to Wallet")
                        }
                    }
                    if (unclaimedCount > 0) {
                        Button(onClick = onClaim, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("claim_wallet_transfers")) {
                            Text("Claim $unclaimedCount Incoming Transfer(s)")
                        }
                    }
                }
            }
        }

        item { Text("Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        if (transactions.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.AccountBalanceWallet, "No wallet transactions", "Transfers, marketplace orders, and conversions appear here.") }
        } else {
            items(transactions, key = { it.id }) { tx ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${tx.type.uppercase()} · ${tx.senderName} → ${tx.receiverName}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            if (tx.note.isNotBlank()) Text(tx.note, style = MaterialTheme.typography.bodySmall)
                            Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("$currency${tx.amount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (tx.receiverId == currentUserId) EmeraldSuccess else BrandBlue)
                    }
                }
            }
        }

        if (withdrawals.isNotEmpty()) {
            item { Text("Withdrawal Requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(withdrawals, key = { it.id }) { wd ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("$currency${wd.amount} via ${wd.method}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(wd.accountDetails, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(wd.status.uppercase(), style = MaterialTheme.typography.labelMedium, color = BrandBlue)
                    }
                }
            }
        }
    }
}

@Composable
private fun PackagesView(
    currentPackage: String,
    currency: String,
    packages: List<ProPackageItem>,
    onSelectPackage: (ProPackageItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Current Plan: ${currentPackage.uppercase()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BrandBlue)
        }
        if (packages.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.Star, "No Pro Packages configured", "Admins can publish membership packages from Admin Panel -> Packages.") }
        } else {
            items(packages, key = { it.id }) { pkg ->
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pkg.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("$currency${pkg.price} / ${pkg.periodDays}d", style = MaterialTheme.typography.titleMedium, color = BrandBlue)
                        }
                        Text("Boost Quota: ${pkg.boostQuota} · Verified Badge: ${if (pkg.verifiedBadge) "Included" else "No"}", style = MaterialTheme.typography.bodySmall)
                        if (pkg.features.isNotBlank()) Text(pkg.features, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { onSelectPackage(pkg) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text("Upgrade to ${pkg.name}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonetizationView(
    currentUserId: String,
    currency: String,
    plans: List<MonetizationPlanItem>,
    onSubscribe: (MonetizationPlanItem) -> Unit,
    onOpenCreate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(onClick = onOpenCreate, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Create Creator Subscription Plan")
            }
        }
        if (plans.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.VolunteerActivism, "No creator plans yet", "Creators can set up monthly subscriber plans here.") }
        } else {
            items(plans, key = { it.id }) { plan ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("$currency${plan.priceMonthly}/mo", style = MaterialTheme.typography.titleMedium, color = BrandBlue)
                        }
                        Text("Creator: ${plan.creatorName} · ${plan.subscribersCount} subscribers", style = MaterialTheme.typography.labelSmall)
                        if (plan.perks.isNotBlank()) Text(plan.perks, style = MaterialTheme.typography.bodyMedium)
                        if (plan.creatorId != currentUserId) {
                            Button(onClick = { onSubscribe(plan) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("Subscribe")
                            }
                        }
                    }
                }
            }
        }
    }
}
