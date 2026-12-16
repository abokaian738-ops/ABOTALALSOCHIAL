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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AdCampaignItem
import com.example.data.model.CategoryItem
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
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommerceHubScreen(
    initialTab: String,
    currentUser: UserPublic,
    mePrivate: UserPrivate,
    siteSettings: SiteSettings,
    allUsers: List<UserPublic>,
    products: List<MarketplaceProduct>,
    orders: List<MarketplaceOrder>,
    walletTransactions: List<WalletTransactionItem>,
    withdrawals: List<WithdrawalRequestItem>,
    packages: List<ProPackageItem>,
    adsCampaigns: List<AdCampaignItem>,
    monetizationPlans: List<MonetizationPlanItem>,
    categories: List<CategoryItem>,
    onCreateProduct: (title: String, cat: String, desc: String, price: Double, currency: String, cond: String, loc: String, stock: Long) -> Unit,
    onPlaceOrder: (MarketplaceProduct, Long, String) -> Unit,
    onUpdateOrderStatus: (MarketplaceOrder, String) -> Unit,
    onClaimIncomingTransfers: () -> Unit,
    onSendWalletTransfer: (receiver: UserPublic, amount: Double, note: String) -> Unit,
    onConvertPoints: (Long) -> Unit,
    onSubmitWithdrawal: (Double, String, String) -> Unit,
    onCreateAdCampaign: (String, String, Double, String) -> Unit,
    onRequestProPackage: (ProPackageItem) -> Unit,
    onCreateMonetizationPlan: (String, Double, String) -> Unit,
    onSubscribeMonetizationPlan: (MonetizationPlanItem) -> Unit,
    onBack: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showCreateProduct by remember { mutableStateOf(false) }
    var checkoutProduct by remember { mutableStateOf<MarketplaceProduct?>(null) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showCreateAd by remember { mutableStateOf(false) }
    var showCreatePlan by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    val currency = siteSettings.currencySymbol.ifBlank { "$" }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    when (activeTab) {
                        "market" -> "Marketplace & Orders"
                        "wallet" -> "Wallet & Points"
                        "packages" -> "Pro Packages"
                        "ads" -> "Ads Manager"
                        else -> "Creator Monetization"
                    }
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                when (activeTab) {
                    "market" -> IconButton(onClick = { showCreateProduct = true }) { Icon(Icons.Filled.Add, contentDescription = "List product") }
                    "ads" -> IconButton(onClick = { showCreateAd = true }) { Icon(Icons.Filled.Add, contentDescription = "Create ad") }
                    "monetization" -> IconButton(onClick = { showCreatePlan = true }) { Icon(Icons.Filled.Add, contentDescription = "Create plan") }
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                listOf(
                    "market" to "Marketplace",
                    "wallet" to "Wallet & Points",
                    "packages" to "Packages",
                    "ads" to "Ads",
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
                onCheckout = { checkoutProduct = it },
                onUpdateOrderStatus = onUpdateOrderStatus
            )
            "wallet" -> WalletView(
                currentUserId = currentUser.userId,
                mePrivate = mePrivate,
                currency = currency,
                transactions = walletTransactions,
                withdrawals = withdrawals,
                onClaim = onClaimIncomingTransfers,
                onOpenTransfer = { showTransferDialog = true },
                onConvertPoints = onConvertPoints,
                onOpenWithdraw = { showWithdrawDialog = true }
            )
            "packages" -> PackagesView(
                currentPackage = currentUser.proPackage,
                currency = currency,
                packages = packages,
                onSelectPackage = onRequestProPackage
            )
            "ads" -> AdsView(
                currency = currency,
                ads = adsCampaigns,
                onOpenCreate = { showCreateAd = true }
            )
            "monetization" -> MonetizationView(
                currentUserId = currentUser.userId,
                currency = currency,
                plans = monetizationPlans,
                onSubscribe = onSubscribeMonetizationPlan,
                onOpenCreate = { showCreatePlan = true }
            )
        }
    }

    if (showCreateProduct) {
        CreateProductDialog(
            currency = currency,
            categories = categories.filter { it.module == "marketplace" || it.module == "general" }.map { it.name },
            onDismiss = { showCreateProduct = false },
            onCreate = { title, cat, desc, price, cond, loc, stock ->
                onCreateProduct(title, cat, desc, price, currency, cond, loc, stock)
                showCreateProduct = false
            }
        )
    }

    checkoutProduct?.let { prod ->
        CheckoutDialog(
            product = prod,
            savedAddresses = mePrivate.addresses,
            currency = currency,
            onDismiss = { checkoutProduct = null },
            onConfirm = { qty, addr ->
                onPlaceOrder(prod, qty, addr)
                checkoutProduct = null
            }
        )
    }

    if (showTransferDialog) {
        WalletTransferDialog(
            recipients = allUsers.filter { it.userId != currentUser.userId },
            maxBalance = mePrivate.walletBalance,
            currency = currency,
            onDismiss = { showTransferDialog = false },
            onSend = { receiver, amt, note ->
                onSendWalletTransfer(receiver, amt, note)
                showTransferDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            maxBalance = mePrivate.walletBalance,
            currency = currency,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { amt, method, details ->
                onSubmitWithdrawal(amt, method, details)
                showWithdrawDialog = false
            }
        )
    }

    if (showCreateAd) {
        CreateAdDialog(
            currency = currency,
            maxBalance = mePrivate.walletBalance,
            onDismiss = { showCreateAd = false },
            onCreate = { title, url, budget, placement ->
                onCreateAdCampaign(title, url, budget, placement)
                showCreateAd = false
            }
        )
    }

    if (showCreatePlan) {
        CreateMonetizationPlanDialog(
            currency = currency,
            onDismiss = { showCreatePlan = false },
            onCreate = { title, price, perks ->
                onCreateMonetizationPlan(title, price, perks)
                showCreatePlan = false
            }
        )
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
                            Text("$currency${prod.price}", style = MaterialTheme.typography.titleMedium, color = BrandIndigo, fontWeight = FontWeight.Bold)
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
                            Text(ord.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrandIndigo)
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
    transactions: List<WalletTransactionItem>,
    withdrawals: List<WithdrawalRequestItem>,
    onClaim: () -> Unit,
    onOpenTransfer: () -> Unit,
    onConvertPoints: (Long) -> Unit,
    onOpenWithdraw: () -> Unit
) {
    val unclaimedCount = transactions.count { it.receiverId == currentUserId && !it.claimed && it.amount > 0.0 }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Wallet Balance", style = MaterialTheme.typography.labelLarge)
                    Text("$currency${"%.2f".format(mePrivate.walletBalance)}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = BrandIndigo)
                    Text("Points Balance: ${mePrivate.pointsBalance} pts (100 pts = ${currency}1.00)", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onOpenTransfer, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Send Money") }
                        OutlinedButton(onClick = onOpenWithdraw, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Withdraw") }
                    }
                    if (mePrivate.pointsBalance >= 100L) {
                        OutlinedButton(onClick = { onConvertPoints((mePrivate.pointsBalance / 100L) * 100L) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text("Convert ${(mePrivate.pointsBalance / 100L) * 100L} Points to Wallet")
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
                        Text("$currency${tx.amount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (tx.receiverId == currentUserId) EmeraldSuccess else BrandIndigo)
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
                        Text(wd.status.uppercase(), style = MaterialTheme.typography.labelMedium, color = BrandIndigo)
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
            Text("Current Plan: ${currentPackage.uppercase()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BrandIndigo)
        }
        if (packages.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.Star, "No Pro Packages configured", "Admins can publish membership packages from Admin Panel -> Packages.") }
        } else {
            items(packages, key = { it.id }) { pkg ->
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pkg.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("$currency${pkg.price} / ${pkg.periodDays}d", style = MaterialTheme.typography.titleMedium, color = BrandIndigo)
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
private fun AdsView(
    currency: String,
    ads: List<AdCampaignItem>,
    onOpenCreate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(onClick = onOpenCreate, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Create Ad Campaign")
            }
        }
        if (ads.isEmpty()) {
            item { EmptyStateCard(Icons.Filled.Campaign, "No ad campaigns yet", "Create a campaign funded from your Wallet for Admin review.") }
        } else {
            items(ads, key = { it.id }) { ad ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ad.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(ad.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrandIndigo)
                        }
                        Text("Budget: $currency${ad.budget} · Placement: ${ad.placement} · Owner: ${ad.ownerName}", style = MaterialTheme.typography.bodySmall)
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
                            Text("$currency${plan.priceMonthly}/mo", style = MaterialTheme.typography.titleMedium, color = BrandIndigo)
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

@Composable
private fun CreateProductDialog(
    currency: String,
    categories: List<String>,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Double, String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "General") }
    var desc by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("25") }
    var condition by remember { mutableStateOf("new") }
    var location by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("1") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("List Product ($currency)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = condition == "new", onClick = { condition = "new" }, label = { Text("New") })
                    FilterChip(selected = condition == "used", onClick = { condition = "used" }, label = { Text("Used") })
                }
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onCreate(title, category, desc, price.toDoubleOrNull() ?: 0.0, condition, location, stock.toLongOrNull() ?: 1L) },
                        enabled = title.trim().length >= 2,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Publish") }
                }
            }
        }
    }
}

@Composable
private fun CheckoutDialog(
    product: MarketplaceProduct,
    savedAddresses: List<String>,
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (Long, String) -> Unit
) {
    var qty by remember { mutableStateOf("1") }
    var address by remember { mutableStateOf(savedAddresses.firstOrNull() ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Checkout: ${product.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Unit price: $currency${product.price}", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity (max ${product.stock})") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Shipping Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onConfirm((qty.toLongOrNull() ?: 1L).coerceIn(1L, product.stock), address) },
                        enabled = address.isNotBlank(),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Confirm Order") }
                }
            }
        }
    }
}

@Composable
private fun WalletTransferDialog(
    recipients: List<UserPublic>,
    maxBalance: Double,
    currency: String,
    onDismiss: () -> Unit,
    onSend: (UserPublic, Double, String) -> Unit
) {
    var selected by remember { mutableStateOf(recipients.firstOrNull()) }
    var amount by remember { mutableStateOf("5") }
    var note by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Send Wallet Transfer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Available: $currency${"%.2f".format(maxBalance)}", style = MaterialTheme.typography.bodySmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(recipients, key = { it.userId }) { u ->
                        FilterChip(selected = selected?.userId == u.userId, onClick = { selected = u }, label = { Text(u.fullName) })
                    }
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($currency)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { selected?.let { onSend(it, amount.toDoubleOrNull() ?: 0.0, note) } },
                        enabled = selected != null && (amount.toDoubleOrNull() ?: 0.0) > 0.0,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Send") }
                }
            }
        }
    }
}

@Composable
private fun WithdrawDialog(
    maxBalance: Double,
    currency: String,
    onDismiss: () -> Unit,
    onSubmit: (Double, String, String) -> Unit
) {
    var amount by remember { mutableStateOf("10") }
    var method by remember { mutableStateOf("bank") }
    var details by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Request Withdrawal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Available: $currency${"%.2f".format(maxBalance)}", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("bank", "paypal", "crypto").forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.uppercase()) })
                    }
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($currency)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Account / IBAN / Wallet Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onSubmit(amount.toDoubleOrNull() ?: 0.0, method, details) },
                        enabled = details.trim().length >= 3 && (amount.toDoubleOrNull() ?: 0.0) > 0.0,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Submit") }
                }
            }
        }
    }
}

@Composable
private fun CreateAdDialog(
    currency: String,
    maxBalance: Double,
    onDismiss: () -> Unit,
    onCreate: (String, String, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var targetUrl by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("10") }
    var placement by remember { mutableStateOf("feed") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("New Ad Campaign", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Wallet: $currency${"%.2f".format(maxBalance)}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Ad Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetUrl, onValueChange = { targetUrl = it }, label = { Text("Destination URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget ($currency)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = placement == "feed", onClick = { placement = "feed" }, label = { Text("News Feed") })
                    FilterChip(selected = placement == "sidebar", onClick = { placement = "sidebar" }, label = { Text("Sidebar") })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onCreate(title, targetUrl, budget.toDoubleOrNull() ?: 0.0, placement) },
                        enabled = title.trim().length >= 2 && (budget.toDoubleOrNull() ?: 0.0) >= 1.0,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Submit Ad") }
                }
            }
        }
    }
}

@Composable
private fun CreateMonetizationPlanDialog(
    currency: String,
    onDismiss: () -> Unit,
    onCreate: (String, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("4.99") }
    var perks by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("New Creator Plan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Plan Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Monthly Price ($currency)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = perks, onValueChange = { perks = it }, label = { Text("Subscriber Perks") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = { onCreate(title, price.toDoubleOrNull() ?: 0.0, perks) },
                        enabled = title.trim().length >= 2,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Create Plan") }
                }
            }
        }
    }
}
