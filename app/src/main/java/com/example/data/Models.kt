package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MatchStatus(val label: String) {
    UPCOMING("Upcoming"),
    LIVE("Live"),
    FINISHED("Finished"),
    POSTPONED("Postponed");

    companion object {
        fun fromRaw(raw: String?): MatchStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

enum class StreamType {
    HLS, MP4, NONE;

    companion object {
        fun fromRaw(raw: String?): StreamType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class NotificationType(val label: String) {
    UPCOMING("Upcoming"),
    STARTING("Starting Soon"),
    LIVE("Live Now"),
    FINISHED("Full Time"),
    COMPETITION("Competition");

    companion object {
        fun fromRaw(raw: String?): NotificationType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COMPETITION
    }
}

enum class FavoriteTargetType {
    TEAM, COMPETITION, MATCH;

    companion object {
        fun fromRaw(raw: String?): FavoriteTargetType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TEAM
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val emailVerified: Boolean = false,
    val photoUrl: String? = null,
    val accountStatus: String = "ACTIVE",
    val role: String = "USER",
    val notificationsEnabled: Boolean = true,
    val liveAlertsEnabled: Boolean = true,
    val upcomingAlertsEnabled: Boolean = true,
    val favoriteTeamIds: List<String> = emptyList(),
    val favoriteCompetitionIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Team(
    @DocumentId val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val city: String = "",
    val stadium: String? = null,
    val logoUrl: String? = null,
    val primaryColorHex: String = "#D91424",
    val secondaryColorHex: String = "#15151B",
    val description: String? = null,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Competition(
    @DocumentId val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val region: String = "Somalia",
    val category: String = "",
    val season: String = "2026/27",
    val imageUrl: String? = null,
    val description: String? = null,
    val featured: Boolean = false,
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FootballMatch(
    @DocumentId val id: String = "",
    val title: String = "",
    val competitionId: String = "",
    val competitionName: String = "",
    val competitionCategory: String = "",
    val homeTeamId: String = "",
    val homeTeamName: String = "",
    val homeTeamShort: String = "",
    val homeLogoUrl: String? = null,
    val homeColorHex: String? = "#D91424",
    val awayTeamId: String = "",
    val awayTeamName: String = "",
    val awayTeamShort: String = "",
    val awayLogoUrl: String? = null,
    val awayColorHex: String? = "#2B2B36",
    val homeScore: Long = 0L,
    val awayScore: Long = 0L,
    val stadium: String = "",
    val matchDateText: String = "",
    val kickoffTimeText: String = "",
    val kickoffEpochMillis: Long = 0L,
    val durationMinutes: Long = 110L,
    val matchMinute: String = "",
    val status: String = "UPCOMING",
    val bannerUrl: String? = null,
    val description: String? = null,
    val streamAvailable: Boolean = false,
    val enabled: Boolean = true,
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    /** Computes effective real-time match status honoring manual POSTPONED/FINISHED/LIVE overrides. */
    fun effectiveStatus(nowMillis: Long): MatchStatus {
        val stored = MatchStatus.fromRaw(status)
        if (stored == MatchStatus.POSTPONED || stored == MatchStatus.FINISHED) return stored
        if (stored == MatchStatus.LIVE) {
            val endAt = kickoffEpochMillis + durationMinutes * 60_000L
            return if (kickoffEpochMillis > 0L && nowMillis > endAt + 30 * 60_000L) MatchStatus.FINISHED else MatchStatus.LIVE
        }
        if (kickoffEpochMillis > 0L) {
            val endAt = kickoffEpochMillis + durationMinutes * 60_000L
            return when {
                nowMillis >= endAt -> MatchStatus.FINISHED
                nowMillis >= kickoffEpochMillis -> MatchStatus.LIVE
                else -> MatchStatus.UPCOMING
            }
        }
        return stored
    }

    fun liveMinuteText(nowMillis: Long): String {
        if (matchMinute.isNotBlank()) return matchMinute
        if (kickoffEpochMillis <= 0L) return "LIVE"
        val elapsedMin = ((nowMillis - kickoffEpochMillis) / 60_000L).coerceAtLeast(1L)
        return when {
            elapsedMin <= 45L -> "${elapsedMin}'"
            elapsedMin in 46L..60L -> "HT"
            elapsedMin <= 105L -> "${(elapsedMin - 15L).coerceAtLeast(46L)}'"
            else -> "90+'"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class MatchStream(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val streamUrl: String = "",
    val streamType: String = "NONE",
    val authorized: Boolean = false,
    val label: String = "Main Broadcast",
    val fallbackMessage: String = "Live stream will be available soon.",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "COMPETITION",
    val matchId: String? = null,
    val competitionId: String? = null,
    val targetScope: String = "ALL",
    val userId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Favorite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetType: String = "TEAM",
    val targetId: String = "",
    val targetName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSettings(
    @DocumentId val id: String = "",
    val fixturesApiBaseUrl: String? = null,
    val liveScoresApiBaseUrl: String? = null,
    val statsApiBaseUrl: String? = null,
    val teamsApiBaseUrl: String? = null,
    val competitionsApiBaseUrl: String? = null,
    val notificationsApiBaseUrl: String? = null,
    val fixturesApiConfigured: Boolean = false,
    val liveScoresApiConfigured: Boolean = false,
    val statsApiConfigured: Boolean = false,
    val teamsApiConfigured: Boolean = false,
    val competitionsApiConfigured: Boolean = false,
    val notificationsApiConfigured: Boolean = false,
    val pushNotificationsEnabled: Boolean = false,
    val maintenanceMode: Boolean = false,
    val platformTagline: String = "Somali Football Live",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val entityType: String = "",
    val entityId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class SomaliCompetitionSeed(
    val docId: String,
    val name: String,
    val shortName: String,
    val region: String,
    val category: String,
    val season: String,
    val description: String,
    val featured: Boolean,
    val sortOrder: Long
)

object SomaliFootballCategories {
    val defaultCompetitions: List<SomaliCompetitionSeed> = listOf(
        SomaliCompetitionSeed(
            docId = "comp_somali_premier_league",
            name = "Somali Premier League",
            shortName = "SPL",
            region = "Somalia",
            category = "Somali Premier League",
            season = "2026/27",
            description = "The premier top-flight football division in Somalia featuring top Mogadishu and national clubs.",
            featured = true,
            sortOrder = 1L
        ),
        SomaliCompetitionSeed(
            docId = "comp_mogadishu_district",
            name = "Mogadishu District Football",
            shortName = "MDF",
            region = "Mogadishu",
            category = "Mogadishu District Football",
            season = "2026/27",
            description = "Inter-district knockout and league football across Benadir's Mogadishu districts.",
            featured = true,
            sortOrder = 2L
        ),
        SomaliCompetitionSeed(
            docId = "comp_mogadishu_regional",
            name = "Mogadishu Regional Competitions",
            shortName = "MRC",
            region = "Benadir / Mogadishu",
            category = "Mogadishu Regional Competitions",
            season = "2026/27",
            description = "Regional cup tournaments and youth championships hosted in Mogadishu.",
            featured = false,
            sortOrder = 3L
        ),
        SomaliCompetitionSeed(
            docId = "comp_somali_national_league",
            name = "Somali National League",
            shortName = "SNL",
            region = "Somalia",
            category = "Somali National League",
            season = "2026/27",
            description = "National league pathway uniting champions from Somali football regions.",
            featured = false,
            sortOrder = 4L
        ),
        SomaliCompetitionSeed(
            docId = "comp_somali_cup",
            name = "Somali Cup",
            shortName = "SC",
            region = "Somalia",
            category = "Somali Cup",
            season = "2026/27",
            description = "Somalia's flagship national knockout football cup.",
            featured = true,
            sortOrder = 5L
        ),
        SomaliCompetitionSeed(
            docId = "comp_regional_competitions",
            name = "Regional Football Competitions",
            shortName = "RFC",
            region = "Somalia",
            category = "Regional Football Competitions",
            season = "2026/27",
            description = "Inter-state and regional championship football across federal member states.",
            featured = false,
            sortOrder = 6L
        ),
        SomaliCompetitionSeed(
            docId = "comp_national_team",
            name = "National Team Matches",
            shortName = "OCEAN STARS",
            region = "International",
            category = "National Team Matches",
            season = "2026/27",
            description = "Official international fixtures and qualifiers for the Somalia national football teams.",
            featured = true,
            sortOrder = 7L
        ),
        SomaliCompetitionSeed(
            docId = "comp_friendly_matches",
            name = "Friendly Matches",
            shortName = "FRI",
            region = "Somalia",
            category = "Friendly Matches",
            season = "2026/27",
            description = "Pre-season exhibitions, charity fixtures, and club friendlies.",
            featured = false,
            sortOrder = 8L
        ),
        SomaliCompetitionSeed(
            docId = "comp_other_somali",
            name = "Other Somali Football Competitions",
            shortName = "OTHER",
            region = "Somalia",
            category = "Other Somali Football Competitions",
            season = "2026/27",
            description = "Additional community cups, super cups, and special Somali tournaments.",
            featured = false,
            sortOrder = 9L
        )
    )
}
