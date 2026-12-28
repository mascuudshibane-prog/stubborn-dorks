package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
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
import com.example.data.Favorite
import com.example.data.FavoriteTargetType
import com.example.data.FootballMatch
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingBlock
import com.example.ui.state.UiState
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariCharcoal
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedBorder
import com.example.ui.theme.ZafariRedBright
import com.example.ui.theme.ZafariWhite

@Composable
fun CompetitionsScreen(
    competitionsState: UiState<List<Competition>>,
    matchesState: UiState<List<FootballMatch>>,
    favoritesState: UiState<List<Favorite>>,
    isAdmin: Boolean,
    onCompetitionClick: (Competition) -> Unit,
    onToggleFavorite: (Competition, Boolean) -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val competitions = (competitionsState as? UiState.Success)?.data.orEmpty()
    val matches = (matchesState as? UiState.Success)?.data.orEmpty()
    val favCompIds = (favoritesState as? UiState.Success)?.data.orEmpty()
        .filter { it.targetType == FavoriteTargetType.COMPETITION.name }
        .map { it.targetId }
        .toSet()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ZafariBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("SOMALI COMPETITIONS", style = MaterialTheme.typography.headlineMedium, color = ZafariWhite)
                Text(
                    text = "Mogadishu districts, regional cups, premier league & national fixtures.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZafariMuted
                )
            }
        }

        when (competitionsState) {
            is UiState.Loading -> item { LoadingBlock() }
            is UiState.Error -> item {
                EmptyStateCard("Unable to load competitions", competitionsState.message, Icons.Rounded.EmojiEvents)
            }
            is UiState.Success -> {
                if (competitions.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No competitions added yet",
                            subtitle = if (isAdmin) {
                                "Initialize all 9 official Somali football categories in one tap from Admin Studio."
                            } else {
                                "Competitions will appear here once published by the studio."
                            },
                            icon = Icons.Rounded.EmojiEvents,
                            actionLabel = if (isAdmin) "OPEN ADMIN STUDIO" else null,
                            onAction = if (isAdmin) onOpenAdmin else null
                        )
                    }
                } else {
                    items(competitions, key = { "comp_card_${it.id}" }) { comp ->
                        val matchCount = matches.count { it.competitionId == comp.id }
                        val isFav = favCompIds.contains(comp.id)
                        CompetitionCard(
                            competition = comp,
                            matchCount = matchCount,
                            isFavorite = isFav,
                            onClick = { onCompetitionClick(comp) },
                            onToggleFavorite = { onToggleFavorite(comp, isFav) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompetitionCard(
    competition: Competition,
    matchCount: Int,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_competition_poster) else null
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("competition_card_${competition.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (competition.featured) ZafariRed.copy(alpha = 0.65f) else ZafariRedBorder),
        colors = CardDefaults.cardColors(containerColor = ZafariCharcoal)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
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
                        Brush.horizontalGradient(
                            listOf(
                                ZafariBlack.copy(alpha = 0.94f),
                                ZafariBlack.copy(alpha = 0.72f),
                                ZafariBlack.copy(alpha = 0.35f)
                            )
                        )
                    )
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .testTag("fav_comp_${competition.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite ${competition.name}",
                    tint = if (isFavorite) ZafariRedBright else ZafariWhite
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.84f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ZafariRed
                    ) {
                        Text(
                            text = competition.shortName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ZafariWhite,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = competition.season,
                        style = MaterialTheme.typography.labelSmall,
                        color = ZafariMuted
                    )
                }
                Text(
                    text = competition.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ZafariWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!competition.description.isNullOrBlank()) {
                    Text(
                        text = competition.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZafariMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ZafariRedBright, modifier = Modifier.size(13.dp))
                        Text(competition.region, style = MaterialTheme.typography.labelSmall, color = ZafariWhite)
                    }
                    Text(
                        text = "$matchCount ${if (matchCount == 1) "match" else "matches"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZafariMuted
                    )
                }
            }
        }
    }
}
