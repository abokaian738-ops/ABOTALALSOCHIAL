package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotificationItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldSuccess

@Composable
fun NotificationsScreen(
    notifications: List<AppNotificationItem>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenPostComments: (String) -> Unit
) {
    val strings = LocalStrings.current
    var unreadOnly by remember { mutableStateOf(false) }
    val filtered = remember(notifications, unreadOnly) {
        if (unreadOnly) notifications.filter { !it.read } else notifications
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.notificationsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (notifications.any { !it.read }) {
                    TextButton(onClick = onMarkAllRead, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Filled.DoneAll, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.markAllRead)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !unreadOnly, onClick = { unreadOnly = false }, label = { Text(strings.allNotifs) })
                FilterChip(selected = unreadOnly, onClick = { unreadOnly = true }, label = { Text(strings.unreadNotifs) })
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.NotificationsNone,
                    title = strings.notificationsTitle,
                    subtitle = "${strings.notifReaction} · ${strings.notifComment} · ${strings.notifFriendRequest} · ${strings.notifFollow}"
                )
            }
        } else {
            items(filtered, key = { it.id }) { notif ->
                val badgeIcon = when (notif.type) {
                    "reaction" -> Icons.Filled.Favorite
                    "comment" -> Icons.Filled.ChatBubble
                    "friend_request", "friend_accept", "follow" -> Icons.Filled.PersonAdd
                    "merit" -> Icons.Filled.WorkspacePremium
                    else -> Icons.Filled.NotificationsNone
                }
                val badgeColor = when (notif.type) {
                    "reaction" -> CrimsonRed
                    "comment" -> BrandBlue
                    "friend_request", "friend_accept", "follow" -> EmeraldSuccess
                    else -> MaterialTheme.colorScheme.primary
                }
                val localizedText = when (notif.type) {
                    "reaction" -> "${notif.actorName} ${strings.notifReaction}"
                    "comment" -> "${notif.actorName} ${strings.notifComment}"
                    "friend_request" -> "${notif.actorName} ${strings.notifFriendRequest}"
                    "friend_accept" -> "${notif.actorName} ${strings.notifFriendAccept}"
                    "follow" -> "${notif.actorName} ${strings.notifFollow}"
                    "merit" -> "${notif.actorName} ${strings.notifMerit}"
                    else -> notif.message
                }.ifBlank { notif.message }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (notif.read) MaterialTheme.colorScheme.surface else BrandBlue.copy(alpha = 0.08f),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().clickable {
                        onMarkRead(notif.id)
                        when (notif.type) {
                            "reaction", "comment" -> if (notif.targetId.isNotBlank()) onOpenPostComments(notif.targetId) else if (notif.actorId.isNotBlank()) onOpenProfile(notif.actorId)
                            "friend_request", "friend_accept", "follow", "merit" -> if (notif.actorId.isNotBlank()) onOpenProfile(notif.actorId)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            fullName = notif.actorName.ifBlank { strings.appName },
                            avatarUrl = notif.actorAvatar,
                            size = 44.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(badgeIcon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(16.dp))
                                Text(
                                    text = localizedText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (notif.read) FontWeight.Normal else FontWeight.Bold
                                )
                            }
                            if (notif.message.isNotBlank() && notif.message != localizedText) {
                                Text(notif.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!notif.read) {
                            Badge { Text("!") }
                        }
                    }
                }
            }
        }
    }
}
