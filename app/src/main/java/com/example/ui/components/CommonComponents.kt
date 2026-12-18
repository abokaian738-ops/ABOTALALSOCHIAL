package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldSuccess
import com.google.firebase.Timestamp
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.sin

// 6 Requested Luxury Reactions (Like, Love, Haha, Sad, Angry, Dislike)
enum class SngineReaction(val key: String, val label: String, val colorHex: Long) {
    LIKE("like", "أعجبني", 0xFF1565C0),
    LOVE("love", "أحببته", 0xFFD32F2F),
    HAHA("haha", "مضحك", 0xFFF59E0B),
    SAD("sad", "أحزنني", 0xFF6366F1),
    ANGRY("angry", "أغضبني", 0xFFEA580C),
    DISLIKE("dislike", "لم يعجبني", 0xFF64748B);

    fun localizedLabel(strings: AppStrings): String = when (this) {
        LIKE -> strings.reactionLike
        LOVE -> strings.reactionLove
        HAHA -> strings.reactionHaha
        SAD -> strings.reactionSad
        ANGRY -> strings.reactionAngry
        DISLIKE -> strings.reactionDislike
    }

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
    1 -> BrandBlue to BrandBlueDeep
    2 -> CrimsonRed to Color(0xFF8E0000)
    3 -> Color(0xFF0284C7) to BrandBlue
    4 -> Color(0xFF1565C0) to CrimsonRed
    else -> BrandBlueDeep to Color(0xFF0F172A)
}

fun parseColorHex(hex: String?, fallback: Color = BrandBlue): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}

fun formatTimestamp(ts: Timestamp?): String {
    if (ts == null) return "الآن"
    val millis = ts.seconds * 1000L + ts.nanoseconds / 1_000_000L
    val diff = (System.currentTimeMillis() - millis).coerceAtLeast(0L)
    val mins = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        mins < 1 -> "الآن"
        mins < 60 -> "${mins}د"
        hours < 24 -> "${hours}س"
        days < 7 -> "${days}ي"
        else -> "${days / 7}أ"
    }
}

/**
 * Animated Blue-White-Crimson layered wave backdrop used on luxury headers, start screen, and drawer.
 */
@Composable
fun LuxuryWaveHeader(
    modifier: Modifier = Modifier,
    minHeight: Dp = 170.dp,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    accentRed: Color = MaterialTheme.colorScheme.secondary,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "luxury_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(minHeight)
            .background(
                Brush.linearGradient(
                    colors = listOf(BrandBlueDeep, primaryColor, accentRed.copy(alpha = 0.85f)),
                    start = Offset.Zero,
                    end = Offset(1200f, 900f)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val whiteWave = Path().apply {
                moveTo(0f, h * 0.72f)
                var x = 0f
                while (x <= w + 16f) {
                    val y = h * 0.72f + sin((x / w) * 2.2f * PI + phase).toFloat() * (h * 0.08f)
                    lineTo(x, y)
                    x += 16f
                }
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(whiteWave, color = Color.White.copy(alpha = 0.14f))

            val crimsonWave = Path().apply {
                moveTo(0f, h * 0.82f)
                var x = 0f
                while (x <= w + 16f) {
                    val y = h * 0.82f + sin((x / w) * 2.8f * PI - phase * 1.2f).toFloat() * (h * 0.06f)
                    lineTo(x, y)
                    x += 16f
                }
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(crimsonWave, color = accentRed.copy(alpha = 0.25f))
        }
        content()
    }
}

/**
 * Animated wave progress / media import indicator.
 */
@Composable
fun LuxuryWaveLoadingBar(
    label: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "import_anim")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                    Color.White,
                                    MaterialTheme.colorScheme.primary
                                ),
                                startX = progress * 600f - 200f,
                                endX = progress * 600f + 400f
                            )
                        )
                )
            }
        }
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
        BrandBlue, BrandBlueDeep, CrimsonRed,
        Color(0xFF0284C7), Color(0xFF1E40AF), Color(0xFFB91C1C)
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
                .background(Brush.linearGradient(listOf(baseColor, baseColor.copy(alpha = 0.78f)))),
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
                contentDescription = "Verified",
                tint = BrandBlue,
                modifier = Modifier.size(16.dp)
            )
        }
        if (isPro) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "Pro",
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
    val strings = LocalStrings.current
    if (key == "dislike") {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(CrimsonRed.copy(alpha = 0.14f))
                .border(1.dp, CrimsonRed.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ThumbDown,
                contentDescription = strings.reactionDislike,
                tint = CrimsonRed,
                modifier = Modifier.size(size * 0.62f)
            )
        }
    } else {
        Image(
            painter = painterResource(id = reactionDrawable(key)),
            contentDescription = SngineReaction.fromKey(key)?.localizedLabel(strings) ?: strings.react,
            modifier = modifier.size(size),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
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
                modifier = Modifier.size(38.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        is UiState.Error -> {
            EmptyStateCard(
                icon = Icons.Filled.ErrorOutline,
                title = "Error",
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
