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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Competition
import com.example.data.FootballMatch
import com.example.data.MatchStatus
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveBadge
import com.example.ui.components.LoadingBlock
import com.example.ui.components.MatchCard
import com.example.ui.components.UpcomingHeroBanner
import com.example.ui.components.ZafariLogoLockup
import com.example.ui.state.UiState
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariRedDeep
import com.example.ui.theme.ZafariWhite

@Composable
fun HomeScreen(
    userProfileState: UiState<UserProfile?>,
    matchesState: UiState<List<FootballMatch>>,
    competitionsState: UiState<List<Competition>>,
    unreadNotificationsCount: Int,
    nowMillis: Long,
    isAdmin: Boolean,
    onMatchClick: (FootballMatch) -> Unit,
    onWatchLive: (FootballMatch) -> Unit,
    onCompetitionClick: (Competition) -> Unit,
    onSeeAllLive: () -> Unit,
    onSeeAllMatches: () -> Unit,
    onSeeAllCompetitions: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (userProfileState as? UiState.Success)?.data
    val matches = (matchesState as? UiState.Success)?.data.orEmpty()
    val competitions = (competitionsState as? UiState.Success)?.data.orEmpty()

    val liveMatches = remember(matches, nowMillis) {
        matches.filter { it.effectiveStatus(nowMillis) == MatchStatus.LIVE }
    }
    val upcomingMatches = remember(matches, nowMillis) {
        matches.filter { it.effectiveStatus(nowMillis) == MatchStatus.UPCOMING }
    }
    val featuredBannerMatch = remember(matches, nowMillis) {
        matches.firstOrNull { it.featured && it.effectiveStatus(nowMillis) == MatchStatus.UPCOMING }
            ?: upcomingMatches.firstOrNull()
            ?: liveMatches.firstOrNull()
            ?: matches.firstOrNull()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ZafariLogoLockup()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = ZafariWhite
                        )
                    }
                    Box {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = ZafariWhite
                            )
                        }
                        if (unreadNotificationsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ZafariRedBright)
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("home_profile_button")
                    ) {
                        val photo = profile?.photoUrl
                        if (!photo.isNullOrBlank() && photo.startsWith("https://")) {
                            AsyncImage(
                                model = photo,
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, ZafariRed, CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = "Profile",
                                tint = ZafariWhite,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }

        // LIVE MATCHES SECTION
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiveBadge()
                        Text(
                            text = "LIVE MATCHES",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ZafariWhite
                        )
                    }
                    TextButton(onClick = onSeeAllLive) {
                        Text("See all", color = ZafariRedBright, style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(16.dp))
                    }
                }

                when (matchesState) {
                    is UiState.Loading -> LoadingBlock(Modifier.padding(horizontal = 16.dp))
                    is UiState.Error -> EmptyStateCard(
                        title = "Unable to load live matches",
                        subtitle = matchesState.message,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    is UiState.Success -> {
                        if (liveMatches.isEmpty()) {
                            HomeStadiumHeroFallback(
                                hasAnyMatches = matches.isNotEmpty(),
                                isAdmin = isAdmin,
                                onExploreMatches = onSeeAllMatches,
                                onOpenAdmin = onOpenAdmin,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(liveMatches, key = { it.id }) { match ->
                                    MatchCard(
                                        match = match,
                                        nowMillis = nowMillis,
                                        onClick = { onMatchClick(match) },
                                        onWatchLive = { onWatchLive(match) },
                                        compactLive = true,
                                        modifier = Modifier.width(308.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // FEATURED UPCOMING BANNER
        if (featuredBannerMatch != null) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (featuredBannerMatch.effectiveStatus(nowMillis) == MatchStatus.UPCOMING) {
                            "FEATURED UPCOMING"
                        } else {
                            "FEATURED MATCH"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = ZafariWhite
                    )
                    UpcomingHeroBanner(
                        match = featuredBannerMatch,
                        nowMillis = nowMillis,
                        onClick = { onMatchClick(featuredBannerMatch) },
                        onWatchLive = { onWatchLive(featuredBannerMatch) }
                    )
                }
            }
        }

        // SOMALI COMPETITIONS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SOMALI COMPETITIONS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ZafariWhite
                    )
                    TextButton(onClick = onSeeAllCompetitions) {
                        Text("All leagues", color = ZafariRedBright, style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(16.dp))
                    }
                }

                when (competitionsState) {
                    is UiState.Loading -> LoadingBlock(Modifier.padding(horizontal = 16.dp))
                    is UiState.Error -> EmptyStateCard(
                        title = "Competitions unavailable",
                        subtitle = competitionsState.message,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    is UiState.Success -> {
                        if (competitions.isEmpty()) {
                            EmptyStateCard(
                                title = "No competitions configured yet",
                                subtitle = if (isAdmin) {
                                    "Open Admin Studio to initialize all 9 Somali football competition categories."
                                } else {
                                    "Somali football competitions will appear here once published."
                                },
                                icon = Icons.Rounded.EmojiEvents,
                                actionLabel = if (isAdmin) "OPEN ADMIN STUDIO" else null,
                                onAction = if (isAdmin) onOpenAdmin else null,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(competitions, key = { it.id }) { comp ->
                                    CompetitionHighlightChip(
                                        competition = comp,
                                        onClick = { onCompetitionClick(comp) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // UPCOMING FIXTURES LIST
        if (upcomingMatches.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "UPCOMING FIXTURES",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ZafariWhite
                    )
                    TextButton(onClick = onSeeAllMatches) {
                        Text("Full schedule", color = ZafariRedBright, style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(16.dp))
                    }
                }
            }
            items(upcomingMatches.take(5), key = { "home_up_${it.id}" }) { match ->
                MatchCard(
                    match = match,
                    nowMillis = nowMillis,
                    onClick = { onMatchClick(match) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeStadiumHeroFallback(
    hasAnyMatches: Boolean,
    isAdmin: Boolean,
    onExploreMatches: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_stadium) else null
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { if (isAdmin && !hasAnyMatches) onOpenAdmin() else onExploreMatches() },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ZafariRedBorder),
        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_hero_stadium,
                contentDescription = "Mogadishu stadium hero",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(ZafariBlack.copy(alpha = 0.92f), ZafariRedDeep.copy(alpha = 0.45f), ZafariBlack.copy(alpha = 0.25f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ZafariRed
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = ZafariWhite, modifier = Modifier.size(12.dp))
                        Text("STANDBY", style = MaterialTheme.typography.labelSmall, color = ZafariWhite)
                    }
                }
                Text(
                    text = if (hasAnyMatches) "NO MATCHES LIVE RIGHT NOW" else "WELCOME TO ZAFARI TV",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ZafariWhite
                )
                Text(
                    text = if (hasAnyMatches) {
                        "Browse the fixture list below for upcoming kickoffs and countdowns."
                    } else if (isAdmin) {
                        "Tap to open Admin Studio and add competitions, teams, matches, and stream links."
                    } else {
                        "Live Somali football broadcasts will appear here once scheduled by the studio."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ZafariMuted,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun CompetitionHighlightChip(
    competition: Competition,
    onClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_competition_poster) else null
    Card(
        modifier = Modifier
            .width(164.dp)
            .testTag("home_comp_${competition.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ZafariRedBorder),
        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            AsyncImage(
                model = competition.imageUrl?.takeIf { it.startsWith("https://") } ?: R.drawable.img_competition_poster,
                contentDescription = competition.name,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(ZafariBlack.copy(alpha = 0.25f), ZafariBlack.copy(alpha = 0.92f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = competition.shortName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ZafariRedBright
                )
                Text(
                    text = competition.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = ZafariWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
