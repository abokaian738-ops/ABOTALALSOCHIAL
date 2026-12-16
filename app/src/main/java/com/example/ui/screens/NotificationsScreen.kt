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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotificationItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandIndigo

@Composable
fun NotificationsScreen(
    notifications: List<AppNotificationItem>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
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
                Text("Notifications", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (notifications.any { !it.read }) {
                    TextButton(onClick = onMarkAllRead, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Filled.DoneAll, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Mark all read")
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.NotificationsNone,
                    title = "No notifications yet",
                    subtitle = "Friend requests, reactions, comments, orders, wallet transfers, and admin notices appear here."
                )
            }
        } else {
            items(notifications, key = { it.id }) { notif ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (notif.read) MaterialTheme.colorScheme.surface else BrandIndigo.copy(alpha = 0.08f),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().clickable {
                        onMarkRead(notif.id)
                        if (notif.actorId.isNotBlank() && notif.type in listOf("friend_request", "friend_accept", "merit")) {
                            onOpenProfile(notif.actorId)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            fullName = notif.actorName.ifBlank { "System" },
                            avatarUrl = notif.actorAvatar,
                            size = 42.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.message, style = MaterialTheme.typography.bodyMedium, fontWeight = if (notif.read) FontWeight.Normal else FontWeight.SemiBold)
                            Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!notif.read) {
                            Badge { Text("New") }
                        }
                    }
                }
            }
        }
    }
}
