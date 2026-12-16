package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.firestore.UiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.EmeraldSuccess
import com.google.firebase.Timestamp
import java.util.concurrent.TimeUnit

enum class SngineReaction(val key: String, val label: String, val colorHex: Long) {
    LIKE("like", "Like", 0xFF5E72E4),
    LOVE("love", "Love", 0xFFF5365C),
    HAHA("haha", "Haha", 0xFFF7B928),
    YAY("yay", "Yay", 0xFF2DCE89),
    WOW("wow", "Wow", 0xFF11CDEF),
    SAD("sad", "Sad", 0xFF825EE4),
    ANGRY("angry", "Angry", 0xFFFB6340);

    companion object {
        fun fromKey(key: String?): SngineReaction? = entries.firstOrNull { it.key == key }
    }
}

@DrawableRes
fun reactionDrawable(key: String): Int = when (key) {
    "love" -> R.drawable.ic_reaction_love
    "haha" -> R.drawable.ic_reaction_haha
    "yay" -> R.drawable.ic_reaction_yay
    "wow" -> R.drawable.ic_reaction_wow
    "sad" -> R.drawable.ic_reaction_sad
    "angry" -> R.drawable.ic_reaction_angry
    else -> R.drawable.ic_reaction_like
}

@DrawableRes
fun meritDrawable(category: String): Int = when (category) {
    "Collaboration" -> R.drawable.img_merit_collaboration
    "Integrity" -> R.drawable.img_merit_integrity
    "Quality" -> R.drawable.img_merit_quality
    else -> R.drawable.img_merit_respect
}

@DrawableRes
fun patternDrawableByIndex(index: Long): Int? = when (index.toInt()) {
    1 -> R.drawable.img_pattern_1
    2 -> R.drawable.img_pattern_2
    3 -> R.drawable.img_pattern_3
    4 -> R.drawable.img_pattern_4
    5 -> R.drawable.img_pattern_5
    else -> null
}

fun patternGradientColors(index: Long): Pair<Color, Color> = when (index.toInt()) {
    1 -> Color(0xFF5E72E4) to Color(0xFF825EE4)
    2 -> Color(0xFFFB6340) to Color(0xFFFBB140)
    3 -> Color(0xFF2DCE89) to Color(0xFF11CDEF)
    4 -> Color(0xFFF5365C) to Color(0xFF825EE4)
    else -> Color(0xFF172B4D) to Color(0xFF5E72E4)
}

fun parseColorHex(hex: String?, fallback: Color = BrandIndigo): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val millis = ts.seconds * 1000L + ts.nanoseconds / 1_000_000L
    val diff = (System.currentTimeMillis() - millis).coerceAtLeast(0L)
    val mins = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m"
        hours < 24 -> "${hours}h"
        days < 7 -> "${days}d"
        else -> "${days / 7}w"
    }
}

@Composable
fun UserAvatar(
    fullName: String,
    avatarUrl: String = "",
    online: Boolean = false,
    size: Dp = 44.dp,
    showOnlineDot: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val initials = fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "U" }

    val seedPalette = listOf(
        BrandIndigo, Color(0xFF825EE4), Color(0xFF2DCE89),
        Color(0xFFFB6340), Color(0xFF11CDEF), Color(0xFFF5365C)
    )
    val baseColor = seedPalette[(fullName.hashCode().let { if (it < 0) -it else it }) % seedPalette.size]

    Box(
        modifier = modifier
            .size(size)
            .let { mod -> if (onClick != null) mod.clickable(onClick = onClick) else mod }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(baseColor, baseColor.copy(alpha = 0.72f)))),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = fullName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.36f).sp
                )
            }
        }

        if (showOnlineDot && online) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 1.dp, y = 1.dp)
                    .size((size.value * 0.28f).coerceAtLeast(10f).dp)
                    .clip(CircleShape)
                    .background(EmeraldSuccess)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

@Composable
fun VerifiedAndProBadges(
    verified: Boolean,
    proPackage: String,
    modifier: Modifier = Modifier
) {
    val isPro = proPackage.isNotBlank() && proPackage != "free"
    if (!verified && !isPro) return
    Row(
        modifier = modifier.padding(start = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (verified) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified user",
                tint = BrandIndigo,
                modifier = Modifier.size(16.dp)
            )
        }
        if (isPro) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "Pro member",
                tint = AmberGold,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ReactionBadgeImage(
    key: String,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = reactionDrawable(key)),
        contentDescription = SngineReaction.fromKey(key)?.label ?: "Reaction",
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun <T> UiStateSection(
    state: UiState<List<T>>,
    emptyIcon: ImageVector,
    emptyTitle: String,
    emptySubtitle: String,
    content: @Composable (List<T>) -> Unit
) {
    when (state) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            EmptyStateCard(
                icon = Icons.Filled.ErrorOutline,
                title = "Unable to load data",
                subtitle = state.message
            )
        }
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyStateCard(icon = emptyIcon, title = emptyTitle, subtitle = emptySubtitle)
            } else {
                content(state.data)
            }
        }
    }
}
