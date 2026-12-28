package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminSettings
import com.example.data.AuditLog
import com.example.data.Competition
import com.example.data.FootballMatch
import com.example.data.MatchStatus
import com.example.data.MatchStream
import com.example.data.NotificationType
import com.example.data.StreamType
import com.example.data.Team
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TeamCrest
import com.example.ui.state.StreamLoadState
import com.example.ui.state.UiState
import com.example.ui.theme.ZafariAmber
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariCharcoalHigh
import com.example.ui.theme.ZafariEmerald
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariRedDeep
import com.example.ui.theme.ZafariWhite

private enum class AdminTab(val label: String) {
    OVERVIEW("Overview"),
    MATCHES("Matches & Live"),
    CATALOG("Leagues & Teams"),
    USERS("Users"),
    API("API & Config")
}

@Composable
fun AdminDashboardScreen(
    usersState: UiState<List<UserProfile>>,
    matchesState: UiState<List<FootballMatch>>,
    competitionsState: UiState<List<Competition>>,
    teamsState: UiState<List<Team>>,
    settingsState: UiState<AdminSettings?>,
    auditLogsState: UiState<List<AuditLog>>,
    streamState: StreamLoadState,
    nowMillis: Long,
    onInitSomaliCompetitions: () -> Unit,
    onSaveCompetition: (String?, String, String, String, String, String, String?, String?, Boolean, Long, Boolean, () -> Unit) -> Unit,
    onDeleteCompetition: (String, String) -> Unit,
    onSaveTeam: (String?, String, String, String, String?, String?, String, String, String?, Boolean, () -> Unit) -> Unit,
    onDeleteTeam: (String, String) -> Unit,
    onSaveMatch: (String?, String, Competition, Team, Team, String, String, String, Long, Long, MatchStatus, String?, String?, Boolean, Boolean, Long, Long, String, () -> Unit) -> Unit,
    onLiveControl: (FootballMatch, MatchStatus, Long, Long, String, Boolean) -> Unit,
    onDeleteMatch: (FootballMatch) -> Unit,
    onLoadStreamForEdit: (FootballMatch) -> Unit,
    onSaveStream: (FootballMatch, String, StreamType, Boolean, String, String, () -> Unit) -> Unit,
    onPublishNotification: (String, String, NotificationType, String?, () -> Unit) -> Unit,
    onUpdateUserStatus: (UserProfile, String) -> Unit,
    onSaveSettings: (AdminSettings) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val matches = (matchesState as? UiState.Success)?.data.orEmpty()
    val competitions = (competitionsState as? UiState.Success)?.data.orEmpty()
    val teams = (teamsState as? UiState.Success)?.data.orEmpty()
    val settings = (settingsState as? UiState.Success)?.data ?: AdminSettings()
    val logs = (auditLogsState as? UiState.Success)?.data.orEmpty()

    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var showCompDialog by remember { mutableStateOf<Pair<Boolean, Competition?>>(false to null) }
    var showTeamDialog by remember { mutableStateOf<Pair<Boolean, Team?>>(false to null) }
    var showMatchDialog by remember { mutableStateOf<Pair<Boolean, FootballMatch?>>(false to null) }
    var streamMatchTarget by remember { mutableStateOf<FootballMatch?>(null) }
    var showNotifDialog by remember { mutableStateOf(false) }

    val liveCount = matches.count { it.effectiveStatus(nowMillis) == MatchStatus.LIVE }
    val upcomingCount = matches.count { it.effectiveStatus(nowMillis) == MatchStatus.UPCOMING }
    val finishedCount = matches.count { it.effectiveStatus(nowMillis) == MatchStatus.FINISHED }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ZafariWhite)
                }
                Column {
                    Text("ADMIN STUDIO", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                    Text("ZAFARI TV Broadcast Console", style = MaterialTheme.typography.labelSmall, color = ZafariRedBright)
                }
            }
            IconButton(
                onClick = { showNotifDialog = true },
                modifier = Modifier.testTag("admin_send_notif_button")
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = "Publish notification", tint = ZafariRedBright)
            }
        }

        // Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdminTab.entries) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label) },
                    colors = zafariChipColors(),
                    border = zafariChipBorder(activeTab == tab),
                    modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (activeTab) {
            AdminTab.OVERVIEW -> AdminOverviewTab(
                totalUsers = users.size,
                totalMatches = matches.size,
                liveMatches = liveCount,
                upcomingMatches = upcomingCount,
                finishedMatches = finishedCount,
                totalCompetitions = competitions.size,
                totalTeams = teams.size,
                logs = logs,
                onInitCompetitions = onInitSomaliCompetitions,
                onAddMatch = { showMatchDialog = true to null },
                onAddTeam = { showTeamDialog = true to null },
                onAddComp = { showCompDialog = true to null },
                onSendNotif = { showNotifDialog = true }
            )
            AdminTab.MATCHES -> AdminMatchesTab(
                matches = matches,
                nowMillis = nowMillis,
                canSchedule = competitions.isNotEmpty() && teams.size >= 2,
                onAddMatch = { showMatchDialog = true to null },
                onEditMatch = { showMatchDialog = true to it },
                onDeleteMatch = onDeleteMatch,
                onManageStream = { match ->
                    onLoadStreamForEdit(match)
                    streamMatchTarget = match
                },
                onLiveControl = onLiveControl,
                onGoToCatalog = { activeTab = AdminTab.CATALOG }
            )
            AdminTab.CATALOG -> AdminCatalogTab(
                competitions = competitions,
                teams = teams,
                onInitCompetitions = onInitSomaliCompetitions,
                onAddComp = { showCompDialog = true to null },
                onEditComp = { showCompDialog = true to it },
                onDeleteComp = onDeleteCompetition,
                onAddTeam = { showTeamDialog = true to null },
                onEditTeam = { showTeamDialog = true to it },
                onDeleteTeam = onDeleteTeam
            )
            AdminTab.USERS -> AdminUsersTab(
                users = users,
                onUpdateStatus = onUpdateUserStatus
            )
            AdminTab.API -> AdminSettingsTab(
                initialSettings = settings,
                onSaveSettings = onSaveSettings
            )
        }
    }

    if (showCompDialog.first) {
        CompetitionFormDialog(
            existing = showCompDialog.second,
            onDismiss = { showCompDialog = false to null },
            onSave = { id, name, short, region, cat, season, img, desc, feat, sort, active ->
                onSaveCompetition(id, name, short, region, cat, season, img, desc, feat, sort, active) {
                    showCompDialog = false to null
                }
            }
        )
    }

    if (showTeamDialog.first) {
        TeamFormDialog(
            existing = showTeamDialog.second,
            onDismiss = { showTeamDialog = false to null },
            onSave = { id, name, short, city, stadium, logo, pHex, sHex, desc, active ->
                onSaveTeam(id, name, short, city, stadium, logo, pHex, sHex, desc, active) {
                    showTeamDialog = false to null
                }
            }
        )
    }

    if (showMatchDialog.first) {
        MatchFormDialog(
            existing = showMatchDialog.second,
            competitions = competitions,
            teams = teams,
            onDismiss = { showMatchDialog = false to null },
            onSave = { id, title, comp, home, away, stad, date, time, epoch, dur, st, banner, desc, feat, en, hs, as_, min ->
                onSaveMatch(id, title, comp, home, away, stad, date, time, epoch, dur, st, banner, desc, feat, en, hs, as_, min) {
                    showMatchDialog = false to null
                }
            }
        )
    }

    streamMatchTarget?.let { target ->
        val loadedStream: MatchStream? = (streamState as? StreamLoadState.Ready)?.stream?.takeIf { it.matchId == target.id }
        StreamConfigDialog(
            match = target,
            existingStream = loadedStream,
            onDismiss = { streamMatchTarget = null },
            onSave = { url, type, auth, label, fallback ->
                onSaveStream(target, url, type, auth, label, fallback) {
                    streamMatchTarget = null
                }
            }
        )
    }

    if (showNotifDialog) {
        PublishNotificationDialog(
            matches = matches,
            onDismiss = { showNotifDialog = false },
            onPublish = { title, body, type, matchId ->
                onPublishNotification(title, body, type, matchId) { showNotifDialog = false }
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    totalUsers: Int,
    totalMatches: Int,
    liveMatches: Int,
    upcomingMatches: Int,
    finishedMatches: Int,
    totalCompetitions: Int,
    totalTeams: Int,
    logs: List<AuditLog>,
    onInitCompetitions: () -> Unit,
    onAddMatch: () -> Unit,
    onAddTeam: () -> Unit,
    onAddComp: () -> Unit,
    onSendNotif: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("USERS", totalUsers.toString(), Modifier.weight(1f))
                    KpiCard("MATCHES", totalMatches.toString(), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("LIVE NOW", liveMatches.toString(), Modifier.weight(1f), highlight = liveMatches > 0)
                    KpiCard("UPCOMING", upcomingMatches.toString(), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("FINISHED", finishedMatches.toString(), Modifier.weight(1f))
                    KpiCard("LEAGUES", totalCompetitions.toString(), Modifier.weight(1f))
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ZafariRedBorder),
                colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("QUICK STUDIO ACTIONS", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                    if (totalCompetitions < 9) {
                        Button(
                            onClick = onInitCompetitions,
                            colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("init_somali_competitions_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("INITIALIZE 9 SOMALI COMPETITIONS", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onAddComp, border = BorderStroke(1.dp, ZafariRedBorder), modifier = Modifier.weight(1f)) {
                            Text("+ League", color = ZafariWhite)
                        }
                        OutlinedButton(onClick = onAddTeam, border = BorderStroke(1.dp, ZafariRedBorder), modifier = Modifier.weight(1f)) {
                            Text("+ Team ($totalTeams)", color = ZafariWhite)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onAddMatch,
                            colors = ButtonDefaults.buttonColors(containerColor = ZafariRedDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+ Match", color = ZafariWhite)
                        }
                        OutlinedButton(onClick = onSendNotif, border = BorderStroke(1.dp, ZafariRedBorder), modifier = Modifier.weight(1f)) {
                            Text("Broadcast Alert", color = ZafariWhite)
                        }
                    }
                }
            }
        }

        item {
            Text("AUDIT LOG", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
        }
        if (logs.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No audit events yet",
                    subtitle = "All administrator changes are recorded immutably in audit_logs."
                )
            }
        } else {
            items(logs.take(15), key = { it.id }) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ZafariRedBorder.copy(alpha = 0.6f)),
                    colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.labelSmall, color = ZafariRedBright)
                            Text(log.entityType, style = MaterialTheme.typography.labelSmall, color = ZafariMuted)
                        }
                        Text(log.summary, style = MaterialTheme.typography.bodySmall, color = ZafariWhite)
                        Text(log.actorEmail, style = MaterialTheme.typography.labelSmall, color = ZafariMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (highlight) ZafariRed else ZafariRedBorder),
        colors = CardDefaults.cardColors(containerColor = if (highlight) ZafariRedDeep.copy(alpha = 0.45f) else ZafariCharcoal)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (highlight) ZafariRedBright else ZafariMuted)
            Text(value, style = MaterialTheme.typography.displayMedium, color = ZafariWhite)
        }
    }
}

@Composable
private fun AdminMatchesTab(
    matches: List<FootballMatch>,
    nowMillis: Long,
    canSchedule: Boolean,
    onAddMatch: () -> Unit,
    onEditMatch: (FootballMatch) -> Unit,
    onDeleteMatch: (FootballMatch) -> Unit,
    onManageStream: (FootballMatch) -> Unit,
    onLiveControl: (FootballMatch, MatchStatus, Long, Long, String, Boolean) -> Unit,
    onGoToCatalog: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (canSchedule) {
                Button(
                    onClick = onAddMatch,
                    colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_add_match_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("SCHEDULE NEW MATCH", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                EmptyStateCard(
                    title = "Add competitions & teams first",
                    subtitle = "Create at least 1 competition and 2 teams before scheduling a match.",
                    actionLabel = "OPEN LEAGUES & TEAMS",
                    onAction = onGoToCatalog
                )
            }
        }
        items(matches, key = { "adm_m_${it.id}" }) { match ->
            val eff = match.effectiveStatus(nowMillis)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (eff == MatchStatus.LIVE) ZafariRed else ZafariRedBorder),
                colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(match.competitionName, style = MaterialTheme.typography.labelSmall, color = ZafariMuted)
                            Text(match.title, style = MaterialTheme.typography.titleMedium, color = ZafariWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        StatusBadge(eff)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${match.homeTeamShort} ${match.homeScore} - ${match.awayScore} ${match.awayTeamShort}", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                        Row {
                            IconButton(onClick = { onLiveControl(match, eff, (match.homeScore + 1).coerceAtMost(99), match.awayScore, match.matchMinute, match.enabled) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Home goal +1", tint = ZafariEmerald)
                            }
                            IconButton(onClick = { onLiveControl(match, eff, (match.homeScore - 1).coerceAtLeast(0), match.awayScore, match.matchMinute, match.enabled) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Home goal -1", tint = ZafariMuted)
                            }
                            IconButton(onClick = { onLiveControl(match, eff, match.homeScore, (match.awayScore + 1).coerceAtMost(99), match.matchMinute, match.enabled) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Away goal +1", tint = ZafariEmerald)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onLiveControl(match, MatchStatus.LIVE, match.homeScore, match.awayScore, match.matchMinute.ifBlank { "1'" }, match.enabled) },
                            border = BorderStroke(1.dp, ZafariRed),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(16.dp))
                            Text("LIVE", color = ZafariWhite, style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onLiveControl(match, MatchStatus.UPCOMING, match.homeScore, match.awayScore, "", match.enabled) },
                            border = BorderStroke(1.dp, ZafariRedBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ZafariAmber, modifier = Modifier.size(16.dp))
                            Text("SCHED", color = ZafariWhite, style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onLiveControl(match, MatchStatus.FINISHED, match.homeScore, match.awayScore, "FT", match.enabled) },
                            border = BorderStroke(1.dp, ZafariRedBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, tint = ZafariMuted, modifier = Modifier.size(16.dp))
                            Text("END", color = ZafariWhite, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onManageStream(match) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (match.streamAvailable) ZafariEmerald.copy(alpha = 0.25f) else ZafariCharcoalHigh),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = if (match.streamAvailable) ZafariEmerald else ZafariWhite, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (match.streamAvailable) "STREAM READY" else "SET STREAM URL", style = MaterialTheme.typography.labelSmall, color = ZafariWhite)
                        }
                        Row {
                            IconButton(onClick = { onEditMatch(match) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit match", tint = ZafariWhite)
                            }
                            IconButton(onClick = { onDeleteMatch(match) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete match", tint = ZafariRedBright)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCatalogTab(
    competitions: List<Competition>,
    teams: List<Team>,
    onInitCompetitions: () -> Unit,
    onAddComp: () -> Unit,
    onEditComp: (Competition) -> Unit,
    onDeleteComp: (String, String) -> Unit,
    onAddTeam: () -> Unit,
    onEditTeam: (Team) -> Unit,
    onDeleteTeam: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("COMPETITIONS (${competitions.size})", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                Button(onClick = onAddComp, colors = ButtonDefaults.buttonColors(containerColor = ZafariRed), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("ADD", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        if (competitions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No competitions yet",
                    subtitle = "Tap below to seed all 9 official Somali football categories into Firestore.",
                    actionLabel = "INITIALIZE SOMALI LEAGUES",
                    onAction = onInitCompetitions
                )
            }
        } else {
            items(competitions, key = { "adm_c_${it.id}" }) { comp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ZafariRedBorder),
                    colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(comp.name, style = MaterialTheme.typography.titleSmall, color = ZafariWhite)
                            Text("${comp.shortName} • ${comp.region} • ${comp.season}", style = MaterialTheme.typography.bodySmall, color = ZafariMuted)
                        }
                        IconButton(onClick = { onEditComp(comp) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit competition", tint = ZafariWhite)
                        }
                        IconButton(onClick = { onDeleteComp(comp.id, comp.name) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete competition", tint = ZafariRedBright)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("TEAMS (${teams.size})", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                Button(onClick = onAddTeam, colors = ButtonDefaults.buttonColors(containerColor = ZafariRed), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("ADD", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        items(teams, key = { "adm_t_${it.id}" }) { team ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ZafariRedBorder),
                colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TeamCrest(team.name, team.shortName, team.logoUrl, team.primaryColorHex, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(team.name, style = MaterialTheme.typography.titleSmall, color = ZafariWhite)
                        Text("${team.shortName} • ${team.city}", style = MaterialTheme.typography.bodySmall, color = ZafariMuted)
                    }
                    IconButton(onClick = { onEditTeam(team) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit team", tint = ZafariWhite)
                    }
                    IconButton(onClick = { onDeleteTeam(team.id, team.name) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete team", tint = ZafariRedBright)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserProfile>,
    onUpdateStatus: (UserProfile, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Registered Users (${users.size}) — Passwords and credentials are never accessible here.",
                style = MaterialTheme.typography.bodySmall,
                color = ZafariMuted
            )
        }
        items(users, key = { "adm_u_${it.id}" }) { u ->
            val suspended = u.accountStatus == "SUSPENDED"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ZafariRedBorder),
                colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.fullName, style = MaterialTheme.typography.titleSmall, color = ZafariWhite)
                        Text("@${u.username} • ${u.role}", style = MaterialTheme.typography.bodySmall, color = ZafariMuted)
                        Text(u.accountStatus, style = MaterialTheme.typography.labelSmall, color = if (suspended) ZafariRedBright else ZafariEmerald)
                    }
                    OutlinedButton(
                        onClick = { onUpdateStatus(u, if (suspended) "ACTIVE" else "SUSPENDED") },
                        border = BorderStroke(1.dp, if (suspended) ZafariEmerald else ZafariRed)
                    ) {
                        Text(if (suspended) "REACTIVATE" else "SUSPEND", color = if (suspended) ZafariEmerald else ZafariRedBright, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    initialSettings: AdminSettings,
    onSaveSettings: (AdminSettings) -> Unit
) {
    var fixturesUrl by remember(initialSettings) { mutableStateOf(initialSettings.fixturesApiBaseUrl.orEmpty()) }
    var liveScoresUrl by remember(initialSettings) { mutableStateOf(initialSettings.liveScoresApiBaseUrl.orEmpty()) }
    var statsUrl by remember(initialSettings) { mutableStateOf(initialSettings.statsApiBaseUrl.orEmpty()) }
    var teamsUrl by remember(initialSettings) { mutableStateOf(initialSettings.teamsApiBaseUrl.orEmpty()) }
    var compsUrl by remember(initialSettings) { mutableStateOf(initialSettings.competitionsApiBaseUrl.orEmpty()) }
    var notifUrl by remember(initialSettings) { mutableStateOf(initialSettings.notificationsApiBaseUrl.orEmpty()) }
    var pushReady by remember(initialSettings) { mutableStateOf(initialSettings.pushNotificationsEnabled) }
    var maintenance by remember(initialSettings) { mutableStateOf(initialSettings.maintenanceMode) }
    var tagline by remember(initialSettings) { mutableStateOf(initialSettings.platformTagline) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ZafariRedBorder),
                colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FUTURE API INTEGRATIONS", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                    Text(
                        "Store only HTTPS endpoint base URLs here. Private API keys must be kept in server secrets / .env — never in Firestore or client code.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZafariMuted
                    )
                    OutlinedTextField(fixturesUrl, { fixturesUrl = it }, label = { Text("Football Fixtures API URL") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(liveScoresUrl, { liveScoresUrl = it }, label = { Text("Live Scores API URL") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(statsUrl, { statsUrl = it }, label = { Text("Football Statistics API URL") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(teamsUrl, { teamsUrl = it }, label = { Text("Team Information API URL") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(compsUrl, { compsUrl = it }, label = { Text("Competitions API URL") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(notifUrl, { notifUrl = it }, label = { Text("Notifications API URL") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                    HorizontalDivider(color = ZafariRedBorder)
                    OutlinedTextField(tagline, { tagline = it }, label = { Text("Platform Tagline") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Push Notifications Ready (FCM)", color = ZafariWhite, style = MaterialTheme.typography.bodyMedium)
                        Switch(pushReady, { pushReady = it }, colors = SwitchDefaults.colors(checkedTrackColor = ZafariRed))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Maintenance Mode", color = ZafariWhite, style = MaterialTheme.typography.bodyMedium)
                        Switch(maintenance, { maintenance = it }, colors = SwitchDefaults.colors(checkedTrackColor = ZafariRed))
                    }
                    Button(
                        onClick = {
                            onSaveSettings(
                                initialSettings.copy(
                                    fixturesApiBaseUrl = fixturesUrl.trim(),
                                    liveScoresApiBaseUrl = liveScoresUrl.trim(),
                                    statsApiBaseUrl = statsUrl.trim(),
                                    teamsApiBaseUrl = teamsUrl.trim(),
                                    competitionsApiBaseUrl = compsUrl.trim(),
                                    notificationsApiBaseUrl = notifUrl.trim(),
                                    fixturesApiConfigured = fixturesUrl.trim().startsWith("https://"),
                                    liveScoresApiConfigured = liveScoresUrl.trim().startsWith("https://"),
                                    statsApiConfigured = statsUrl.trim().startsWith("https://"),
                                    teamsApiConfigured = teamsUrl.trim().startsWith("https://"),
                                    competitionsApiConfigured = compsUrl.trim().startsWith("https://"),
                                    notificationsApiConfigured = notifUrl.trim().startsWith("https://"),
                                    pushNotificationsEnabled = pushReady,
                                    maintenanceMode = maintenance,
                                    platformTagline = tagline.trim().ifBlank { "Somali Football Live" }
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("SAVE PLATFORM CONFIG", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
