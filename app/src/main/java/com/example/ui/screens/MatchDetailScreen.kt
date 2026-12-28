package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.FootballMatch
import com.example.data.MatchStatus
import com.example.data.StreamType
import com.example.ui.components.StatusBadge
import com.example.ui.components.StreamUnavailablePlayerCard
import com.example.ui.components.TeamCrest
import com.example.ui.components.ZafariVideoPlayer
import com.example.ui.components.formatCountdown
import com.example.ui.state.StreamLoadState
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariRedDeep
import com.example.ui.theme.ZafariWhite

@Composable
fun MatchDetailScreen(
    match: FootballMatch,
    streamState: StreamLoadState,
    isFavorite: Boolean,
    nowMillis: Long,
    onLoadStream: () -> Unit,
    onClearStream: () -> Unit,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    autoPlayIfLive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val status = match.effectiveStatus(nowMillis)
    var playerRequested by remember(match.id) { mutableStateOf(autoPlayIfLive) }
    var isFullscreen by remember(match.id) { mutableStateOf(false) }

    BackHandler {
        if (isFullscreen) isFullscreen = false else onBack()
    }

    LaunchedEffect(match.id, playerRequested, match.streamAvailable) {
        if (playerRequested || (status == MatchStatus.LIVE && match.streamAvailable)) {
            onLoadStream()
        }
    }

    DisposableEffect(match.id) {
        onDispose { onClearStream() }
    }

    if (isFullscreen && streamState is StreamLoadState.Ready) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ZafariBlack)
        ) {
            ZafariVideoPlayer(
                streamUrl = streamState.stream.streamUrl,
                streamType = StreamType.fromRaw(streamState.stream.streamType),
                isLiveStream = status == MatchStatus.LIVE,
                title = match.title,
                isFullscreen = true,
                onToggleFullscreen = { isFullscreen = false },
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("match_detail_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ZafariWhite)
            }
            Text(
                text = match.competitionName.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = ZafariWhite,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("match_detail_favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite match",
                    tint = if (isFavorite) ZafariRedBright else ZafariWhite
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Player Section
            item {
                when {
                    streamState is StreamLoadState.Ready -> {
                        ZafariVideoPlayer(
                            streamUrl = streamState.stream.streamUrl,
                            streamType = StreamType.fromRaw(streamState.stream.streamType),
                            isLiveStream = status == MatchStatus.LIVE,
                            title = match.title,
                            isFullscreen = false,
                            onToggleFullscreen = { isFullscreen = true }
                        )
                    }
                    streamState is StreamLoadState.Loading -> {
                        StreamUnavailablePlayerCard(
                            message = "Connecting...",
                            isLoading = true
                        )
                    }
                    else -> {
                        val msg = (streamState as? StreamLoadState.Unavailable)?.message
                            ?: if (status == MatchStatus.UPCOMING && !match.streamAvailable) {
                                "Live stream will be available soon."
                            } else {
                                "Live stream will be available soon."
                            }
                        StreamUnavailablePlayerCard(
                            message = msg,
                            isLoading = false
                        )
                    }
                }
            }

            // Scoreboard Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (status == MatchStatus.LIVE) ZafariRed else ZafariRedBorder),
                    colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(ZafariRedDeep.copy(alpha = 0.28f), ZafariCharcoal)
                                )
                            )
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StatusBadge(status = status)
                        Text(
                            text = match.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = ZafariWhite,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TeamCrest(match.homeTeamName, match.homeTeamShort, match.homeLogoUrl, match.homeColorHex, size = 60.dp)
                                Text(
                                    text = match.homeTeamName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ZafariWhite,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                if (status == MatchStatus.UPCOMING || status == MatchStatus.POSTPONED) {
                                    Text("VS", style = MaterialTheme.typography.displayMedium, color = ZafariRedBright)
                                    Text(
                                        text = formatCountdown(match.kickoffEpochMillis, nowMillis),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ZafariMuted
                                    )
                                } else {
                                    Text(
                                        text = "${match.homeScore}  -  ${match.awayScore}",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = ZafariWhite
                                    )
                                    Text(
                                        text = if (status == MatchStatus.LIVE) match.liveMinuteText(nowMillis) else "FINAL",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (status == MatchStatus.LIVE) ZafariRedBright else ZafariMuted
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TeamCrest(match.awayTeamName, match.awayTeamShort, match.awayLogoUrl, match.awayColorHex, size = 60.dp)
                                Text(
                                    text = match.awayTeamName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ZafariWhite,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        if (status == MatchStatus.LIVE && streamState !is StreamLoadState.Ready) {
                            Button(
                                onClick = {
                                    playerRequested = true
                                    onLoadStream()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("detail_watch_live_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (match.streamAvailable) "WATCH LIVE" else "CHECK STREAM AVAILABILITY",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // Match Information Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ZafariRedBorder),
                    colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("MATCH INFORMATION", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                        InfoRow(Icons.Rounded.EmojiEvents, "Competition", match.competitionName)
                        HorizontalDivider(color = ZafariRedBorder.copy(alpha = 0.6f))
                        InfoRow(Icons.Rounded.Stadium, "Stadium", match.stadium)
                        HorizontalDivider(color = ZafariRedBorder.copy(alpha = 0.6f))
                        InfoRow(Icons.Rounded.CalendarMonth, "Date", match.matchDateText)
                        HorizontalDivider(color = ZafariRedBorder.copy(alpha = 0.6f))
                        InfoRow(Icons.Rounded.Schedule, "Kickoff", match.kickoffTimeText)
                        HorizontalDivider(color = ZafariRedBorder.copy(alpha = 0.6f))
                        InfoRow(Icons.Rounded.Info, "Status", status.label)
                        if (!match.description.isNullOrBlank()) {
                            HorizontalDivider(color = ZafariRedBorder.copy(alpha = 0.6f))
                            Text(
                                text = match.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ZafariMuted
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = ZafariRedDeep.copy(alpha = 0.35f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ZafariRedBright,
                modifier = Modifier
                    .padding(7.dp)
                    .size(18.dp)
            )
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = ZafariMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = ZafariWhite, textAlign = TextAlign.End)
    }
}
