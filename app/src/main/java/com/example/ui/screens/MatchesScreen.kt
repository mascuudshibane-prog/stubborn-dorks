package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Competition
import com.example.data.FootballMatch
import com.example.data.MatchStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingBlock
import com.example.ui.components.MatchCard
import com.example.ui.state.UiState
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariWhite
import java.util.Calendar

private enum class StatusFilter(val label: String) {
    ALL("All"), LIVE("Live"), UPCOMING("Upcoming"), FINISHED("Finished")
}

private enum class DateFilter(val label: String) {
    ALL("All Dates"), TODAY("Today"), TOMORROW("Tomorrow"), WEEK("This Week")
}

@Composable
fun MatchesScreen(
    matchesState: UiState<List<FootballMatch>>,
    competitionsState: UiState<List<Competition>>,
    initialCompetitionId: String? = null,
    nowMillis: Long,
    onMatchClick: (FootballMatch) -> Unit,
    onWatchLive: (FootballMatch) -> Unit,
    modifier: Modifier = Modifier
) {
    val allMatches = (matchesState as? UiState.Success)?.data.orEmpty()
    val competitions = (competitionsState as? UiState.Success)?.data.orEmpty()

    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(StatusFilter.ALL) }
    var dateFilter by remember { mutableStateOf(DateFilter.ALL) }
    var selectedCompId by remember(initialCompetitionId) { mutableStateOf(initialCompetitionId) }

    val filtered = remember(allMatches, query, statusFilter, dateFilter, selectedCompId, nowMillis) {
        val q = query.trim().lowercase()
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMillis
        val todayStart = cal.apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val tomorrowStart = todayStart + 86_400_000L
        val tomorrowEnd = tomorrowStart + 86_400_000L
        val weekEnd = todayStart + 7 * 86_400_000L

        allMatches.filter { match ->
            val eff = match.effectiveStatus(nowMillis)
            val statusOk = when (statusFilter) {
                StatusFilter.ALL -> true
                StatusFilter.LIVE -> eff == MatchStatus.LIVE
                StatusFilter.UPCOMING -> eff == MatchStatus.UPCOMING
                StatusFilter.FINISHED -> eff == MatchStatus.FINISHED
            }
            val compOk = selectedCompId == null || match.competitionId == selectedCompId
            val dateOk = when (dateFilter) {
                DateFilter.ALL -> true
                DateFilter.TODAY -> match.kickoffEpochMillis in todayStart until tomorrowStart
                DateFilter.TOMORROW -> match.kickoffEpochMillis in tomorrowStart until tomorrowEnd
                DateFilter.WEEK -> match.kickoffEpochMillis in todayStart until weekEnd
            }
            val searchOk = q.isEmpty() ||
                match.title.lowercase().contains(q) ||
                match.homeTeamName.lowercase().contains(q) ||
                match.awayTeamName.lowercase().contains(q) ||
                match.competitionName.lowercase().contains(q) ||
                match.stadium.lowercase().contains(q)
            statusOk && compOk && dateOk && searchOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("MATCHES & FIXTURES", style = MaterialTheme.typography.headlineMedium, color = ZafariWhite)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search teams, matches, or leagues...", color = ZafariMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ZafariMuted) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search", tint = ZafariMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ZafariRed,
                    unfocusedBorderColor = ZafariRedBorder,
                    focusedContainerColor = ZafariCharcoal,
                    unfocusedContainerColor = ZafariCharcoal,
                    focusedTextColor = ZafariWhite,
                    unfocusedTextColor = ZafariWhite,
                    cursorColor = ZafariRed
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("matches_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StatusFilter.entries) { filter ->
                    FilterChip(
                        selected = statusFilter == filter,
                        onClick = { statusFilter = filter },
                        label = { Text(filter.label) },
                        colors = zafariChipColors(),
                        border = zafariChipBorder(statusFilter == filter)
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DateFilter.entries) { filter ->
                    FilterChip(
                        selected = dateFilter == filter,
                        onClick = { dateFilter = filter },
                        label = { Text(filter.label) },
                        colors = zafariChipColors(),
                        border = zafariChipBorder(dateFilter == filter)
                    )
                }
                if (competitions.isNotEmpty()) {
                    item {
                        FilterChip(
                            selected = selectedCompId == null,
                            onClick = { selectedCompId = null },
                            label = { Text("All Competitions") },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(selectedCompId == null)
                        )
                    }
                    items(competitions, key = { "mf_comp_${it.id}" }) { comp ->
                        FilterChip(
                            selected = selectedCompId == comp.id,
                            onClick = { selectedCompId = if (selectedCompId == comp.id) null else comp.id },
                            label = { Text(comp.shortName) },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(selectedCompId == comp.id)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (matchesState) {
                is UiState.Loading -> item { LoadingBlock() }
                is UiState.Error -> item {
                    EmptyStateCard("Unable to load matches", matchesState.message, Icons.Rounded.CalendarMonth)
                }
                is UiState.Success -> {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No matching fixtures",
                                subtitle = if (allMatches.isEmpty()) {
                                    "No matches have been scheduled yet."
                                } else {
                                    "Try clearing your search or status/date filters."
                                },
                                icon = Icons.Rounded.CalendarMonth
                            )
                        }
                    } else {
                        items(filtered, key = { "match_row_${it.id}" }) { match ->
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
}

@Composable
internal fun zafariChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = ZafariRed,
    selectedLabelColor = ZafariWhite,
    containerColor = ZafariCharcoal,
    labelColor = ZafariMuted
)

@Composable
internal fun zafariChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    borderColor = ZafariRedBorder,
    selectedBorderColor = ZafariRed
)
