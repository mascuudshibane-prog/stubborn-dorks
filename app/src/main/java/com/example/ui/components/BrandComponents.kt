package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FootballMatch
import com.example.data.MatchStatus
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

@Composable
fun ZafariLogoLockup(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.zafari_icon_fg) else null
        AsyncImage(
            model = R.drawable.zafari_icon_fg,
            contentDescription = "ZAFARI TV Logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(if (compact) 30.dp else 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, ZafariRedBorder, RoundedCornerShape(10.dp))
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "ZAFARI",
                style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                color = ZafariWhite,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(ZafariRed)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "TV",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (compact) 11.sp else 13.sp
                    ),
                    color = ZafariWhite
                )
            }
        }
    }
}

@Composable
fun LiveBadge(
    modifier: Modifier = Modifier,
    text: String = "LIVE"
) {
    val infinite = rememberInfiniteTransition(label = "live_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = ZafariRedBright
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(pulse)
                    .clip(CircleShape)
                    .background(ZafariWhite)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = ZafariWhite
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: MatchStatus,
    modifier: Modifier = Modifier
) {
    when (status) {
        MatchStatus.LIVE -> LiveBadge(modifier = modifier)
        MatchStatus.UPCOMING -> Surface(
            modifier = modifier,
            shape = RoundedCornerShape(6.dp),
            color = ZafariCharcoalHigh,
            border = BorderStroke(1.dp, ZafariRedBorder)
        ) {
            Text(
                text = "UPCOMING",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ZafariAmber
            )
        }
        MatchStatus.FINISHED -> Surface(
            modifier = modifier,
            shape = RoundedCornerShape(6.dp),
            color = ZafariCharcoalHigh
        ) {
            Text(
                text = "FULL TIME",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ZafariMuted
            )
        }
        MatchStatus.POSTPONED -> Surface(
            modifier = modifier,
            shape = RoundedCornerShape(6.dp),
            color = ZafariRedDeep
        ) {
            Text(
                text = "POSTPONED",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ZafariWhite
            )
        }
    }
}

@Composable
fun TeamCrest(
    name: String,
    shortName: String,
    logoUrl: String?,
    colorHex: String?,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val parsedColor = remember(colorHex) {
        try {
            if (!colorHex.isNullOrBlank()) Color(AndroidColor.parseColor(colorHex)) else ZafariRed
        } catch (_: Exception) {
            ZafariRed
        }
    }
    val initials = remember(shortName, name) {
        shortName.ifBlank { name.take(3) }.take(4).uppercase()
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(parsedColor.copy(alpha = 0.85f), parsedColor.copy(alpha = 0.25f), ZafariCharcoal)
                )
            )
            .border(1.5.dp, parsedColor.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!logoUrl.isNullOrBlank() && logoUrl.startsWith("https://")) {
            AsyncImage(
                model = logoUrl,
                contentDescription = "$name crest",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "$name crest",
                    tint = ZafariWhite.copy(alpha = 0.25f),
                    modifier = Modifier.size(size * 0.44f)
                )
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = (size.value * 0.21f).sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = ZafariWhite,
                    maxLines = 1
                )
            }
        }
    }
}

fun formatCountdown(kickoffEpochMillis: Long, nowMillis: Long): String {
    if (kickoffEpochMillis <= 0L) return "TBD"
    val diffSec = ((kickoffEpochMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    if (diffSec == 0L) return "KICKOFF"
    val days = diffSec / 86_400L
    val hours = (diffSec % 86_400L) / 3_600L
    val mins = (diffSec % 3_600L) / 60L
    val secs = diffSec % 60L
    return when {
        days > 0L -> "${days}d ${hours}h ${mins}m"
        hours > 0L -> "%02dh %02dm %02ds".format(hours, mins, secs)
        else -> "%02dm %02ds".format(mins, secs)
    }
}

@Composable
fun UpcomingHeroBanner(
    match: FootballMatch,
    nowMillis: Long,
    onClick: () -> Unit,
    onWatchLive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = match.effectiveStatus(nowMillis)
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_match_banner) else null
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("featured_upcoming_banner")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ZafariRedBorder),
        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10.5f)
        ) {
            AsyncImage(
                model = match.bannerUrl?.takeIf { it.startsWith("https://") } ?: R.drawable.img_match_banner,
                contentDescription = "${match.title} banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Dramatic dark obsidian + crimson vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to ZafariBlack.copy(alpha = 0.55f),
                                0.45f to ZafariBlack.copy(alpha = 0.35f),
                                1.0f to ZafariBlack.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            // Top bar: Competition + Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ZafariBlack.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, ZafariRedBorder)
                ) {
                    Text(
                        text = match.competitionName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ZafariWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                StatusBadge(status = status)
            }
            // Bottom: Teams + Countdown / Score + Action
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        TeamCrest(match.homeTeamName, match.homeTeamShort, match.homeLogoUrl, match.homeColorHex, size = 48.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = match.homeTeamName,
                            style = MaterialTheme.typography.titleSmall,
                            color = ZafariWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        if (status == MatchStatus.UPCOMING) {
                            Text(
                                text = formatCountdown(match.kickoffEpochMillis, nowMillis),
                                style = MaterialTheme.typography.headlineSmall,
                                color = ZafariRedBright
                            )
                            Text(
                                text = "${match.matchDateText} • ${match.kickoffTimeText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZafariMuted
                            )
                        } else {
                            Text(
                                text = "${match.homeScore}  -  ${match.awayScore}",
                                style = MaterialTheme.typography.displayMedium,
                                color = ZafariWhite
                            )
                            Text(
                                text = if (status == MatchStatus.LIVE) match.liveMinuteText(nowMillis) else "FULL TIME",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (status == MatchStatus.LIVE) ZafariRedBright else ZafariMuted
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        TeamCrest(match.awayTeamName, match.awayTeamShort, match.awayLogoUrl, match.awayColorHex, size = 48.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = match.awayTeamName,
                            style = MaterialTheme.typography.titleSmall,
                            color = ZafariWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Stadium, contentDescription = null, tint = ZafariMuted, modifier = Modifier.size(14.dp))
                        Text(
                            text = match.stadium,
                            style = MaterialTheme.typography.bodySmall,
                            color = ZafariMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (status == MatchStatus.LIVE && match.streamAvailable) {
                        Button(
                            onClick = onWatchLive,
                            colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("banner_watch_live_btn")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("WATCH LIVE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchCard(
    match: FootballMatch,
    nowMillis: Long,
    onClick: () -> Unit,
    onWatchLive: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    compactLive: Boolean = false
) {
    val status = match.effectiveStatus(nowMillis)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (status == MatchStatus.LIVE) ZafariRed.copy(alpha = 0.7f) else ZafariRedBorder
        ),
        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (status == MatchStatus.LIVE) {
                        Brush.horizontalGradient(
                            listOf(ZafariRedDeep.copy(alpha = 0.35f), ZafariCharcoal, ZafariCharcoal)
                        )
                    } else {
                        Brush.horizontalGradient(listOf(ZafariCharcoal, ZafariCharcoal))
                    }
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.competitionName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ZafariMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                if (status == MatchStatus.LIVE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = match.liveMinuteText(nowMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = ZafariRedBright
                        )
                        LiveBadge()
                    }
                } else {
                    StatusBadge(status = status)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TeamCrest(match.homeTeamName, match.homeTeamShort, match.homeLogoUrl, match.homeColorHex, size = if (compactLive) 40.dp else 44.dp)
                    Text(
                        text = match.homeTeamName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ZafariWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    if (status == MatchStatus.UPCOMING || status == MatchStatus.POSTPONED) {
                        Text(
                            text = match.kickoffTimeText,
                            style = MaterialTheme.typography.headlineSmall,
                            color = ZafariWhite
                        )
                        Text(
                            text = match.matchDateText,
                            style = MaterialTheme.typography.labelSmall,
                            color = ZafariMuted
                        )
                    } else {
                        Text(
                            text = "${match.homeScore} : ${match.awayScore}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ZafariWhite
                        )
                        if (status == MatchStatus.LIVE) {
                            Text(
                                text = "IN PLAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZafariEmerald
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TeamCrest(match.awayTeamName, match.awayTeamShort, match.awayLogoUrl, match.awayColorHex, size = if (compactLive) 40.dp else 44.dp)
                    Text(
                        text = match.awayTeamName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ZafariWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (status == MatchStatus.UPCOMING) Icons.Rounded.Schedule else Icons.Rounded.Stadium,
                        contentDescription = null,
                        tint = ZafariMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (status == MatchStatus.UPCOMING) {
                            "Starts in ${formatCountdown(match.kickoffEpochMillis, nowMillis)}"
                        } else {
                            match.stadium
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ZafariMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (status == MatchStatus.LIVE && onWatchLive != null) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onWatchLive,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (match.streamAvailable) ZafariRed else ZafariCharcoalHigh
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("watch_live_btn_${match.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (match.streamAvailable) "WATCH LIVE" else "STREAM SOON",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.SportsSoccer,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ZafariRedBorder),
        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ZafariRedDeep.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(28.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = ZafariWhite, textAlign = TextAlign.Center)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ZafariMuted, textAlign = TextAlign.Center)
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = ZafariRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun LoadingBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = ZafariRedBright, strokeWidth = 3.dp)
    }
}
