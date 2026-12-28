package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminSettings
import com.example.data.AppNotification
import com.example.data.AuditLog
import com.example.data.Competition
import com.example.data.Favorite
import com.example.data.FavoriteTargetType
import com.example.data.FootballMatch
import com.example.data.MatchStatus
import com.example.data.MatchStream
import com.example.data.NotificationType
import com.example.data.StreamType
import com.example.data.Team
import com.example.data.UserProfile
import com.example.data.ZafariRepository
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface StreamLoadState {
    data object Idle : StreamLoadState
    data object Loading : StreamLoadState
    data class Ready(val stream: MatchStream) : StreamLoadState
    data class Unavailable(val message: String) : StreamLoadState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ZafariViewModel(
    private val repository: ZafariRepository,
    private val currentUser: FirebaseUser
) : ViewModel() {

    val currentUserId: String = currentUser.uid

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminVerified = MutableStateFlow(false)
    val adminVerified: StateFlow<Boolean> = _adminVerified.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _streamState = MutableStateFlow<StreamLoadState>(StreamLoadState.Idle)
    val streamState: StateFlow<StreamLoadState> = _streamState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUser)
            val admin = repository.checkIsAdmin(currentUser)
            _isAdmin.value = admin
            _adminVerified.value = true
        }
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiState("profile")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val competitions: StateFlow<UiState<List<Competition>>> =
        _isAdmin
            .flatMapLatest { admin -> repository.observeCompetitions(currentUserId, includeInactive = admin) }
            .toUiState("competitions")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val teams: StateFlow<UiState<List<Team>>> =
        _isAdmin
            .flatMapLatest { admin -> repository.observeTeams(currentUserId, includeInactive = admin) }
            .toUiState("teams")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val matches: StateFlow<UiState<List<FootballMatch>>> =
        _isAdmin
            .flatMapLatest { admin -> repository.observeMatches(currentUserId, includeDisabled = admin) }
            .toUiState("matches")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        _isAdmin
            .flatMapLatest { admin -> repository.observeNotifications(currentUserId, isAdmin = admin) }
            .toUiState("notifications")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val favorites: StateFlow<UiState<List<Favorite>>> =
        repository.observeFavorites(currentUserId)
            .toUiState("favorites")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    // Admin-only live streams (gated strictly behind _isAdmin == true!)
    val allUsers: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin
            .flatMapLatest { admin ->
                if (admin) repository.observeAllUsers(currentUserId) else flowOf(emptyList())
            }
            .toUiState("users")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

    val adminSettings: StateFlow<UiState<AdminSettings?>> =
        _isAdmin
            .flatMapLatest { admin ->
                if (admin) repository.observeAdminSettings(currentUserId) else flowOf(null)
            }
            .toUiState("admin_settings")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(null))

    val auditLogs: StateFlow<UiState<List<AuditLog>>> =
        _isAdmin
            .flatMapLatest { admin ->
                if (admin) repository.observeAuditLogs(currentUserId) else flowOf(emptyList())
            }
            .toUiState("audit_logs")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

    private fun <T> Flow<T>.toUiState(label: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(friendlyFirestoreMessage(root)))
            }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun loadStreamForMatch(match: FootballMatch, forceAdminFetch: Boolean = false) {
        if (!match.streamAvailable && !forceAdminFetch) {
            _streamState.value = StreamLoadState.Unavailable("Live stream will be available soon.")
            return
        }
        viewModelScope.launch {
            _streamState.value = StreamLoadState.Loading
            repository.getAuthorizedStream(match.id)
                .onSuccess { stream ->
                    if (stream != null && stream.streamUrl.startsWith("https://") &&
                        (forceAdminFetch || stream.authorized) &&
                        StreamType.fromRaw(stream.streamType) != StreamType.NONE
                    ) {
                        _streamState.value = StreamLoadState.Ready(stream)
                    } else {
                        _streamState.value = StreamLoadState.Unavailable(
                            stream?.fallbackMessage?.ifBlank { "Live stream will be available soon." }
                                ?: "Live stream will be available soon."
                        )
                    }
                }
                .onFailure {
                    _streamState.value = StreamLoadState.Unavailable("Live stream will be available soon.")
                }
        }
    }

    fun clearStreamState() {
        _streamState.value = StreamLoadState.Idle
    }

    fun updateProfile(fullName: String, username: String, photoUrl: String?, onDone: () -> Unit = {}) {
        runAction("Profile updated.") {
            repository.updateUserProfile(currentUserId, fullName, username, photoUrl)
                .also { if (it.isSuccess) onDone() }
        }
    }

    fun updateNotificationPrefs(master: Boolean, live: Boolean, upcoming: Boolean) {
        runAction("Notification preferences saved.") {
            repository.updateNotificationPreferences(currentUserId, master, live, upcoming)
        }
    }

    fun toggleFavorite(
        targetType: FavoriteTargetType,
        targetId: String,
        targetName: String,
        currentlyFav: Boolean
    ) {
        val profile = (userProfile.value as? UiState.Success)?.data
        val msg = if (currentlyFav) "Removed from favorites" else "Added to favorites"
        runAction(msg) {
            repository.toggleFavorite(
                userId = currentUserId,
                targetType = targetType,
                targetId = targetId,
                targetName = targetName,
                currentlyFavorite = currentlyFav,
                currentFavTeamIds = profile?.favoriteTeamIds.orEmpty(),
                currentFavCompIds = profile?.favoriteCompetitionIds.orEmpty()
            )
        }
    }

    fun refreshAdminStatus(onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val admin = repository.checkIsAdmin(currentUser)
            _isAdmin.value = admin
            _adminVerified.value = true
            onResult(admin)
        }
    }

    // --- ADMIN ACTIONS ---
    fun initializeSomaliCompetitions() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.initializeSomaliCompetitions()
                .onSuccess { count ->
                    _feedbackMessage.value = if (count > 0) "Initialized $count Somali football competitions."
                    else "All Somali competition categories already exist."
                }
                .onFailure { _feedbackMessage.value = friendlyFirestoreMessage(it) }
            _isBusy.value = false
        }
    }

    fun saveCompetition(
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
        active: Boolean,
        onDone: () -> Unit = {}
    ) {
        runAction(if (existingId == null) "Competition created." else "Competition updated.") {
            repository.saveCompetition(
                existingId, name, shortName, region, category, season,
                imageUrl, description, featured, sortOrder, active
            ).map { onDone() }
        }
    }

    fun deleteCompetition(id: String, name: String) {
        runAction("Competition deleted.") {
            repository.deleteCompetition(id, name)
        }
    }

    fun saveTeam(
        existingId: String?,
        name: String,
        shortName: String,
        city: String,
        stadium: String?,
        logoUrl: String?,
        primaryColorHex: String,
        secondaryColorHex: String,
        description: String?,
        active: Boolean,
        onDone: () -> Unit = {}
    ) {
        runAction(if (existingId == null) "Team added." else "Team updated.") {
            repository.saveTeam(
                existingId, name, shortName, city, stadium, logoUrl,
                primaryColorHex, secondaryColorHex, description, active
            ).map { onDone() }
        }
    }

    fun deleteTeam(id: String, name: String) {
        runAction("Team deleted.") {
            repository.deleteTeam(id, name)
        }
    }

    fun saveMatch(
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
        homeScore: Long,
        awayScore: Long,
        matchMinute: String,
        onDone: () -> Unit = {}
    ) {
        runAction(if (existingId == null) "Match scheduled." else "Match updated.") {
            repository.saveMatch(
                existingId, title, competition, homeTeam, awayTeam, stadium,
                matchDateText, kickoffTimeText, kickoffEpochMillis, durationMinutes,
                status, bannerUrl, description, featured, enabled, homeScore, awayScore, matchMinute
            ).map { onDone() }
        }
    }

    fun updateLiveControl(
        match: FootballMatch,
        status: MatchStatus,
        homeScore: Long,
        awayScore: Long,
        matchMinute: String,
        enabled: Boolean
    ) {
        runAction("Match status updated to ${status.label}.") {
            repository.updateMatchLiveControl(match.id, match.title, status, homeScore, awayScore, matchMinute, enabled)
        }
    }

    fun deleteMatch(match: FootballMatch) {
        runAction("Match deleted.") {
            repository.deleteMatch(match.id, match.title)
        }
    }

    fun saveMatchStream(
        match: FootballMatch,
        streamUrl: String,
        streamType: StreamType,
        authorized: Boolean,
        label: String,
        fallbackMessage: String,
        onDone: () -> Unit = {}
    ) {
        runAction("Stream settings saved.") {
            repository.saveMatchStream(match.id, match.title, streamUrl, streamType, authorized, label, fallbackMessage)
                .also { if (it.isSuccess) onDone() }
        }
    }

    fun publishNotification(
        title: String,
        body: String,
        type: NotificationType,
        matchId: String? = null,
        competitionId: String? = null,
        onDone: () -> Unit = {}
    ) {
        runAction("Notification published to users.") {
            repository.publishNotification(title, body, type, matchId, competitionId)
                .also { if (it.isSuccess) onDone() }
        }
    }

    fun updateUserStatus(target: UserProfile, status: String) {
        runAction("Account set to $status.") {
            repository.updateUserAccountStatus(target.userId.ifBlank { target.id }, target.fullName, status)
        }
    }

    fun saveAdminSettings(settings: AdminSettings) {
        runAction("Platform configuration saved.") {
            repository.saveAdminSettings(settings)
        }
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            block()
                .onSuccess { _feedbackMessage.value = successMessage }
                .onFailure { _feedbackMessage.value = friendlyFirestoreMessage(it) }
            _isBusy.value = false
        }
    }

    private companion object {
        const val TAG = "ZafariVM"
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
