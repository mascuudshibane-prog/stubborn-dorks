package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.FavoriteTargetType
import com.example.data.ZafariRepository
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminGateScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompetitionsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.state.UiState
import com.example.ui.state.ZafariViewModel
import com.example.ui.theme.ZafariBlack
import com.example.ui.theme.ZafariMuted
import com.example.ui.theme.ZafariObsidian
import com.example.ui.theme.ZafariRed
import com.example.ui.theme.ZafariRedDeep
import com.example.ui.theme.ZafariWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object ZafariRoutes {
    const val HOME = "home"
    const val LIVE = "live"
    const val MATCHES = "matches"
    const val COMPETITIONS = "competitions"
    const val PROFILE = "profile"
    const val SEARCH = "search"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN_GATE = "admin_gate"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val MATCH_DETAIL = "match_detail/{matchId}?autoPlay={autoPlay}"

    fun matchDetail(matchId: String, autoPlay: Boolean = false) =
        "match_detail/$matchId?autoPlay=$autoPlay"
}

private enum class BottomNavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(ZafariRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    LIVE(ZafariRoutes.LIVE, "Live", Icons.Rounded.LiveTv, Icons.Outlined.LiveTv),
    MATCHES(ZafariRoutes.MATCHES, "Matches", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    COMPETITIONS(ZafariRoutes.COMPETITIONS, "Leagues", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE(ZafariRoutes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun ZafariApp() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    Crossfade(targetState = currentUser, label = "auth_gate") { user ->
        if (user == null) {
            AuthScreen(onAuthSuccess = {})
        } else {
            key(user.uid) {
                AuthenticatedZafariShell(firebaseUser = user)
            }
        }
    }
}

@Composable
private fun AuthenticatedZafariShell(firebaseUser: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ZafariViewModel = viewModel(
        key = firebaseUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ZafariViewModel(ZafariRepository(db), firebaseUser)
            }
        }
    )

    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val matchesState by viewModel.matches.collectAsStateWithLifecycle()
    val competitionsState by viewModel.competitions.collectAsStateWithLifecycle()
    val teamsState by viewModel.teams.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favorites.collectAsStateWithLifecycle()
    val allUsersState by viewModel.allUsers.collectAsStateWithLifecycle()
    val settingsState by viewModel.adminSettings.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogs.collectAsStateWithLifecycle()
    val streamState by viewModel.streamState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminVerified by viewModel.adminVerified.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var filterCompIdForMatches by remember { mutableStateOf<String?>(null) }

    val showBottomChrome = currentRoute in BottomNavDest.entries.map { it.route }
    val notifCount = (notificationsState as? UiState.Success)?.data?.size ?: 0
    val matches = (matchesState as? UiState.Success)?.data.orEmpty()
    val favorites = (favoritesState as? UiState.Success)?.data.orEmpty()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ZafariBlack)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ZafariBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomChrome && !useRail) {
                    NavigationBar(
                        containerColor = ZafariObsidian,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        BottomNavDest.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (dest == BottomNavDest.MATCHES) filterCompIdForMatches = null
                                    navController.navigate(dest.route) {
                                        popUpTo(ZafariRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ZafariWhite,
                                    selectedTextColor = ZafariWhite,
                                    indicatorColor = ZafariRedDeep,
                                    unselectedIconColor = ZafariMuted,
                                    unselectedTextColor = ZafariMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding)
            ) {
                if (showBottomChrome && useRail) {
                    NavigationRail(
                        containerColor = ZafariObsidian,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        BottomNavDest.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (dest == BottomNavDest.MATCHES) filterCompIdForMatches = null
                                    navController.navigate(dest.route) {
                                        popUpTo(ZafariRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ZafariWhite,
                                    selectedTextColor = ZafariWhite,
                                    indicatorColor = ZafariRedDeep,
                                    unselectedIconColor = ZafariMuted,
                                    unselectedTextColor = ZafariMuted
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = ZafariRoutes.HOME
                    ) {
                        composable(ZafariRoutes.HOME) {
                            HomeScreen(
                                userProfileState = userProfileState,
                                matchesState = matchesState,
                                competitionsState = competitionsState,
                                unreadNotificationsCount = notifCount,
                                nowMillis = nowMillis,
                                isAdmin = isAdmin,
                                onMatchClick = { navController.navigate(ZafariRoutes.matchDetail(it.id, autoPlay = false)) },
                                onWatchLive = { navController.navigate(ZafariRoutes.matchDetail(it.id, autoPlay = true)) },
                                onCompetitionClick = {
                                    filterCompIdForMatches = it.id
                                    navController.navigate(ZafariRoutes.MATCHES)
                                },
                                onSeeAllLive = { navController.navigate(ZafariRoutes.LIVE) },
                                onSeeAllMatches = {
                                    filterCompIdForMatches = null
                                    navController.navigate(ZafariRoutes.MATCHES)
                                },
                                onSeeAllCompetitions = { navController.navigate(ZafariRoutes.COMPETITIONS) },
                                onOpenSearch = { navController.navigate(ZafariRoutes.SEARCH) },
                                onOpenNotifications = { navController.navigate(ZafariRoutes.NOTIFICATIONS) },
                                onOpenProfile = { navController.navigate(ZafariRoutes.PROFILE) },
                                onOpenAdmin = { navController.navigate(ZafariRoutes.ADMIN_GATE) }
                            )
                        }

                        composable(ZafariRoutes.LIVE) {
                            LiveScreen(
                                matchesState = matchesState,
                                competitionsState = competitionsState,
                                nowMillis = nowMillis,
                                onMatchClick = { navController.navigate(ZafariRoutes.matchDetail(it.id, autoPlay = false)) },
                                onWatchLive = { navController.navigate(ZafariRoutes.matchDetail(it.id, autoPlay = true)) },
                                onBrowseSchedule = { navController.navigate(ZafariRoutes.MATCHES) }
                            )
                        }

                        composable(ZafariRoutes.MATCHES) {
                            MatchesScreen(
                                matchesState = matchesState,
                                competitionsState = competitionsState,
                                initialCompetitionId = filterCompIdForMatches,
                                nowMillis = nowMillis,
                                onMatchClick = { navController.navigate(ZafariRoutes.matchDetail(it.id, autoPlay = false)) },
                                onWatchLive = { navController.navigate(ZafariRoutes.matchDetail(it.id, autoPlay = true)) }
                            )
                        }

                        composable(ZafariRoutes.COMPETITIONS) {
                            CompetitionsScreen(
                                competitionsState = competitionsState,
                                matchesState = matchesState,
                                favoritesState = favoritesState,
                                isAdmin = isAdmin,
                                onCompetitionClick = {
                                    filterCompIdForMatches = it.id
                                    navController.navigate(ZafariRoutes.MATCHES)
                                },
                                onToggleFavorite = { comp, fav ->
                                    viewModel.toggleFavorite(FavoriteTargetType.COMPETITION, comp.id, comp.name, fav)
                                },
                                onOpenAdmin = { navController.navigate(ZafariRoutes.ADMIN_GATE) }
                            )
                        }

                        composable(ZafariRoutes.PROFILE) {
                            ProfileScreen(
                                userProfileState = userProfileState,
                                favoritesState = favoritesState,
                                teamsState = teamsState,
                                competitionsState = competitionsState,
                                isAdmin = isAdmin,
                                onUpdateProfile = { name, user, photo, done ->
                                    viewModel.updateProfile(name, user, photo, done)
                                },
                                onUpdateNotifications = { m, l, u ->
                                    viewModel.updateNotificationPrefs(m, l, u)
                                },
                                onOpenAdminGate = { navController.navigate(ZafariRoutes.ADMIN_GATE) },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }

                        composable(ZafariRoutes.SEARCH) {
                            SearchScreen(
                                matchesState = matchesState,
                                teamsState = teamsState,
                                competitionsState = competitionsState,
                                nowMillis = nowMillis,
                                onMatchClick = { navController.navigate(ZafariRoutes.matchDetail(it.id, autoPlay = false)) },
                                onCompetitionClick = {
                                    filterCompIdForMatches = it.id
                                    navController.navigate(ZafariRoutes.MATCHES)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ZafariRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notificationsState = notificationsState,
                                onNotificationClick = { notif ->
                                    if (!notif.matchId.isNullOrBlank()) {
                                        navController.navigate(ZafariRoutes.matchDetail(notif.matchId, autoPlay = false))
                                    } else if (!notif.competitionId.isNullOrBlank()) {
                                        filterCompIdForMatches = notif.competitionId
                                        navController.navigate(ZafariRoutes.MATCHES)
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ZafariRoutes.MATCH_DETAIL,
                            arguments = listOf(
                                navArgument("matchId") { type = NavType.StringType },
                                navArgument("autoPlay") { type = NavType.BoolType; defaultValue = false }
                            )
                        ) { entry ->
                            val matchId = entry.arguments?.getString("matchId").orEmpty()
                            val autoPlay = entry.arguments?.getBoolean("autoPlay") ?: false
                            val match = matches.firstOrNull { it.id == matchId }
                            if (match != null) {
                                val isFav = favorites.any {
                                    it.targetType == FavoriteTargetType.MATCH.name && it.targetId == match.id
                                }
                                MatchDetailScreen(
                                    match = match,
                                    streamState = streamState,
                                    isFavorite = isFav,
                                    nowMillis = nowMillis,
                                    onLoadStream = { viewModel.loadStreamForMatch(match) },
                                    onClearStream = { viewModel.clearStreamState() },
                                    onToggleFavorite = {
                                        viewModel.toggleFavorite(FavoriteTargetType.MATCH, match.id, match.title, isFav)
                                    },
                                    onBack = { navController.popBackStack() },
                                    autoPlayIfLive = autoPlay
                                )
                            } else {
                                navController.popBackStack()
                            }
                        }

                        composable(ZafariRoutes.ADMIN_GATE) {
                            AdminGateScreen(
                                userEmail = firebaseUser.email.orEmpty(),
                                isAdmin = isAdmin,
                                adminVerified = adminVerified,
                                onVerifyRole = { cb -> viewModel.refreshAdminStatus { cb(it) } },
                                onEnterDashboard = { navController.navigate(ZafariRoutes.ADMIN_DASHBOARD) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ZafariRoutes.ADMIN_DASHBOARD) {
                            if (isAdmin) {
                                AdminDashboardScreen(
                                    usersState = allUsersState,
                                    matchesState = matchesState,
                                    competitionsState = competitionsState,
                                    teamsState = teamsState,
                                    settingsState = settingsState,
                                    auditLogsState = auditLogsState,
                                    streamState = streamState,
                                    nowMillis = nowMillis,
                                    onInitSomaliCompetitions = viewModel::initializeSomaliCompetitions,
                                    onSaveCompetition = viewModel::saveCompetition,
                                    onDeleteCompetition = viewModel::deleteCompetition,
                                    onSaveTeam = viewModel::saveTeam,
                                    onDeleteTeam = viewModel::deleteTeam,
                                    onSaveMatch = viewModel::saveMatch,
                                    onLiveControl = viewModel::updateLiveControl,
                                    onDeleteMatch = viewModel::deleteMatch,
                                    onLoadStreamForEdit = { m -> viewModel.loadStreamForMatch(m, forceAdminFetch = true) },
                                    onSaveStream = viewModel::saveMatchStream,
                                    onPublishNotification = { title, body, type, matchId, onDone ->
                                        viewModel.publishNotification(title, body, type, matchId, null, onDone)
                                    },
                                    onUpdateUserStatus = viewModel::updateUserStatus,
                                    onSaveSettings = viewModel::saveAdminSettings,
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }
                    }
                }
            }
        }
    }
}
