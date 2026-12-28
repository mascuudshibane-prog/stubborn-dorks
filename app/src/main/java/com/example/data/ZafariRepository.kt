package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ZafariRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val bootstrapAdminEmail = "zafaritvadmin@gmail.com"

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun safeId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private fun sanitizeHttpsUrl(url: String?): String? {
        val trimmed = url?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        require(trimmed.startsWith("https://")) { "URL must start with https://" }
        require(trimmed.length <= 1000) { "URL must be 1000 characters or fewer" }
        return trimmed
    }

    private fun isValidHexColor(hex: String): Boolean =
        Regex("^#[0-9A-Fa-f]{6}$").matches(hex.trim())

    // --- USER PROFILE ---
    suspend fun ensureUserProfile(firebaseUser: FirebaseUser): Result<Unit> {
        val path = "users/${firebaseUser.uid}"
        return try {
            val uid = requireUserId()
            check(uid == firebaseUser.uid) { "Authenticated session changed." }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val baseName = firebaseUser.displayName?.trim().takeUnless { it.isNullOrBlank() }
                    ?: firebaseUser.email?.substringBefore("@")?.take(30)
                    ?: "Zafari Fan"
                val baseUsername = baseName
                    .lowercase()
                    .replace(Regex("[^a-z0-9_]"), "_")
                    .trim('_')
                    .ifBlank { "fan" }
                    .let { if (it.length < 3) "${it}_tv" else it }
                    .take(24)
                val email = firebaseUser.email?.trim().takeUnless { it.isNullOrBlank() } ?: "user@zafari.tv"
                val photoUrl = firebaseUser.photoUrl?.toString()?.takeIf { it.startsWith("https://") && it.length <= 1000 }
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "fullName" to baseName.take(80),
                    "username" to baseUsername.take(32),
                    "email" to email.take(160),
                    "emailVerified" to firebaseUser.isEmailVerified,
                    "photoUrl" to photoUrl,
                    "accountStatus" to "ACTIVE",
                    "role" to "USER",
                    "notificationsEnabled" to true,
                    "liveAlertsEnabled" to true,
                    "upcomingAlertsEnabled" to true,
                    "favoriteTeamIds" to emptyList<String>(),
                    "favoriteCompetitionIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, path, userId); throw error }
        )
    }

    suspend fun updateUserProfile(
        userId: String,
        fullName: String,
        username: String,
        photoUrl: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val cleanName = fullName.trim()
            val cleanUser = username.trim()
            require(cleanName.length in 1..80) { "Full name must be between 1 and 80 characters." }
            require(cleanUser.length in 3..32) { "Username must be between 3 and 32 characters." }
            val cleanPhoto = sanitizeHttpsUrl(photoUrl)
            val updates = mutableMapOf<String, Any>(
                "fullName" to cleanName,
                "username" to cleanUser,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanPhoto != null) updates["photoUrl"] = cleanPhoto
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNotificationPreferences(
        userId: String,
        masterEnabled: Boolean,
        liveAlerts: Boolean,
        upcomingAlerts: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user update." }
            db.collection("users").document(uid).update(
                mapOf(
                    "notificationsEnabled" to masterEnabled,
                    "liveAlertsEnabled" to liveAlerts,
                    "upcomingAlertsEnabled" to upcomingAlerts,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (user.email?.equals(bootstrapAdminEmail, ignoreCase = true) == true && user.isEmailVerified) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    // --- PUBLIC AUTHENTICATED CATALOG STREAMS (strictly aligned with firestore.rules allow list!) ---
    fun observeCompetitions(userId: String, includeInactive: Boolean): Flow<List<Competition>> = flow {
        val path = "competitions"
        val query = if (includeInactive) {
            db.collection("competitions")
        } else {
            db.collection("competitions").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Competition::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<Competition> { it.sortOrder }.thenBy { it.name })
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
        )
    }

    fun observeTeams(userId: String, includeInactive: Boolean): Flow<List<Team>> = flow {
        val path = "teams"
        val query = if (includeInactive) {
            db.collection("teams")
        } else {
            db.collection("teams").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Team::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
        )
    }

    fun observeMatches(userId: String, includeDisabled: Boolean): Flow<List<FootballMatch>> = flow {
        val path = "matches"
        val query = if (includeDisabled) {
            db.collection("matches")
        } else {
            db.collection("matches").whereEqualTo("enabled", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(FootballMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.kickoffEpochMillis }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
        )
    }

    fun observeNotifications(userId: String, isAdmin: Boolean): Flow<List<AppNotification>> = flow {
        val path = "notifications"
        val query = if (isAdmin) {
            db.collection("notifications")
        } else {
            db.collection("notifications").whereEqualTo("targetScope", "ALL")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
        )
    }

    fun observeFavorites(userId: String): Flow<List<Favorite>> = flow {
        val path = "favorites"
        emitAll(
            db.collection("favorites")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Favorite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
        )
    }

    suspend fun getAuthorizedStream(matchId: String): Result<MatchStream?> {
        val path = "streams/$matchId"
        return try {
            requireUserId()
            val snap = db.collection("streams").document(matchId).get().await()
            val stream = snap.toObject(MatchStream::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(stream)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(
        userId: String,
        targetType: FavoriteTargetType,
        targetId: String,
        targetName: String,
        currentlyFavorite: Boolean,
        currentFavTeamIds: List<String>,
        currentFavCompIds: List<String>
    ): Result<Unit> {
        val favDocId = "${userId}_${targetType.name}_$targetId".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val path = "favorites/$favDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user favorite update." }
            val favRef = db.collection("favorites").document(favDocId)
            if (currentlyFavorite) {
                favRef.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "targetType" to targetType.name,
                    "targetId" to targetId,
                    "targetName" to targetName.take(100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                favRef.set(payload).await()
            }
            // Mirror team / competition favorites on user profile within bounded limits
            val userRef = db.collection("users").document(uid)
            when (targetType) {
                FavoriteTargetType.TEAM -> {
                    val updated = if (currentlyFavorite) currentFavTeamIds - targetId
                    else (currentFavTeamIds + targetId).distinct().take(30)
                    userRef.update("favoriteTeamIds", updated, "updatedAt", FieldValue.serverTimestamp()).await()
                }
                FavoriteTargetType.COMPETITION -> {
                    val updated = if (currentlyFavorite) currentFavCompIds - targetId
                    else (currentFavCompIds + targetId).distinct().take(20)
                    userRef.update("favoriteCompetitionIds", updated, "updatedAt", FieldValue.serverTimestamp()).await()
                }
                FavoriteTargetType.MATCH -> Unit
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN READ STREAMS ---
    fun observeAllUsers(adminUid: String): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, "users", adminUid); throw error }
        )
    }

    fun observeAdminSettings(adminUid: String): Flow<AdminSettings?> = flow {
        emitAll(
            db.collection("admin_settings").document("platform_config")
                .snapshots()
                .map { snap -> snap.toObject(AdminSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, "admin_settings/platform_config", adminUid); throw error }
        )
    }

    fun observeAuditLogs(adminUid: String): Flow<List<AuditLog>> = flow {
        emitAll(
            db.collection("audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(60)
                }
                .catch { error -> logFlowError(error, OperationType.LIST, "audit_logs", adminUid); throw error }
        )
    }

    // --- ADMIN MUTATIONS ---
    private suspend fun writeAuditLog(action: String, entityType: String, entityId: String, summary: String) {
        val user = auth.currentUser ?: return
        val logId = safeId("log")
        val payload = mapOf(
            "actorUid" to user.uid,
            "actorEmail" to (user.email ?: "admin").take(160),
            "action" to action.take(80),
            "entityType" to entityType.take(40),
            "entityId" to entityId.take(128),
            "summary" to summary.take(300),
            "createdAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            db.collection("audit_logs").document(logId).set(payload).await()
        }
    }

    suspend fun initializeSomaliCompetitions(): Result<Int> {
        return try {
            requireUserId()
            var created = 0
            for (seed in SomaliFootballCategories.defaultCompetitions) {
                val ref = db.collection("competitions").document(seed.docId)
                val existing = ref.get().await()
                if (!existing.exists()) {
                    val payload = mapOf(
                        "name" to seed.name,
                        "shortName" to seed.shortName,
                        "region" to seed.region,
                        "category" to seed.category,
                        "season" to seed.season,
                        "description" to seed.description,
                        "featured" to seed.featured,
                        "sortOrder" to seed.sortOrder,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    ref.set(payload).await()
                    created++
                }
            }
            writeAuditLog("INIT_COMPETITIONS", "COMPETITION", "batch", "Initialized $created Somali football competition categories.")
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "competitions")
            Result.failure(e)
        }
    }

    suspend fun saveCompetition(
        existingId: String?,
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
    ): Result<String> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: safeId("comp")
        val path = "competitions/$docId"
        return try {
            requireUserId()
            val cleanName = name.trim()
            val cleanShort = shortName.trim()
            require(cleanName.length in 2..80) { "Competition name must be 2–80 characters." }
            require(cleanShort.length in 1..30) { "Short name must be 1–30 characters." }
            val cleanImage = sanitizeHttpsUrl(imageUrl)
            val cleanDesc = description?.trim()?.take(600).takeUnless { it.isNullOrEmpty() }
            val ref = db.collection("competitions").document(docId)
            if (existingId.isNullOrBlank()) {
                val payload = mutableMapOf<String, Any?>(
                    "name" to cleanName,
                    "shortName" to cleanShort,
                    "region" to region.trim().ifBlank { "Somalia" }.take(60),
                    "category" to category.trim().ifBlank { cleanName }.take(60),
                    "season" to season.trim().ifBlank { "2026/27" }.take(30),
                    "imageUrl" to cleanImage,
                    "description" to cleanDesc,
                    "featured" to featured,
                    "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                ref.set(payload).await()
                writeAuditLog("CREATE_COMPETITION", "COMPETITION", docId, "Created competition $cleanName")
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "shortName" to cleanShort,
                    "region" to region.trim().ifBlank { "Somalia" }.take(60),
                    "category" to category.trim().ifBlank { cleanName }.take(60),
                    "season" to season.trim().ifBlank { "2026/27" }.take(30),
                    "featured" to featured,
                    "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanImage != null) updates["imageUrl"] = cleanImage
                if (cleanDesc != null) updates["description"] = cleanDesc
                ref.update(updates).await()
                writeAuditLog("UPDATE_COMPETITION", "COMPETITION", docId, "Updated competition $cleanName")
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCompetition(competitionId: String, name: String): Result<Unit> {
        val path = "competitions/$competitionId"
        return try {
            requireUserId()
            db.collection("competitions").document(competitionId).delete().await()
            writeAuditLog("DELETE_COMPETITION", "COMPETITION", competitionId, "Deleted competition $name")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTeam(
        existingId: String?,
        name: String,
        shortName: String,
        city: String,
        stadium: String?,
        logoUrl: String?,
        primaryColorHex: String,
        secondaryColorHex: String,
        description: String?,
        active: Boolean
    ): Result<String> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: safeId("team")
        val path = "teams/$docId"
        return try {
            requireUserId()
            val cleanName = name.trim()
            val cleanShort = shortName.trim().uppercase()
            require(cleanName.length in 2..80) { "Team name must be 2–80 characters." }
            require(cleanShort.length in 1..20) { "Short name must be 1–20 characters." }
            val pHex = primaryColorHex.trim().ifBlank { "#D91424" }
            val sHex = secondaryColorHex.trim().ifBlank { "#15151B" }
            require(isValidHexColor(pHex) && isValidHexColor(sHex)) { "Colors must be hex like #D91424" }
            val cleanLogo = sanitizeHttpsUrl(logoUrl)
            val cleanStadium = stadium?.trim()?.take(100).takeUnless { it.isNullOrEmpty() }
            val cleanDesc = description?.trim()?.take(500).takeUnless { it.isNullOrEmpty() }
            val ref = db.collection("teams").document(docId)
            if (existingId.isNullOrBlank()) {
                val payload = mutableMapOf<String, Any?>(
                    "name" to cleanName,
                    "shortName" to cleanShort,
                    "city" to city.trim().ifBlank { "Mogadishu" }.take(60),
                    "stadium" to cleanStadium,
                    "logoUrl" to cleanLogo,
                    "primaryColorHex" to pHex,
                    "secondaryColorHex" to sHex,
                    "description" to cleanDesc,
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                ref.set(payload).await()
                writeAuditLog("CREATE_TEAM", "TEAM", docId, "Added team $cleanName")
            } else {
                val updates = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "shortName" to cleanShort,
                    "city" to city.trim().ifBlank { "Mogadishu" }.take(60),
                    "primaryColorHex" to pHex,
                    "secondaryColorHex" to sHex,
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanStadium != null) updates["stadium"] = cleanStadium
                if (cleanLogo != null) updates["logoUrl"] = cleanLogo
                if (cleanDesc != null) updates["description"] = cleanDesc
                ref.update(updates).await()
                writeAuditLog("UPDATE_TEAM", "TEAM", docId, "Updated team $cleanName")
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTeam(teamId: String, name: String): Result<Unit> {
        val path = "teams/$teamId"
        return try {
            requireUserId()
            db.collection("teams").document(teamId).delete().await()
            writeAuditLog("DELETE_TEAM", "TEAM", teamId, "Deleted team $name")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMatch(
        existingId: String?,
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
        homeScore: Long = 0L,
        awayScore: Long = 0L,
        matchMinute: String = ""
    ): Result<String> {
        val docId = existingId?.takeIf { it.isNotBlank() } ?: safeId("match")
        val path = "matches/$docId"
        return try {
            requireUserId()
            val cleanTitle = title.trim().ifBlank { "${homeTeam.name} vs ${awayTeam.name}" }.take(120)
            require(cleanTitle.length >= 2) { "Match title is required." }
            require(stadium.trim().isNotBlank()) { "Stadium is required." }
            require(matchDateText.trim().isNotBlank()) { "Match date is required." }
            require(kickoffTimeText.trim().isNotBlank()) { "Kickoff time is required." }
            val cleanBanner = sanitizeHttpsUrl(bannerUrl)
            val cleanDesc = description?.trim()?.take(1000).takeUnless { it.isNullOrEmpty() }
            val ref = db.collection("matches").document(docId)
            if (existingId.isNullOrBlank()) {
                val payload = mutableMapOf<String, Any?>(
                    "title" to cleanTitle,
                    "competitionId" to competition.id,
                    "competitionName" to competition.name.take(80),
                    "competitionCategory" to competition.category.take(60),
                    "homeTeamId" to homeTeam.id,
                    "homeTeamName" to homeTeam.name.take(80),
                    "homeTeamShort" to homeTeam.shortName.take(12),
                    "homeLogoUrl" to homeTeam.logoUrl?.takeIf { it.startsWith("https://") },
                    "homeColorHex" to homeTeam.primaryColorHex,
                    "awayTeamId" to awayTeam.id,
                    "awayTeamName" to awayTeam.name.take(80),
                    "awayTeamShort" to awayTeam.shortName.take(12),
                    "awayLogoUrl" to awayTeam.logoUrl?.takeIf { it.startsWith("https://") },
                    "awayColorHex" to awayTeam.primaryColorHex,
                    "homeScore" to homeScore.coerceIn(0L, 99L),
                    "awayScore" to awayScore.coerceIn(0L, 99L),
                    "stadium" to stadium.trim().take(100),
                    "matchDateText" to matchDateText.trim().take(40),
                    "kickoffTimeText" to kickoffTimeText.trim().take(20),
                    "kickoffEpochMillis" to kickoffEpochMillis.coerceAtLeast(0L),
                    "durationMinutes" to durationMinutes.coerceIn(30L, 240L),
                    "matchMinute" to matchMinute.trim().take(12),
                    "status" to status.name,
                    "bannerUrl" to cleanBanner,
                    "description" to cleanDesc,
                    "streamAvailable" to false,
                    "enabled" to enabled,
                    "featured" to featured,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                ref.set(payload).await()
                writeAuditLog("CREATE_MATCH", "MATCH", docId, "Scheduled $cleanTitle")
            } else {
                val updates = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "competitionId" to competition.id,
                    "competitionName" to competition.name.take(80),
                    "competitionCategory" to competition.category.take(60),
                    "homeTeamId" to homeTeam.id,
                    "homeTeamName" to homeTeam.name.take(80),
                    "homeTeamShort" to homeTeam.shortName.take(12),
                    "homeColorHex" to homeTeam.primaryColorHex,
                    "awayTeamId" to awayTeam.id,
                    "awayTeamName" to awayTeam.name.take(80),
                    "awayTeamShort" to awayTeam.shortName.take(12),
                    "awayColorHex" to awayTeam.primaryColorHex,
                    "homeScore" to homeScore.coerceIn(0L, 99L),
                    "awayScore" to awayScore.coerceIn(0L, 99L),
                    "stadium" to stadium.trim().take(100),
                    "matchDateText" to matchDateText.trim().take(40),
                    "kickoffTimeText" to kickoffTimeText.trim().take(20),
                    "kickoffEpochMillis" to kickoffEpochMillis.coerceAtLeast(0L),
                    "durationMinutes" to durationMinutes.coerceIn(30L, 240L),
                    "matchMinute" to matchMinute.trim().take(12),
                    "status" to status.name,
                    "enabled" to enabled,
                    "featured" to featured,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (homeTeam.logoUrl?.startsWith("https://") == true) updates["homeLogoUrl"] = homeTeam.logoUrl
                if (awayTeam.logoUrl?.startsWith("https://") == true) updates["awayLogoUrl"] = awayTeam.logoUrl
                if (cleanBanner != null) updates["bannerUrl"] = cleanBanner
                if (cleanDesc != null) updates["description"] = cleanDesc
                ref.update(updates).await()
                writeAuditLog("UPDATE_MATCH", "MATCH", docId, "Updated $cleanTitle (${status.name})")
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMatchLiveControl(
        matchId: String,
        title: String,
        status: MatchStatus,
        homeScore: Long,
        awayScore: Long,
        matchMinute: String,
        enabled: Boolean
    ): Result<Unit> {
        val path = "matches/$matchId"
        return try {
            requireUserId()
            db.collection("matches").document(matchId).update(
                mapOf(
                    "status" to status.name,
                    "homeScore" to homeScore.coerceIn(0L, 99L),
                    "awayScore" to awayScore.coerceIn(0L, 99L),
                    "matchMinute" to matchMinute.trim().take(12),
                    "enabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("LIVE_CONTROL", "MATCH", matchId, "$title -> ${status.name} ($homeScore-$awayScore)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMatch(matchId: String, title: String): Result<Unit> {
        val path = "matches/$matchId"
        return try {
            requireUserId()
            db.collection("matches").document(matchId).delete().await()
            runCatching { db.collection("streams").document(matchId).delete().await() }
            writeAuditLog("DELETE_MATCH", "MATCH", matchId, "Deleted match $title")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMatchStream(
        matchId: String,
        matchTitle: String,
        streamUrl: String,
        streamType: StreamType,
        authorized: Boolean,
        label: String,
        fallbackMessage: String
    ): Result<Unit> {
        val path = "streams/$matchId"
        return try {
            val uid = requireUserId()
            val cleanUrl = streamUrl.trim()
            if (cleanUrl.isNotEmpty()) {
                require(cleanUrl.startsWith("https://")) { "Stream URL must use secure https://" }
                require(cleanUrl.length <= 1000) { "Stream URL is too long." }
            }
            val streamRef = db.collection("streams").document(matchId)
            val snap = streamRef.get().await()
            val effectiveAvailable = authorized && cleanUrl.isNotEmpty() && streamType != StreamType.NONE
            if (!snap.exists()) {
                val payload = mapOf(
                    "matchId" to matchId,
                    "streamUrl" to cleanUrl,
                    "streamType" to streamType.name,
                    "authorized" to authorized,
                    "label" to label.trim().ifBlank { "Main Broadcast" }.take(80),
                    "fallbackMessage" to fallbackMessage.trim().ifBlank { "Live stream will be available soon." }.take(200),
                    "updatedByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                streamRef.set(payload).await()
            } else {
                streamRef.update(
                    mapOf(
                        "streamUrl" to cleanUrl,
                        "streamType" to streamType.name,
                        "authorized" to authorized,
                        "label" to label.trim().ifBlank { "Main Broadcast" }.take(80),
                        "fallbackMessage" to fallbackMessage.trim().ifBlank { "Live stream will be available soon." }.take(200),
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            db.collection("matches").document(matchId).update(
                "streamAvailable", effectiveAvailable,
                "updatedAt", FieldValue.serverTimestamp()
            ).await()
            writeAuditLog("UPDATE_STREAM", "STREAM", matchId, "Updated stream for $matchTitle (available=$effectiveAvailable)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun publishNotification(
        title: String,
        body: String,
        type: NotificationType,
        matchId: String? = null,
        competitionId: String? = null
    ): Result<Unit> {
        val docId = safeId("notif")
        val path = "notifications/$docId"
        return try {
            requireUserId()
            require(title.trim().length in 2..120) { "Notification title must be 2–120 characters." }
            require(body.trim().length in 1..500) { "Notification body must be 1–500 characters." }
            val payload = mutableMapOf<String, Any?>(
                "title" to title.trim().take(120),
                "body" to body.trim().take(500),
                "type" to type.name,
                "matchId" to matchId?.takeIf { it.isNotBlank() },
                "competitionId" to competitionId?.takeIf { it.isNotBlank() },
                "targetScope" to "ALL",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            db.collection("notifications").document(docId).set(payload).await()
            writeAuditLog("PUBLISH_NOTIFICATION", "NOTIFICATION", docId, "Sent notification: ${title.trim()}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserAccountStatus(targetUserId: String, targetName: String, status: String): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            require(status == "ACTIVE" || status == "SUSPENDED") { "Invalid account status." }
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "accountStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("USER_STATUS", "USER", targetUserId, "Set $targetName status to $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdminSettings(settings: AdminSettings): Result<Unit> {
        val path = "admin_settings/platform_config"
        return try {
            requireUserId()
            val ref = db.collection("admin_settings").document("platform_config")
            val payload = mapOf<String, Any>(
                "fixturesApiBaseUrl" to (sanitizeHttpsUrl(settings.fixturesApiBaseUrl) ?: ""),
                "liveScoresApiBaseUrl" to (sanitizeHttpsUrl(settings.liveScoresApiBaseUrl) ?: ""),
                "statsApiBaseUrl" to (sanitizeHttpsUrl(settings.statsApiBaseUrl) ?: ""),
                "teamsApiBaseUrl" to (sanitizeHttpsUrl(settings.teamsApiBaseUrl) ?: ""),
                "competitionsApiBaseUrl" to (sanitizeHttpsUrl(settings.competitionsApiBaseUrl) ?: ""),
                "notificationsApiBaseUrl" to (sanitizeHttpsUrl(settings.notificationsApiBaseUrl) ?: ""),
                "fixturesApiConfigured" to settings.fixturesApiConfigured,
                "liveScoresApiConfigured" to settings.liveScoresApiConfigured,
                "statsApiConfigured" to settings.statsApiConfigured,
                "teamsApiConfigured" to settings.teamsApiConfigured,
                "competitionsApiConfigured" to settings.competitionsApiConfigured,
                "notificationsApiConfigured" to settings.notificationsApiConfigured,
                "pushNotificationsEnabled" to settings.pushNotificationsEnabled,
                "maintenanceMode" to settings.maintenanceMode,
                "platformTagline" to settings.platformTagline.trim().take(140),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            writeAuditLog("UPDATE_SETTINGS", "SETTINGS", "platform_config", "Updated API configuration placeholders")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logFlowError(error: Throwable, operationType: OperationType, path: String, uid: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) return
        val exceptionToLog = fsError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
