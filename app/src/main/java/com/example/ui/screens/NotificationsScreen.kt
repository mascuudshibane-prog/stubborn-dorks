package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.NotificationType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingBlock
import com.example.ui.state.UiState
import com.example.ui.theme.ZafariAmber
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariEmerald
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariRedDeep
import com.example.ui.theme.ZafariWhite
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onNotificationClick: (AppNotification) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ZafariWhite)
            }
            Text("NOTIFICATIONS", style = MaterialTheme.typography.headlineMedium, color = ZafariWhite)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (notificationsState) {
                is UiState.Loading -> item { LoadingBlock() }
                is UiState.Error -> item {
                    EmptyStateCard("Unable to load notifications", notificationsState.message, Icons.Rounded.Notifications)
                }
                is UiState.Success -> {
                    val items = notificationsState.data
                    if (items.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "You're all caught up",
                                subtitle = "Upcoming kickoffs, live match alerts, and competition updates appear here.",
                                icon = Icons.Rounded.Notifications
                            )
                        }
                    } else {
                        items(items, key = { it.id }) { notif ->
                            val type = NotificationType.fromRaw(notif.type)
                            val (icon, tint) = when (type) {
                                NotificationType.LIVE -> Icons.Rounded.LiveTv to ZafariRedBright
                                NotificationType.STARTING -> Icons.Rounded.Schedule to ZafariAmber
                                NotificationType.UPCOMING -> Icons.Rounded.Schedule to ZafariAmber
                                NotificationType.FINISHED -> Icons.Rounded.Flag to ZafariEmerald
                                NotificationType.COMPETITION -> Icons.Rounded.EmojiEvents to ZafariRedBright
                            }
                            val timeText = notif.createdAt?.toDate()?.let {
                                SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()).format(it)
                            } ?: "Just now"

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNotificationClick(notif) },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ZafariRedBorder),
                                colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ZafariRedDeep.copy(alpha = 0.4f)
                                    ) {
                                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(10.dp).size(20.dp))
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(type.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = tint)
                                            Text(timeText, style = MaterialTheme.typography.labelSmall, color = ZafariMuted)
                                        }
                                        Text(notif.title, style = MaterialTheme.typography.titleSmall, color = ZafariWhite)
                                        Text(notif.body, style = MaterialTheme.typography.bodySmall, color = ZafariMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
