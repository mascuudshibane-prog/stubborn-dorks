package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.MatchStream
import com.example.data.NotificationType
import com.example.data.StreamType
import com.example.data.Team
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CompetitionFormDialog(
    existing: Competition?,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        name: String,
        shortName: String,
        region: String,
        category: String,
        season: String,
        imageUrl: String?,
        description: String?,
        featured: Boolean,
        sortOrder: Long,
        active: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var shortName by remember { mutableStateOf(existing?.shortName.orEmpty()) }
    var region by remember { mutableStateOf(existing?.region ?: "Somalia") }
    var category by remember { mutableStateOf(existing?.category.orEmpty()) }
    var season by remember { mutableStateOf(existing?.season ?: "2026/27") }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var sortOrderText by remember { mutableStateOf((existing?.sortOrder ?: 10L).toString()) }
    var featured by remember { mutableStateOf(existing?.featured ?: false) }
    var active by remember { mutableStateOf(existing?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZafariCharcoal,
        title = {
            Text(
                if (existing == null) "New Competition" else "Edit Competition",
                style = MaterialTheme.typography.headlineSmall,
                color = ZafariWhite
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Competition Name *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(shortName, { shortName = it }, label = { Text("Short Code (e.g. SPL) *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(region, { region = it }, label = { Text("Region") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(season, { season = it }, label = { Text("Season") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(imageUrl, { imageUrl = it }, label = { Text("Poster Image URL (https://)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Description") }, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(sortOrderText, { sortOrderText = it }, label = { Text("Sort Order") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(featured, { featured = it }, colors = CheckboxDefaults.colors(checkedColor = ZafariRed))
                    Text("Featured", color = ZafariWhite)
                    Checkbox(active, { active = it }, colors = CheckboxDefaults.colors(checkedColor = ZafariRed))
                    Text("Active", color = ZafariWhite)
                }
                if (error != null) Text(error.orEmpty(), color = ZafariRedBright, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val img = imageUrl.trim()
                    when {
                        name.trim().length < 2 -> error = "Enter a valid competition name."
                        shortName.trim().isEmpty() -> error = "Enter a short code."
                        img.isNotEmpty() && !img.startsWith("https://") -> error = "Image URL must start with https://"
                        else -> onSave(
                            existing?.id, name.trim(), shortName.trim(), region.trim(),
                            category.trim().ifBlank { name.trim() }, season.trim(),
                            img.ifBlank { null }, description.trim().ifBlank { null },
                            featured, sortOrderText.toLongOrNull() ?: 10L, active
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZafariRed)
            ) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ZafariMuted) } }
    )
}

@Composable
fun TeamFormDialog(
    existing: Team?,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        name: String,
        shortName: String,
        city: String,
        stadium: String?,
        logoUrl: String?,
        primaryHex: String,
        secondaryHex: String,
        description: String?,
        active: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var shortName by remember { mutableStateOf(existing?.shortName.orEmpty()) }
    var city by remember { mutableStateOf(existing?.city ?: "Mogadishu") }
    var stadium by remember { mutableStateOf(existing?.stadium.orEmpty()) }
    var logoUrl by remember { mutableStateOf(existing?.logoUrl.orEmpty()) }
    var primaryHex by remember { mutableStateOf(existing?.primaryColorHex ?: "#D91424") }
    var secondaryHex by remember { mutableStateOf(existing?.secondaryColorHex ?: "#15151B") }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var active by remember { mutableStateOf(existing?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZafariCharcoal,
        title = {
            Text(
                if (existing == null) "Add Team" else "Edit Team",
                style = MaterialTheme.typography.headlineSmall,
                color = ZafariWhite
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Team Name *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(shortName, { shortName = it }, label = { Text("Short Code (e.g. ELMAN) *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(city, { city = it }, label = { Text("City") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(stadium, { stadium = it }, label = { Text("Home Stadium") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(logoUrl, { logoUrl = it }, label = { Text("Logo URL (https://)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(primaryHex, { primaryHex = it }, label = { Text("Primary Color Hex (#D91424)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(secondaryHex, { secondaryHex = it }, label = { Text("Secondary Color Hex (#15151B)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Description") }, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(active, { active = it }, colors = CheckboxDefaults.colors(checkedColor = ZafariRed))
                    Text("Active Club", color = ZafariWhite)
                }
                if (error != null) Text(error.orEmpty(), color = ZafariRedBright, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val logo = logoUrl.trim()
                    val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")
                    when {
                        name.trim().length < 2 -> error = "Enter a valid team name."
                        shortName.trim().isEmpty() -> error = "Enter a short code."
                        !hexRegex.matches(primaryHex.trim()) || !hexRegex.matches(secondaryHex.trim()) ->
                            error = "Colors must be valid #RRGGBB hex codes."
                        logo.isNotEmpty() && !logo.startsWith("https://") -> error = "Logo URL must start with https://"
                        else -> onSave(
                            existing?.id, name.trim(), shortName.trim(), city.trim(),
                            stadium.trim().ifBlank { null }, logo.ifBlank { null },
                            primaryHex.trim(), secondaryHex.trim(),
                            description.trim().ifBlank { null }, active
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZafariRed)
            ) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ZafariMuted) } }
    )
}

@Composable
fun MatchFormDialog(
    existing: FootballMatch?,
    competitions: List<Competition>,
    teams: List<Team>,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        title: String,
        competition: Competition,
        homeTeam: Team,
        awayTeam: Team,
        stadium: String,
        matchDateText: String,
        kickoffTimeText: String,
        kickoffEpochMillis: Long,
        durationMinutes: Long,
        status: MatchStatus,
        bannerUrl: String?,
        description: String?,
        featured: Boolean,
        enabled: Boolean,
        homeScore: Long,
        awayScore: Long,
        matchMinute: String
    ) -> Unit
) {
    val defaultComp = competitions.firstOrNull { it.id == existing?.competitionId } ?: competitions.firstOrNull()
    val defaultHome = teams.firstOrNull { it.id == existing?.homeTeamId } ?: teams.firstOrNull()
    val defaultAway = teams.firstOrNull { it.id == existing?.awayTeamId } ?: teams.getOrNull(1) ?: teams.firstOrNull()

    var selectedComp by remember { mutableStateOf(defaultComp) }
    var selectedHome by remember { mutableStateOf(defaultHome) }
    var selectedAway by remember { mutableStateOf(defaultAway) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var stadium by remember { mutableStateOf(existing?.stadium ?: defaultHome?.stadium ?: "Mogadishu Stadium") }
    var dateText by remember {
        mutableStateOf(
            existing?.matchDateText ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 86_400_000L))
        )
    }
    var timeText by remember { mutableStateOf(existing?.kickoffTimeText ?: "16:00") }
    var durationText by remember { mutableStateOf((existing?.durationMinutes ?: 110L).toString()) }
    var status by remember { mutableStateOf(MatchStatus.fromRaw(existing?.status)) }
    var bannerUrl by remember { mutableStateOf(existing?.bannerUrl.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var homeScoreText by remember { mutableStateOf((existing?.homeScore ?: 0L).toString()) }
    var awayScoreText by remember { mutableStateOf((existing?.awayScore ?: 0L).toString()) }
    var matchMinute by remember { mutableStateOf(existing?.matchMinute.orEmpty()) }
    var featured by remember { mutableStateOf(existing?.featured ?: true) }
    var enabled by remember { mutableStateOf(existing?.enabled ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZafariCharcoal,
        title = {
            Text(
                if (existing == null) "Schedule Match" else "Edit Match",
                style = MaterialTheme.typography.headlineSmall,
                color = ZafariWhite
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Competition *", style = MaterialTheme.typography.labelMedium, color = ZafariMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(competitions, key = { it.id }) { comp ->
                        FilterChip(
                            selected = selectedComp?.id == comp.id,
                            onClick = { selectedComp = comp },
                            label = { Text(comp.shortName) },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(selectedComp?.id == comp.id)
                        )
                    }
                }
                Text("Home Team *", style = MaterialTheme.typography.labelMedium, color = ZafariMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(teams, key = { "h_${it.id}" }) { team ->
                        FilterChip(
                            selected = selectedHome?.id == team.id,
                            onClick = { selectedHome = team },
                            label = { Text(team.shortName) },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(selectedHome?.id == team.id)
                        )
                    }
                }
                Text("Away Team *", style = MaterialTheme.typography.labelMedium, color = ZafariMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(teams, key = { "a_${it.id}" }) { team ->
                        FilterChip(
                            selected = selectedAway?.id == team.id,
                            onClick = { selectedAway = team },
                            label = { Text(team.shortName) },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(selectedAway?.id == team.id)
                        )
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text("Match Title (optional)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(stadium, { stadium = it }, label = { Text("Stadium *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(dateText, { dateText = it }, label = { Text("Date (yyyy-MM-dd) *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(timeText, { timeText = it }, label = { Text("Kickoff Time (HH:mm) *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(durationText, { durationText = it }, label = { Text("Duration (mins)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                Text("Status", style = MaterialTheme.typography.labelMedium, color = ZafariMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MatchStatus.entries) { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label) },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(status == st)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(homeScoreText, { homeScoreText = it }, label = { Text("Home") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(awayScoreText, { awayScoreText = it }, label = { Text("Away") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(matchMinute, { matchMinute = it }, label = { Text("Min") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(bannerUrl, { bannerUrl = it }, label = { Text("Banner Image URL (https://)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Match Description") }, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(featured, { featured = it }, colors = CheckboxDefaults.colors(checkedColor = ZafariRed))
                    Text("Featured", color = ZafariWhite)
                    Checkbox(enabled, { enabled = it }, colors = CheckboxDefaults.colors(checkedColor = ZafariRed))
                    Text("Enabled", color = ZafariWhite)
                }
                if (error != null) Text(error.orEmpty(), color = ZafariRedBright, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val comp = selectedComp
                    val home = selectedHome
                    val away = selectedAway
                    val banner = bannerUrl.trim()
                    val parsedEpoch = try {
                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("${dateText.trim()} ${timeText.trim()}")?.time
                    } catch (_: Exception) {
                        null
                    }
                    when {
                        comp == null -> error = "Create a competition first."
                        home == null || away == null -> error = "Create at least two teams first."
                        stadium.trim().isBlank() -> error = "Enter stadium name."
                        parsedEpoch == null -> error = "Use yyyy-MM-dd and HH:mm format."
                        banner.isNotEmpty() && !banner.startsWith("https://") -> error = "Banner URL must start with https://"
                        else -> onSave(
                            existing?.id,
                            title.trim().ifBlank { "${home.name} vs ${away.name}" },
                            comp, home, away, stadium.trim(),
                            dateText.trim(), timeText.trim(), parsedEpoch,
                            durationText.toLongOrNull()?.coerceIn(30L, 240L) ?: 110L,
                            status, banner.ifBlank { null }, description.trim().ifBlank { null },
                            featured, enabled,
                            homeScoreText.toLongOrNull() ?: 0L,
                            awayScoreText.toLongOrNull() ?: 0L,
                            matchMinute.trim()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZafariRed)
            ) { Text("SAVE MATCH") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ZafariMuted) } }
    )
}

@Composable
fun StreamConfigDialog(
    match: FootballMatch,
    existingStream: MatchStream?,
    onDismiss: () -> Unit,
    onSave: (url: String, type: StreamType, authorized: Boolean, label: String, fallback: String) -> Unit
) {
    var streamUrl by remember(existingStream) { mutableStateOf(existingStream?.streamUrl.orEmpty()) }
    var streamType by remember(existingStream) {
        mutableStateOf(
            StreamType.fromRaw(existingStream?.streamType).takeIf { it != StreamType.NONE } ?: StreamType.HLS
        )
    }
    var authorized by remember(existingStream) { mutableStateOf(existingStream?.authorized ?: false) }
    var label by remember(existingStream) { mutableStateOf(existingStream?.label ?: "Main Broadcast") }
    var fallback by remember(existingStream) { mutableStateOf(existingStream?.fallbackMessage ?: "Live stream will be available soon.") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZafariCharcoal,
        title = { Text("Stream Config • ${match.homeTeamShort} vs ${match.awayTeamShort}", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Add only authorized HLS (.m3u8) or MP4 HTTPS streaming links owned or licensed by ZAFARI TV.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZafariMuted
                )
                OutlinedTextField(streamUrl, { streamUrl = it }, label = { Text("Stream URL (https://...)") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StreamType.entries) { type ->
                        FilterChip(
                            selected = streamType == type,
                            onClick = { streamType = type },
                            label = { Text(type.name) },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(streamType == type)
                        )
                    }
                }
                OutlinedTextField(label, { label = it }, label = { Text("Feed Label") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(fallback, { fallback = it }, label = { Text("Offline Fallback Message") }, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(authorized, { authorized = it }, colors = CheckboxDefaults.colors(checkedColor = ZafariRed))
                    Text("Stream authorized & ready", color = ZafariWhite, style = MaterialTheme.typography.bodyMedium)
                }
                if (error != null) Text(error.orEmpty(), color = ZafariRedBright, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = streamUrl.trim()
                    if (clean.isNotEmpty() && !clean.startsWith("https://")) {
                        error = "Stream URL must start with https://"
                    } else {
                        onSave(clean, streamType, authorized, label.trim(), fallback.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZafariRed)
            ) { Text("SAVE STREAM") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ZafariMuted) } }
    )
}

@Composable
fun PublishNotificationDialog(
    matches: List<FootballMatch>,
    onDismiss: () -> Unit,
    onPublish: (title: String, body: String, type: NotificationType, matchId: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(NotificationType.LIVE) }
    var selectedMatchId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZafariCharcoal,
        title = { Text("Send Notification", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(NotificationType.entries) { nt ->
                        FilterChip(
                            selected = type == nt,
                            onClick = { type = nt },
                            label = { Text(nt.label) },
                            colors = zafariChipColors(),
                            border = zafariChipBorder(type == nt)
                        )
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text("Title *") }, singleLine = true, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(body, { body = it }, label = { Text("Message Body *") }, colors = zafariFieldColors(), modifier = Modifier.fillMaxWidth())
                if (matches.isNotEmpty()) {
                    Text("Link Match (optional)", style = MaterialTheme.typography.labelMedium, color = ZafariMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(matches.take(8), key = { it.id }) { m ->
                            FilterChip(
                                selected = selectedMatchId == m.id,
                                onClick = { selectedMatchId = if (selectedMatchId == m.id) null else m.id },
                                label = { Text("${m.homeTeamShort} v ${m.awayTeamShort}") },
                                colors = zafariChipColors(),
                                border = zafariChipBorder(selectedMatchId == m.id)
                            )
                        }
                    }
                }
                if (error != null) Text(error.orEmpty(), color = ZafariRedBright, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        title.trim().length < 2 -> error = "Enter a notification title."
                        body.trim().isEmpty() -> error = "Enter a message body."
                        else -> onPublish(title.trim(), body.trim(), type, selectedMatchId)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZafariRed)
            ) { Text("PUBLISH") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ZafariMuted) } }
    )
}
