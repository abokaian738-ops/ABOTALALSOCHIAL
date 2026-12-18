package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MarketplaceProduct
import com.example.data.model.UserPublic
import com.example.ui.components.LuxuryWaveHeader
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue

/**
 * Full-Screen Professional Ad Campaign Builder with Real-Time Live Ad Preview.
 */
@Composable
fun CreateCampaignScreen(
    currency: String,
    maxBalance: Double,
    onBack: () -> Unit,
    onCreate: (
        title: String,
        description: String,
        imageUrl: String,
        targetUrl: String,
        ctaLabel: String,
        targetAudience: String,
        durationDays: Long,
        budget: Double,
        placement: String
    ) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var targetUrl by remember { mutableStateOf("") }
    var ctaLabel by remember { mutableStateOf("Learn More") }
    var targetAudience by remember { mutableStateOf("All Members") }
    var durationDays by remember { mutableStateOf("7") }
    var budget by remember { mutableStateOf("15") }
    var placement by remember { mutableStateOf("feed") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) imageUrl = uri.toString()
    }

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
                Text(strings.createCampaignTitle, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Wallet: $currency${"%.2f".format(maxBalance)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            // Live Ad Preview Card
            Text(strings.liveAdPreview, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    if (imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(160.dp)
                        )
                    }
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text("Sponsored · $targetAudience", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Text(
                            text = title.ifBlank { strings.campaignHeadline },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = description.ifBlank { strings.campaignDescription },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(onClick = {}, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(ctaLabel.ifBlank { "Learn More" })
                            }
                        }
                    }
                }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.campaignHeadline) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("campaign_headline_input"))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(strings.campaignDescription) }, minLines = 3, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.pickFromDevice)
                }
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text(strings.campaignImageUrl) }, singleLine = true, modifier = Modifier.weight(1f))
            }

            OutlinedTextField(value = targetUrl, onValueChange = { targetUrl = it }, label = { Text(strings.campaignTargetUrl) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = ctaLabel, onValueChange = { ctaLabel = it }, label = { Text(strings.campaignCtaLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = targetAudience, onValueChange = { targetAudience = it }, label = { Text(strings.campaignAudience) }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text(strings.campaignBudgetLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = durationDays, onValueChange = { durationDays = it }, label = { Text(strings.campaignDurationDays) }, singleLine = true, modifier = Modifier.weight(1f))
            }

            Text(strings.campaignPlacement, style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = placement == "feed", onClick = { placement = "feed" }, label = { Text("News Feed") })
                FilterChip(selected = placement == "reels", onClick = { placement = "reels" }, label = { Text(strings.reelsFilter) })
                FilterChip(selected = placement == "sidebar", onClick = { placement = "sidebar" }, label = { Text("Sidebar") })
            }

            Button(
                onClick = {
                    onCreate(
                        title, description, imageUrl, targetUrl, ctaLabel,
                        targetAudience, (durationDays.toLongOrNull() ?: 7L).coerceAtLeast(1L),
                        budget.toDoubleOrNull() ?: 0.0, placement
                    )
                    onBack()
                },
                enabled = title.trim().length >= 2 && (budget.toDoubleOrNull() ?: 0.0) >= 1.0,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("launch_campaign_button")
            ) {
                Text(strings.launchCampaign, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CreateProductScreen(
    currency: String,
    categories: List<String>,
    onBack: () -> Unit,
    onCreate: (String, String, String, Double, String, String, String, Long) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "General") }
    var desc by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("25") }
    var condition by remember { mutableStateOf("new") }
    var location by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text("List Product ($currency)", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price ($currency)") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = condition == "new", onClick = { condition = "new" }, label = { Text("New") })
                FilterChip(selected = condition == "used", onClick = { condition = "used" }, label = { Text("Used") })
            }
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onCreate(title, category, desc, price.toDoubleOrNull() ?: 0.0, currency, condition, location, stock.toLongOrNull() ?: 1L)
                    onBack()
                },
                enabled = title.trim().length >= 2,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.publishPost, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun ProductCheckoutScreen(
    product: MarketplaceProduct,
    savedAddresses: List<String>,
    currency: String,
    onBack: () -> Unit,
    onConfirm: (Long, String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var qty by remember { mutableStateOf("1") }
    var address by remember { mutableStateOf(savedAddresses.firstOrNull() ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text(product.title, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(product.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("$currency${product.price} · Stock ${product.stock}", style = MaterialTheme.typography.bodyMedium, color = BrandBlue)
                }
            }
            OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Shipping Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onConfirm((qty.toLongOrNull() ?: 1L).coerceIn(1L, product.stock), address)
                    onBack()
                },
                enabled = address.isNotBlank(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.confirmBtn, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun WalletTransferScreen(
    recipients: List<UserPublic>,
    maxBalance: Double,
    currency: String,
    onBack: () -> Unit,
    onSend: (UserPublic, Double, String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var selected by remember { mutableStateOf(recipients.firstOrNull()) }
    var amount by remember { mutableStateOf("5") }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text(strings.walletAndMerits, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Available: $currency${"%.2f".format(maxBalance)}", style = MaterialTheme.typography.titleMedium, color = BrandBlue, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(recipients, key = { it.userId }) { u ->
                    FilterChip(selected = selected?.userId == u.userId, onClick = { selected = u }, label = { Text(u.fullName) })
                }
            }
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($currency)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    selected?.let {
                        onSend(it, amount.toDoubleOrNull() ?: 0.0, note)
                        onBack()
                    }
                },
                enabled = selected != null && (amount.toDoubleOrNull() ?: 0.0) > 0.0,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.send, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun WithdrawScreen(
    maxBalance: Double,
    currency: String,
    minWithdrawal: Double,
    onBack: () -> Unit,
    onSubmit: (Double, String, String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var amount by remember { mutableStateOf("10") }
    var method by remember { mutableStateOf("bank") }
    var details by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text("Withdraw", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Available: $currency${"%.2f".format(maxBalance)} · Min: $currency$minWithdrawal", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("bank", "paypal", "crypto").forEach { m ->
                    FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.uppercase()) })
                }
            }
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($currency)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Account / IBAN / Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSubmit(amount.toDoubleOrNull() ?: 0.0, method, details)
                    onBack()
                },
                enabled = details.trim().length >= 3 && (amount.toDoubleOrNull() ?: 0.0) >= minWithdrawal,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.confirmBtn, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun CreateMonetizationPlanScreen(
    currency: String,
    onBack: () -> Unit,
    onCreate: (String, Double, String) -> Unit
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("4.99") }
    var perks by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LuxuryWaveHeader(minHeight = 96.dp) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = Color.White) }
                Text("New Creator Plan", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Plan Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Monthly Price ($currency)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = perks, onValueChange = { perks = it }, label = { Text("Subscriber Perks") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onCreate(title, price.toDoubleOrNull() ?: 0.0, perks)
                    onBack()
                },
                enabled = title.trim().length >= 2,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(strings.createBtn, fontWeight = FontWeight.Bold) }
        }
    }
}
