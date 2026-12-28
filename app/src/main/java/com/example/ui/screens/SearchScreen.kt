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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Competition
import com.example.data.FootballMatch
import com.example.data.Team
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MatchCard
import com.example.ui.components.TeamCrest
import com.example.ui.state.UiState
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariWhite

@Composable
fun SearchScreen(
    matchesState: UiState<List<FootballMatch>>,
    teamsState: UiState<List<Team>>,
    competitionsState: UiState<List<Competition>>,
    nowMillis: Long,
    onMatchClick: (FootballMatch) -> Unit,
    onCompetitionClick: (Competition) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val matches = (matchesState as? UiState.Success)?.data.orEmpty()
    val teams = (teamsState as? UiState.Success)?.data.orEmpty()
    val competitions = (competitionsState as? UiState.Success)?.data.orEmpty()
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val foundMatches = remember(matches, q) {
        if (q.isEmpty()) matches.take(5)
        else matches.filter {
            it.title.lowercase().contains(q) ||
                it.homeTeamName.lowercase().contains(q) ||
                it.awayTeamName.lowercase().contains(q) ||
                it.competitionName.lowercase().contains(q) ||
                it.stadium.lowercase().contains(q)
        }
    }
    val foundTeams = remember(teams, q) {
        if (q.isEmpty()) emptyList()
        else teams.filter {
            it.name.lowercase().contains(q) ||
                it.shortName.lowercase().contains(q) ||
                it.city.lowercase().contains(q)
        }
    }
    val foundComps = remember(competitions, q) {
        if (q.isEmpty()) competitions.take(4)
        else competitions.filter {
            it.name.lowercase().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.region.lowercase().contains(q)
        }
    }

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
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search teams, matches, leagues...", color = ZafariMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ZafariMuted) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear", tint = ZafariMuted)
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
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("global_search_input")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (foundMatches.isEmpty() && foundTeams.isEmpty() && foundComps.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No results found",
                        subtitle = "Try another team, stadium, match, or Somali competition name.",
                        icon = Icons.Rounded.Search
                    )
                }
            }
            if (foundTeams.isNotEmpty()) {
                item { Text("TEAMS", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite) }
                items(foundTeams, key = { "sr_team_${it.id}" }) { team ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ZafariRedBorder),
                        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TeamCrest(team.name, team.shortName, team.logoUrl, team.primaryColorHex, size = 40.dp)
                            Column {
                                Text(team.name, style = MaterialTheme.typography.titleSmall, color = ZafariWhite)
                                Text(team.city, style = MaterialTheme.typography.bodySmall, color = ZafariMuted)
                            }
                        }
                    }
                }
            }
            if (foundComps.isNotEmpty()) {
                item { Text("COMPETITIONS", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite) }
                items(foundComps, key = { "sr_comp_${it.id}" }) { comp ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCompetitionClick(comp) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ZafariRedBorder),
                        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ZafariRedBright)
                            Column {
                                Text(comp.name, style = MaterialTheme.typography.titleSmall, color = ZafariWhite)
                                Text("${comp.region} • ${comp.season}", style = MaterialTheme.typography.bodySmall, color = ZafariMuted)
                            }
                        }
                    }
                }
            }
            if (foundMatches.isNotEmpty()) {
                item { Text("MATCHES", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite) }
                items(foundMatches, key = { "sr_match_${it.id}" }) { match ->
                    MatchCard(match = match, nowMillis = nowMillis, onClick = { onMatchClick(match) })
                }
            }
        }
    }
}
