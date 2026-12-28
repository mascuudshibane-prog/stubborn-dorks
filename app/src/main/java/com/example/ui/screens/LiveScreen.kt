package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.Competition
import com.example.data.FootballMatch
import com.example.data.MatchStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveBadge
import com.example.ui.components.LoadingBlock
import com.example.ui.components.MatchCard
import com.example.ui.components.UpcomingHeroBanner
import com.example.ui.state.UiState
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariWhite

@Composable
fun LiveScreen(
    matchesState: UiState<List<FootballMatch>>,
    competitionsState: UiState<List<Competition>>,
    nowMillis: Long,
    onMatchClick: (FootballMatch) -> Unit,
    onWatchLive: (FootballMatch) -> Unit,
    onBrowseSchedule: () -> Unit,
    modifier: Modifier = Modifier
) {
    val matches = (matchesState as? UiState.Success)?.data.orEmpty()
    val competitions = (competitionsState as? UiState.Success)?.data.orEmpty()
    var selectedCompId by remember { mutableStateOf<String?>(null) }

    val liveMatches = remember(matches, nowMillis, selectedCompId) {
        matches.filter {
            it.effectiveStatus(nowMillis) == MatchStatus.LIVE &&
                (selectedCompId == null || it.competitionId == selectedCompId)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiveBadge()
                        Text("LIVE CHANNELS", style = MaterialTheme.typography.headlineMedium, color = ZafariWhite)
                    }
                    Text(
                        text = "${liveMatches.size} active Somali football broadcasts",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZafariMuted
                    )
                }
            }
        }

        if (competitions.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCompId == null,
                            onClick = { selectedCompId = null },
                            label = { Text("All Leagues") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ZafariRed,
                                selectedLabelColor = ZafariWhite,
                                containerColor = ZafariCharcoal,
                                labelColor = ZafariMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCompId == null,
                                borderColor = ZafariRedBorder,
                                selectedBorderColor = ZafariRed
                            )
                        )
                    }
                    items(competitions, key = { "live_chip_${it.id}" }) { comp ->
                        FilterChip(
                            selected = selectedCompId == comp.id,
                            onClick = { selectedCompId = if (selectedCompId == comp.id) null else comp.id },
                            label = { Text(comp.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ZafariRed,
                                selectedLabelColor = ZafariWhite,
                                containerColor = ZafariCharcoal,
                                labelColor = ZafariMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCompId == comp.id,
                                borderColor = ZafariRedBorder,
                                selectedBorderColor = ZafariRed
                            )
                        )
                    }
                }
            }
        }

        when (matchesState) {
            is UiState.Loading -> item { LoadingBlock() }
            is UiState.Error -> item {
                EmptyStateCard("Unable to load live streams", matchesState.message, Icons.Rounded.LiveTv)
            }
            is UiState.Success -> {
                if (liveMatches.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No live matches right now",
                            subtitle = "When kickoff starts or an administrator marks a match live, it appears here automatically.",
                            icon = Icons.Rounded.LiveTv,
                            actionLabel = "VIEW SCHEDULE",
                            onAction = onBrowseSchedule
                        )
                    }
                } else {
                    item {
                        UpcomingHeroBanner(
                            match = liveMatches.first(),
                            nowMillis = nowMillis,
                            onClick = { onMatchClick(liveMatches.first()) },
                            onWatchLive = { onWatchLive(liveMatches.first()) }
                        )
                    }
                    items(liveMatches, key = { "live_${it.id}" }) { match ->
                        MatchCard(
                            match = match,
                            nowMillis = nowMillis,
                            onClick = { onMatchClick(match) },
                            onWatchLive = { onWatchLive(match) }
                        )
                    }
                }
            }
        }
    }
}
