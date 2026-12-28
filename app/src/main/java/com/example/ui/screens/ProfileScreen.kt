package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.Competition
import com.example.data.Favorite
import com.example.data.FavoriteTargetType
import com.example.data.Team
import com.example.data.UserProfile
import com.example.ui.components.LoadingBlock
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
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProfileScreen(
    userProfileState: UiState<UserProfile?>,
    favoritesState: UiState<List<Favorite>>,
    teamsState: UiState<List<Team>>,
    competitionsState: UiState<List<Competition>>,
    isAdmin: Boolean,
    onUpdateProfile: (fullName: String, username: String, photoUrl: String?, onDone: () -> Unit) -> Unit,
    onUpdateNotifications: (master: Boolean, live: Boolean, upcoming: Boolean) -> Unit,
    onOpenAdminGate: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (userProfileState as? UiState.Success)?.data
    val favorites = (favoritesState as? UiState.Success)?.data.orEmpty()
    val teams = (teamsState as? UiState.Success)?.data.orEmpty()
    val comps = (competitionsState as? UiState.Success)?.data.orEmpty()

    var showEditDialog by remember { mutableStateOf(false) }

    val favTeams = remember(favorites, teams) {
        favorites.filter { it.targetType == FavoriteTargetType.TEAM.name }
    }
    val favComps = remember(favorites, comps) {
        favorites.filter { it.targetType == FavoriteTargetType.COMPETITION.name }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("MY PROFILE", style = MaterialTheme.typography.headlineMedium, color = ZafariWhite)
        }

        if (userProfileState is UiState.Loading) {
            item { LoadingBlock() }
        } else {
            // Identity Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ZafariRedBorder),
                    colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val photo = profile?.photoUrl
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(ZafariCharcoalHigh)
                                .border(2.dp, ZafariRed, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!photo.isNullOrBlank() && photo.startsWith("https://")) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.AccountCircle,
                                    contentDescription = "Default profile icon",
                                    tint = ZafariMuted,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }

                        Text(
                            text = profile?.fullName?.ifBlank { "ZAFARI Fan" } ?: "ZAFARI Fan",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ZafariWhite
                        )
                        Text(
                            text = "@${profile?.username?.ifBlank { "member" } ?: "member"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZafariRedBright
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (profile?.emailVerified == true) ZafariEmerald.copy(alpha = 0.16f) else ZafariAmber.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = if (profile?.emailVerified == true) ZafariEmerald else ZafariAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (profile?.emailVerified == true) "Email Verified" else "Pending Verification",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ZafariWhite
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (profile?.accountStatus == "SUSPENDED") ZafariRedDeep else ZafariCharcoalHigh
                            ) {
                                Text(
                                    text = profile?.accountStatus ?: "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ZafariWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = profile?.email.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ZafariMuted
                        )
                        val joinDate = profile?.createdAt?.toDate()?.let {
                            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(it)
                        } ?: "Member"
                        Text(
                            text = "Joined $joinDate",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZafariMuted
                        )

                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = { showEditDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("EDIT PROFILE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Favorites Section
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("FAVORITE LEAGUES & TEAMS", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                        if (favComps.isEmpty() && favTeams.isEmpty()) {
                            Text(
                                text = "Tap the heart icon on competitions or matches to pin your favorites here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ZafariMuted
                            )
                        } else {
                            if (favComps.isNotEmpty()) {
                                Text("Competitions", style = MaterialTheme.typography.labelMedium, color = ZafariMuted)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(favComps, key = { it.id }) { fav ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ZafariRedDeep.copy(alpha = 0.45f),
                                            border = BorderStroke(1.dp, ZafariRedBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(14.dp))
                                                Text(fav.targetName, style = MaterialTheme.typography.labelMedium, color = ZafariWhite)
                                            }
                                        }
                                    }
                                }
                            }
                            if (favTeams.isNotEmpty()) {
                                Text("Teams", style = MaterialTheme.typography.labelMedium, color = ZafariMuted)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(favTeams, key = { it.id }) { fav ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ZafariCharcoalHigh,
                                            border = BorderStroke(1.dp, ZafariRedBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(14.dp))
                                                Text(fav.targetName, style = MaterialTheme.typography.labelMedium, color = ZafariWhite)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notification Preferences
            item {
                val master = profile?.notificationsEnabled ?: true
                val live = profile?.liveAlertsEnabled ?: true
                val upcoming = profile?.upcomingAlertsEnabled ?: true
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = ZafariRedBright)
                            Text("NOTIFICATION PREFERENCES", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite)
                        }
                        PrefSwitchRow("In-App Notifications", "Receive match alerts and league updates", master) {
                            onUpdateNotifications(it, live, upcoming)
                        }
                        HorizontalDivider(color = ZafariRedBorder.copy(alpha = 0.5f))
                        PrefSwitchRow("Live Match Alerts", "Notify when streams go live", live && master, enabled = master) {
                            onUpdateNotifications(master, it, upcoming)
                        }
                        HorizontalDivider(color = ZafariRedBorder.copy(alpha = 0.5f))
                        PrefSwitchRow("Upcoming Kickoffs", "Reminders before scheduled matches", upcoming && master, enabled = master) {
                            onUpdateNotifications(master, live, it)
                        }
                    }
                }
            }

            // Separate Admin Studio Portal Entry
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_admin_portal_card")
                        .clickable(onClick = onOpenAdminGate),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (isAdmin) ZafariRed else ZafariRedBorder),
                    colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ZafariRedDeep.copy(alpha = 0.5f)
                        ) {
                            Icon(
                                Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = ZafariRedBright,
                                modifier = Modifier.padding(10.dp).size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ADMIN STUDIO", style = MaterialTheme.typography.titleMedium, color = ZafariWhite)
                            Text(
                                text = if (isAdmin) {
                                    "Manage matches, streams, leagues, teams & API settings"
                                } else {
                                    "Restricted broadcaster portal — verifies admin role"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ZafariMuted
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ZafariMuted)
                    }
                }
            }

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ZafariRedBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ZafariRedBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("SIGN OUT", style = MaterialTheme.typography.labelLarge)
                }
            }

            item {
                Text(
                    text = "Password management and account recovery are securely handled by Google Account settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZafariMuted
                )
            }
        }
    }

    if (showEditDialog && profile != null) {
        EditProfileDialog(
            initialFullName = profile.fullName,
            initialUsername = profile.username,
            initialPhotoUrl = profile.photoUrl.orEmpty(),
            onDismiss = { showEditDialog = false },
            onSave = { name, user, photo ->
                onUpdateProfile(name, user, photo) { showEditDialog = false }
            }
        )
    }
}

@Composable
private fun PrefSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (enabled) ZafariWhite else ZafariMuted)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ZafariMuted)
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ZafariWhite,
                checkedTrackColor = ZafariRed,
                uncheckedThumbColor = ZafariMuted,
                uncheckedTrackColor = ZafariCharcoalHigh
            )
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialFullName: String,
    initialUsername: String,
    initialPhotoUrl: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String?) -> Unit
) {
    var fullName by remember { mutableStateOf(initialFullName) }
    var username by remember { mutableStateOf(initialUsername) }
    var photoUrl by remember { mutableStateOf(initialPhotoUrl) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ZafariCharcoal,
        title = { Text("Edit Profile", style = MaterialTheme.typography.headlineSmall, color = ZafariWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = zafariFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username (3–32 chars)") },
                    singleLine = true,
                    colors = zafariFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = photoUrl,
                    onValueChange = { photoUrl = it },
                    label = { Text("Profile Photo URL (https://)") },
                    singleLine = true,
                    colors = zafariFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationError != null) {
                    Text(validationError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = ZafariRedBright)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = fullName.trim()
                    val cleanUser = username.trim()
                    val cleanPhoto = photoUrl.trim()
                    when {
                        cleanName.isBlank() -> validationError = "Full name is required."
                        cleanUser.length < 3 -> validationError = "Username must be at least 3 characters."
                        cleanPhoto.isNotEmpty() && !cleanPhoto.startsWith("https://") ->
                            validationError = "Photo URL must start with https://"
                        else -> onSave(cleanName, cleanUser, cleanPhoto.ifBlank { null })
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZafariRed)
            ) {
                Text("SAVE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ZafariMuted) }
        }
    )
}

@Composable
internal fun zafariFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ZafariRed,
    unfocusedBorderColor = ZafariRedBorder,
    focusedTextColor = ZafariWhite,
    unfocusedTextColor = ZafariWhite,
    focusedLabelColor = ZafariRedBright,
    unfocusedLabelColor = ZafariMuted,
    cursorColor = ZafariRed
)
