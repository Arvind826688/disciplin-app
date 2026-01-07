package com.disciplin.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.*
import androidx.navigation.compose.*
import kotlinx.coroutines.launch

// Import all screens
import com.disciplin.app.ui.home.HomeDashboardScreen
import com.disciplin.app.ui.timer.TimerScreen
import com.disciplin.app.ui.blocking.*
import com.disciplin.app.ui.statistics.*
import com.disciplin.app.ui.settings.*
import com.disciplin.app.ui.multiplayer.*
import com.disciplin.app.ui.permissions.*
import com.disciplin.app.ui.onboarding.*
import com.disciplin.app.ui.sounds.AmbientSoundsScreen
import com.disciplin.app.ui.pomodoro.PomodoroSetupScreen
import com.disciplin.app.ui.youtube.StudyYoutubeModeScreen
import com.disciplin.app.ui.goals.ScreenTimeGoalsScreen
import com.disciplin.app.ui.themes.FocusThemesScreen
import com.disciplin.app.ui.tags.FocusTagsScreen
import com.disciplin.app.ui.explore.ExploreScreen
import com.disciplin.app.ui.leaderboard.LeaderboardScreen
import com.disciplin.app.ui.feedback.SessionCompletionScreen
import com.disciplin.app.ui.location.LocationScheduleScreen
import com.disciplin.app.ui.wifi.WiFiConditionsScreen
import com.disciplin.app.ui.debug.DebugScreen
import com.disciplin.app.ui.dialogs.*
import com.disciplin.app.ui.schedule.ScheduleAddScreen
import com.disciplin.app.ui.schedule.ScheduleEditScreen
import com.disciplin.app.ui.schedule.ScheduledBlocksScreen
import com.disciplin.app.ui.achievements.AchievementsScreen

/**
 * Discipline App - Global Navigation Architecture
 * 
 * Single-Activity + NavHost with:
 * - Bottom Navigation (4 persistent items)
 * - App Bar with overflow menu
 * - Optional Navigation Drawer
 * - Nested graphs for feature modules
 * - Modal stack for dialogs
 * - Deep link support
 */

// ==================== ROUTE DEFINITIONS ====================

object Routes {
    // Root destinations
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val STRICT_MODE_SETUP = "strictmode_setup"
    
    // Main bottom nav destinations
    const val HOME = "home"
    const val TIMER = "timer"
    const val SCHEDULE = "schedule"
    const val INSIGHTS = "insights"
    
    // Timer flow
    const val TIMER_SETUP = "timer/setup"
    const val TIMER_LIVE = "timer/live"
    const val SESSION_COMPLETE = "timer/complete"
    
    // Blocking
    const val APP_SELECTION = "blocking/apps"
    const val APP_LIMITS = "blocking/limits"
    const val IN_APP_BLOCKING = "blocking/sections"
    const val BLOCKING_OVERLAY = "blocking/overlay"
    
    // Scheduling
    const val SCHEDULE_LIST = "schedule/list"
    const val SCHEDULE_ADD = "schedule/add"
    const val SCHEDULE_EDIT = "schedule/edit/{scheduleId}"
    fun scheduleEdit(id: String) = "schedule/edit/$id"
    
    // Insights
    const val INSIGHTS_HOME = "insights/home"
    const val STATISTICS = "insights/stats"
    const val APP_USAGE_DETAIL = "insights/app/{packageName}"
    fun appUsageDetail(packageName: String) = "insights/app/$packageName"
    
    // Multiplayer
    const val MULTIPLAYER = "multiplayer"
    const val ROOM_LIST = "multiplayer/rooms"
    const val ROOM_CREATE = "multiplayer/create"
    const val ROOM_JOIN = "multiplayer/join"
    const val ROOM_LOBBY = "multiplayer/lobby/{roomCode}"
    const val ROOM_LIVE = "multiplayer/live/{roomCode}"
    const val ROOM_SUMMARY = "multiplayer/summary/{roomCode}"
    fun roomLobby(code: String) = "multiplayer/lobby/$code"
    fun roomLive(code: String) = "multiplayer/live/$code"
    fun roomSummary(code: String) = "multiplayer/summary/$code"
    
    // Settings & Account
    const val SETTINGS = "settings"
    const val ACCOUNT = "settings/account"
    const val PRIVACY = "settings/privacy"
    const val DATA_EXPORT = "settings/export"
    const val PERMISSION_HEALTH = "settings/permissions"
    const val OEM_GUIDES = "settings/oem"
    const val HELP = "settings/help"
    
    // Secondary features (Drawer items)
    const val ACHIEVEMENTS = "achievements"
    const val LEADERBOARD = "leaderboard"
    const val EXPLORE = "explore"
    const val POMODORO = "pomodoro"
    const val AMBIENT_SOUNDS = "sounds"
    const val FOCUS_THEMES = "themes"
    const val FOCUS_TAGS = "tags"
    const val STUDY_YOUTUBE = "youtube"
    const val SCREEN_TIME_GOALS = "goals"
    
    // Location & WiFi triggers
    const val LOCATION_TRIGGERS = "triggers/location"
    const val WIFI_TRIGGERS = "triggers/wifi"
    
    // Permissions
    const val PERMISSION_RATIONALE = "permissions/rationale/{type}"
    const val PERMISSION_VERIFY = "permissions/verify/{type}"
    const val PERMISSION_REDUCED = "permissions/reduced"
    const val PERMISSION_LOST = "permissions/lost"
    fun permissionRationale(type: String) = "permissions/rationale/$type"
    fun permissionVerify(type: String) = "permissions/verify/$type"
    
    // Modals / Dialogs
    const val EMERGENCY_BREAK = "modal/emergency"
    const val SESSION_RECOVERY = "modal/recovery"
    const val SCHEDULER_CONFLICT = "modal/conflict"
    const val SESSION_END_CONFIRM = "modal/end_confirm"
    
    // Debug
    const val DEBUG = "debug"
}

// ==================== BOTTOM NAV ITEMS ====================

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : BottomNavItem(
        Routes.HOME,
        "Home",
        Icons.Filled.Home,
        Icons.Outlined.Home
    )
    object Timer : BottomNavItem(
        Routes.TIMER,
        "Focus",
        Icons.Filled.Timer,
        Icons.Outlined.Timer
    )
    object Schedule : BottomNavItem(
        Routes.SCHEDULE,
        "Schedule",
        Icons.Filled.CalendarMonth,
        Icons.Outlined.CalendarMonth
    )
    object Insights : BottomNavItem(
        Routes.INSIGHTS,
        "Insights",
        Icons.Filled.Analytics,
        Icons.Outlined.Analytics
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Timer,
    BottomNavItem.Schedule,
    BottomNavItem.Insights
)

// ==================== DRAWER ITEMS ====================

data class DrawerItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

val drawerItems = listOf(
    DrawerItem(Routes.ACHIEVEMENTS, "Achievements", Icons.Default.EmojiEvents),
    DrawerItem(Routes.LEADERBOARD, "Leaderboard", Icons.Default.Leaderboard),
    DrawerItem(Routes.EXPLORE, "Explore", Icons.Default.Explore),
    DrawerItem(Routes.POMODORO, "Pomodoro", Icons.Default.AvTimer),
    DrawerItem(Routes.AMBIENT_SOUNDS, "Ambient Sounds", Icons.Default.MusicNote),
    DrawerItem(Routes.FOCUS_THEMES, "Themes", Icons.Default.Palette),
    DrawerItem(Routes.STUDY_YOUTUBE, "Study YouTube", Icons.Default.PlayCircle),
    DrawerItem(Routes.SCREEN_TIME_GOALS, "Goals", Icons.Default.Flag)
)

// ==================== DEEP LINKS ====================

object DeepLinks {
    const val BASE_URI = "discipline://"
    
    val startSession = navDeepLink { 
        uriPattern = "${BASE_URI}start"
    }
    val startWithProfile = navDeepLink { 
        uriPattern = "${BASE_URI}start?profile={profile}&duration={duration}"
    }
    val activeSession = navDeepLink { 
        uriPattern = "${BASE_URI}session/active"
    }
    val scheduleAdd = navDeepLink { 
        uriPattern = "${BASE_URI}schedule/add"
    }
    val roomJoin = navDeepLink { 
        uriPattern = "${BASE_URI}room/join?code={code}"
    }
    val insightsDay = navDeepLink { 
        uriPattern = "${BASE_URI}insights/day/{date}"
    }
}

// ==================== MAIN NAV HOST ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisciplineNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.SPLASH
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    // Determine if bottom nav should be visible
    val showBottomNav = remember(currentRoute) {
        currentRoute in listOf(
            Routes.HOME, Routes.TIMER, Routes.TIMER_SETUP,
            Routes.SCHEDULE, Routes.SCHEDULE_LIST,
            Routes.INSIGHTS, Routes.INSIGHTS_HOME
        )
    }
    
    // Determine if app bar should be visible
    val showAppBar = remember(currentRoute) {
        currentRoute !in listOf(
            Routes.SPLASH, Routes.ONBOARDING,
            Routes.TIMER_LIVE, Routes.BLOCKING_OVERLAY
        )
    }
    
    // Screen titles
    val screenTitle = remember(currentRoute) {
        when (currentRoute) {
            Routes.HOME -> "Discipline"
            Routes.TIMER, Routes.TIMER_SETUP -> "Focus"
            Routes.SCHEDULE, Routes.SCHEDULE_LIST -> "Schedule"
            Routes.INSIGHTS, Routes.INSIGHTS_HOME -> "Insights"
            Routes.SETTINGS -> "Settings"
            Routes.MULTIPLAYER, Routes.ROOM_LIST -> "Focus Rooms"
            Routes.ACHIEVEMENTS -> "Achievements"
            Routes.LEADERBOARD -> "Leaderboard"
            else -> "Discipline"
        }
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showBottomNav,
        drawerContent = {
            ModalDrawerSheet {
                DisciplineDrawerContent(
                    navController = navController,
                    currentRoute = currentRoute,
                    onItemClick = {
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (showAppBar) {
                    DisciplineTopBar(
                        title = screenTitle,
                        navController = navController,
                        currentRoute = currentRoute,
                        onMenuClick = {
                            scope.launch { drawerState.open() }
                        }
                    )
                }
            },
            bottomBar = {
                if (showBottomNav) {
                    DisciplineBottomNav(
                        navController = navController,
                        currentRoute = currentRoute
                    )
                }
            },
            floatingActionButton = {
                if (currentRoute in listOf(Routes.HOME, Routes.TIMER, Routes.TIMER_SETUP)) {
                    FloatingActionButton(
                        onClick = { 
                            navController.navigate(Routes.TIMER_SETUP) {
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(Icons.Default.PlayArrow, "Quick Start Focus")
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(paddingValues),
                enterTransition = { fadeIn(tween(150)) + slideInHorizontally { it / 4 } },
                exitTransition = { fadeOut(tween(150)) },
                popEnterTransition = { fadeIn(tween(150)) },
                popExitTransition = { fadeOut(tween(150)) + slideOutHorizontally { it / 4 } }
            ) {
                // Onboarding graph
                onboardingGraph(navController)
                
                // Main destinations
                mainGraph(navController)
                
                // Timer flow graph
                timerGraph(navController)
                
                // Blocking graph
                blockingGraph(navController)
                
                // Schedule graph
                scheduleGraph(navController)
                
                // Insights graph
                insightsGraph(navController)
                
                // Multiplayer graph
                multiplayerGraph(navController)
                
                // Settings graph
                settingsGraph(navController)
                
                // Secondary features (drawer)
                secondaryFeaturesGraph(navController)
                
                // Trigger configuration
                triggersGraph(navController)
                
                // Permission screens
                permissionsGraph(navController)
                
                // Modal dialogs
                modalsGraph(navController)
                
                // Debug
                composable(Routes.DEBUG) {
                    DebugScreen(onNavigateBack = { navController.popBackStack() })
                }
            }
        }
    }
}

// ==================== TOP APP BAR ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisciplineTopBar(
    title: String,
    navController: NavController,
    currentRoute: String?,
    onMenuClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    
    val showBackButton = currentRoute !in listOf(
        Routes.HOME, Routes.TIMER, Routes.TIMER_SETUP,
        Routes.SCHEDULE, Routes.SCHEDULE_LIST,
        Routes.INSIGHTS, Routes.INSIGHTS_HOME
    )
    
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, "Back")
                }
            } else {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Default.Menu, "Menu")
                }
            }
        },
        actions = {
            // Multiplayer button
            IconButton(onClick = { navController.navigate(Routes.MULTIPLAYER) }) {
                Icon(Icons.Default.Groups, "Focus Rooms")
            }
            
            // Overflow menu
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, "More")
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Account") },
                        onClick = {
                            showMenu = false
                            navController.navigate(Routes.ACCOUNT)
                        },
                        leadingIcon = { Icon(Icons.Default.AccountCircle, null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        onClick = {
                            showMenu = false
                            navController.navigate(Routes.SETTINGS)
                        },
                        leadingIcon = { Icon(Icons.Default.Settings, null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Help") },
                        onClick = {
                            showMenu = false
                            navController.navigate(Routes.HELP)
                        },
                        leadingIcon = { Icon(Icons.Default.Help, null) }
                    )
                    Divider()
                    DropdownMenuItem(
                        text = { Text("Debug") },
                        onClick = {
                            showMenu = false
                            navController.navigate(Routes.DEBUG)
                        },
                        leadingIcon = { Icon(Icons.Default.BugReport, null) }
                    )
                }
            }
        }
    )
}

// ==================== BOTTOM NAVIGATION BAR ====================

@Composable
fun DisciplineBottomNav(
    navController: NavController,
    currentRoute: String?
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val selected = currentRoute?.startsWith(item.route) == true ||
                (item.route == Routes.TIMER && currentRoute == Routes.TIMER_SETUP) ||
                (item.route == Routes.SCHEDULE && currentRoute == Routes.SCHEDULE_LIST) ||
                (item.route == Routes.INSIGHTS && currentRoute == Routes.INSIGHTS_HOME)
            
            NavigationBarItem(
                selected = selected,
                onClick = {
                    val targetRoute = when (item.route) {
                        Routes.TIMER -> Routes.TIMER_SETUP
                        Routes.SCHEDULE -> Routes.SCHEDULE_LIST
                        Routes.INSIGHTS -> Routes.INSIGHTS_HOME
                        else -> item.route
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(Routes.HOME) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title
                    )
                },
                label = { Text(item.title) }
            )
        }
    }
}

// ==================== NAVIGATION DRAWER ====================

@Composable
fun DisciplineDrawerContent(
    navController: NavController,
    currentRoute: String?,
    onItemClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(16.dp)
    ) {
        // Header
        Text(
            "Discipline",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        
        Divider()
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Drawer items
        drawerItems.forEach { item ->
            val selected = currentRoute == item.route
            
            NavigationDrawerItem(
                label = { Text(item.title) },
                icon = { Icon(item.icon, null) },
                selected = selected,
                onClick = {
                    onItemClick()
                    navController.navigate(item.route) {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                }
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Quick actions
        Divider()
        
        NavigationDrawerItem(
            label = { Text("Location Triggers") },
            icon = { Icon(Icons.Default.LocationOn, null) },
            selected = currentRoute == Routes.LOCATION_TRIGGERS,
            onClick = {
                onItemClick()
                navController.navigate(Routes.LOCATION_TRIGGERS)
            }
        )
        
        NavigationDrawerItem(
            label = { Text("WiFi Triggers") },
            icon = { Icon(Icons.Default.Wifi, null) },
            selected = currentRoute == Routes.WIFI_TRIGGERS,
            onClick = {
                onItemClick()
                navController.navigate(Routes.WIFI_TRIGGERS)
            }
        )
    }
}

// ==================== NAVIGATION GRAPHS ====================

fun NavGraphBuilder.onboardingGraph(navController: NavController) {
    composable(Routes.SPLASH) {
        SplashScreen(
            onComplete = { 
                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        )
    }
    
    composable(Routes.ONBOARDING) {
        OnboardingScreen(
            onComplete = { 
                navController.navigate(Routes.permissionRationale("usage")) {
                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                }
            }
        )
    }
    
    composable(Routes.STRICT_MODE_SETUP) {
        StrictModeSetupScreen(
            onComplete = {
                navController.navigate(Routes.HOME) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}

fun NavGraphBuilder.mainGraph(navController: NavController) {
    composable(
        Routes.HOME,
        deepLinks = listOf(DeepLinks.startSession)
    ) {
        HomeDashboardScreen(
            onStartFocus = { navController.navigate(Routes.TIMER_SETUP) },
            onQuickBlock = { navController.navigate(Routes.APP_SELECTION) },
            onSchedule = { navController.navigate(Routes.SCHEDULE_LIST) },
            onViewStats = { navController.navigate(Routes.INSIGHTS_HOME) },
            onSettings = { navController.navigate(Routes.SETTINGS) }
        )
    }
}

fun NavGraphBuilder.timerGraph(navController: NavController) {
    composable(
        Routes.TIMER_SETUP,
        deepLinks = listOf(DeepLinks.startWithProfile)
    ) { backStackEntry ->
        val profile = backStackEntry.arguments?.getString("profile")
        val duration = backStackEntry.arguments?.getString("duration")?.toIntOrNull()
        
        TimerScreen(
            preselectedProfile = profile,
            preselectedDuration = duration,
            onStartSession = { navController.navigate(Routes.TIMER_LIVE) },
            onScheduleSession = { navController.navigate(Routes.SCHEDULE_ADD) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(
        Routes.TIMER_LIVE,
        deepLinks = listOf(DeepLinks.activeSession)
    ) {
        // Live session is typically handled by TimerScreen in active state
        // or the BlockingOverlay when switching apps
        TimerScreen(
            isLive = true,
            onSessionComplete = { 
                navController.navigate(Routes.SESSION_COMPLETE) {
                    popUpTo(Routes.HOME)
                }
            },
            onEmergencyBreak = { navController.navigate(Routes.EMERGENCY_BREAK) },
            onNavigateBack = { navController.navigate(Routes.SESSION_END_CONFIRM) }
        )
    }
    
    composable(Routes.SESSION_COMPLETE) {
        SessionCompletionScreen(
            onComplete = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.HOME) { inclusive = true }
                }
            },
            onShare = { /* Share logic */ }
        )
    }
}

fun NavGraphBuilder.blockingGraph(navController: NavController) {
    composable(Routes.APP_SELECTION) {
        AppSelectionScreen(
            onNavigateBack = { navController.popBackStack() },
            onSaveProfile = { _, _ -> navController.popBackStack() }
        )
    }
    
    composable(Routes.APP_LIMITS) {
        AppLimitsScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToAppSelection = { navController.navigate(Routes.APP_SELECTION) }
        )
    }
    
    composable(Routes.IN_APP_BLOCKING) {
        InAppBlockingScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

fun NavGraphBuilder.scheduleGraph(navController: NavController) {
    composable(Routes.SCHEDULE_LIST) {
        ScheduledBlocksScreen(
            onAddBlock = { navController.navigate(Routes.SCHEDULE_ADD) },
            onEditBlock = { id -> navController.navigate(Routes.scheduleEdit(id)) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(
        Routes.SCHEDULE_ADD,
        deepLinks = listOf(DeepLinks.scheduleAdd)
    ) {
        ScheduleAddScreen(
            onSave = { navController.popBackStack() },
            onCancel = { navController.popBackStack() },
            onConflict = { navController.navigate(Routes.SCHEDULER_CONFLICT) }
        )
    }
    
    composable(
        Routes.SCHEDULE_EDIT,
        arguments = listOf(navArgument("scheduleId") { type = NavType.StringType })
    ) { backStackEntry ->
        val scheduleId = backStackEntry.arguments?.getString("scheduleId") ?: ""
        ScheduleEditScreen(
            scheduleId = scheduleId,
            onSave = { navController.popBackStack() },
            onDelete = { navController.popBackStack() },
            onCancel = { navController.popBackStack() }
        )
    }
}

fun NavGraphBuilder.insightsGraph(navController: NavController) {
    composable(Routes.INSIGHTS_HOME) {
        ScreenTimeInsightsScreen(
            onNavigateToStats = { navController.navigate(Routes.STATISTICS) },
            onNavigateToAppDetail = { pkg -> navController.navigate(Routes.appUsageDetail(pkg)) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.STATISTICS) {
        StatisticsScreen(
            onNavigateToAppDetail = { pkg -> navController.navigate(Routes.appUsageDetail(pkg)) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(
        Routes.APP_USAGE_DETAIL,
        arguments = listOf(navArgument("packageName") { type = NavType.StringType })
    ) { backStackEntry ->
        val packageName = backStackEntry.arguments?.getString("packageName") ?: ""
        AppUsageDetailScreen(
            packageName = packageName,
            appName = packageName.substringAfterLast("."),
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

fun NavGraphBuilder.multiplayerGraph(navController: NavController) {
    composable(Routes.ROOM_LIST) {
        MultiplayerScreen(
            onCreateRoom = { navController.navigate(Routes.ROOM_CREATE) },
            onJoinRoom = { navController.navigate(Routes.ROOM_JOIN) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    // Alias for multiplayer entry
    composable(Routes.MULTIPLAYER) {
        MultiplayerScreen(
            onCreateRoom = { navController.navigate(Routes.ROOM_CREATE) },
            onJoinRoom = { navController.navigate(Routes.ROOM_JOIN) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.ROOM_CREATE) {
        RoomCreateScreen(
            onRoomCreated = { code -> navController.navigate(Routes.roomLobby(code)) },
            onCancel = { navController.popBackStack() }
        )
    }
    
    composable(
        Routes.ROOM_JOIN,
        deepLinks = listOf(DeepLinks.roomJoin)
    ) { backStackEntry ->
        val code = backStackEntry.arguments?.getString("code")
        RoomJoinScreen(
            prefilledCode = code,
            onJoined = { roomCode -> navController.navigate(Routes.roomLobby(roomCode)) },
            onCancel = { navController.popBackStack() }
        )
    }
    
    composable(
        Routes.ROOM_LOBBY,
        arguments = listOf(navArgument("roomCode") { type = NavType.StringType })
    ) { backStackEntry ->
        val roomCode = backStackEntry.arguments?.getString("roomCode") ?: ""
        RoomLobbyScreen(
            roomCode = roomCode,
            onStartSession = { navController.navigate(Routes.roomLive(roomCode)) },
            onLeaveRoom = { navController.popBackStack() },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(
        Routes.ROOM_LIVE,
        arguments = listOf(navArgument("roomCode") { type = NavType.StringType })
    ) { backStackEntry ->
        val roomCode = backStackEntry.arguments?.getString("roomCode") ?: ""
        RoomLiveScreen(
            roomCode = roomCode,
            onSessionEnd = { navController.navigate(Routes.roomSummary(roomCode)) },
            onEmergencyExit = { navController.popBackStack() }
        )
    }
    
    composable(
        Routes.ROOM_SUMMARY,
        arguments = listOf(navArgument("roomCode") { type = NavType.StringType })
    ) { backStackEntry ->
        val roomCode = backStackEntry.arguments?.getString("roomCode") ?: ""
        RoomSummaryScreen(
            roomCode = roomCode,
            onDone = { 
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.HOME) { inclusive = true }
                }
            }
        )
    }
}

fun NavGraphBuilder.settingsGraph(navController: NavController) {
    composable(Routes.SETTINGS) {
        SettingsScreen(
            onNavigateToAccount = { navController.navigate(Routes.ACCOUNT) },
            onNavigateToPrivacy = { navController.navigate(Routes.PRIVACY) },
            onNavigateToPermissions = { navController.navigate(Routes.PERMISSION_HEALTH) },
            onNavigateToOemGuides = { navController.navigate(Routes.OEM_GUIDES) },
            onNavigateToAppSelection = { navController.navigate(Routes.APP_SELECTION) },
            onNavigateToAppLimits = { navController.navigate(Routes.APP_LIMITS) },
            onNavigateToInAppBlocking = { navController.navigate(Routes.IN_APP_BLOCKING) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.ACCOUNT) {
        AccountScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.PRIVACY) {
        PrivacyScreen(
            onNavigateToExport = { navController.navigate(Routes.DATA_EXPORT) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.DATA_EXPORT) {
        DataExportScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.PERMISSION_HEALTH) {
        PermissionHealthScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.OEM_GUIDES) {
        OEMGuidesScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.HELP) {
        HelpScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

fun NavGraphBuilder.secondaryFeaturesGraph(navController: NavController) {
    composable(Routes.ACHIEVEMENTS) {
        AchievementsScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.LEADERBOARD) {
        LeaderboardScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.EXPLORE) {
        ExploreScreen(
            onNavigateToFeature = { route -> navController.navigate(route) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.POMODORO) {
        PomodoroSetupScreen(
            onStartPomodoro = { navController.navigate(Routes.TIMER_LIVE) },
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.AMBIENT_SOUNDS) {
        AmbientSoundsScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.FOCUS_THEMES) {
        FocusThemesScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.FOCUS_TAGS) {
        FocusTagsScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.STUDY_YOUTUBE) {
        StudyYoutubeModeScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.SCREEN_TIME_GOALS) {
        ScreenTimeGoalsScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

fun NavGraphBuilder.triggersGraph(navController: NavController) {
    composable(Routes.LOCATION_TRIGGERS) {
        LocationScheduleScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(Routes.WIFI_TRIGGERS) {
        WiFiConditionsScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

fun NavGraphBuilder.permissionsGraph(navController: NavController) {
    composable(
        Routes.PERMISSION_RATIONALE,
        arguments = listOf(navArgument("type") { type = NavType.StringType })
    ) { backStackEntry ->
        val typeString = backStackEntry.arguments?.getString("type") ?: "usage"
        val type = when (typeString) {
            "usage" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.USAGE_STATS
            "accessibility" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.ACCESSIBILITY
            "overlay" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.OVERLAY
            "notification" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.NOTIFICATION_LISTENER
            "battery" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.BATTERY_OPTIMIZATION
            else -> com.disciplin.app.data.PermissionHealthManager.PermissionType.USAGE_STATS
        }
        
        PermissionRationaleScreen(
            permissionType = type,
            onGrantClick = {
                // Open system settings, then verify
                navController.navigate(Routes.permissionVerify(typeString))
            },
            onSkipClick = {
                // Go to next permission or reduced functionality
                val nextType = getNextPermissionType(typeString)
                if (nextType != null) {
                    navController.navigate(Routes.permissionRationale(nextType))
                } else {
                    navController.navigate(Routes.PERMISSION_REDUCED)
                }
            }
        )
    }
    
    composable(
        Routes.PERMISSION_VERIFY,
        arguments = listOf(navArgument("type") { type = NavType.StringType })
    ) { backStackEntry ->
        val typeString = backStackEntry.arguments?.getString("type") ?: "usage"
        val type = when (typeString) {
            "usage" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.USAGE_STATS
            "accessibility" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.ACCESSIBILITY
            "overlay" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.OVERLAY
            "notification" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.NOTIFICATION_LISTENER
            "battery" -> com.disciplin.app.data.PermissionHealthManager.PermissionType.BATTERY_OPTIMIZATION
            else -> com.disciplin.app.data.PermissionHealthManager.PermissionType.USAGE_STATS
        }
        
        PermissionVerificationScreen(
            permissionType = type,
            isGranted = true, // Check actual permission
            onContinue = {
                val nextType = getNextPermissionType(typeString)
                if (nextType != null) {
                    navController.navigate(Routes.permissionRationale(nextType)) {
                        popUpTo(Routes.ONBOARDING)
                    }
                } else {
                    navController.navigate(Routes.STRICT_MODE_SETUP) {
                        popUpTo(Routes.ONBOARDING)
                    }
                }
            },
            onRetry = {
                navController.popBackStack()
            }
        )
    }
    
    composable(Routes.PERMISSION_REDUCED) {
        ReducedFunctionalityScreen(
            deniedPermissions = emptyList(), // Get from state
            onContinue = {
                navController.navigate(Routes.HOME) {
                    popUpTo(0) { inclusive = true }
                }
            },
            onGrantAll = {
                navController.navigate(Routes.permissionRationale("usage")) {
                    popUpTo(Routes.ONBOARDING)
                }
            }
        )
    }
    
    composable(Routes.PERMISSION_LOST) {
        PermissionLostScreen(
            onFix = {
                navController.navigate(Routes.PERMISSION_HEALTH)
            },
            onContinue = {
                navController.popBackStack()
            }
        )
    }
}

fun NavGraphBuilder.modalsGraph(navController: NavController) {
    dialog(Routes.EMERGENCY_BREAK) {
        EmergencyBreakDialog(
            onConfirm = { navController.popBackStack() },
            onDismiss = { navController.popBackStack() }
        )
    }
    
    dialog(Routes.SESSION_RECOVERY) {
        SessionRecoveryDialog(
            onResume = { 
                navController.navigate(Routes.TIMER_LIVE) {
                    popUpTo(Routes.HOME)
                }
            },
            onDiscard = { 
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.HOME) { inclusive = true }
                }
            }
        )
    }
    
    dialog(Routes.SCHEDULER_CONFLICT) {
        SchedulerConflictDialog(
            existingBlockName = "Work Focus",
            existingBlockTime = "9:00 AM - 12:00 PM",
            newBlockName = "Study Session",
            newBlockTime = "10:00 AM - 11:00 AM",
            onReplace = { navController.popBackStack() },
            onMerge = { navController.popBackStack() },
            onCancel = { navController.popBackStack() }
        )
    }
    
    dialog(Routes.SESSION_END_CONFIRM) {
        SessionEndConfirmDialog(
            remainingTime = "25:00",
            isStrictMode = false,
            onConfirm = {
                navController.navigate(Routes.SESSION_COMPLETE) {
                    popUpTo(Routes.HOME)
                }
            },
            onDismiss = { navController.popBackStack() }
        )
    }
}

// Helper function
private fun getNextPermissionType(current: String): String? {
    val order = listOf("usage", "overlay", "notification", "accessibility", "battery")
    val currentIndex = order.indexOf(current)
    return if (currentIndex < order.size - 1) order[currentIndex + 1] else null
}




