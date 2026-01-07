# Disciplin App - File Structure

> **Last Updated:** December 28, 2025

---

## 📁 Root Directory

```
disciplin-app/
├── 📄 README.md                    # Main documentation
├── 📄 FEATURES.md                  # Complete feature list (100+)
├── 📄 PROJECT_STATUS.md            # Build status & progress
├── 📄 PROJECT_STRUCTURE.md         # Code architecture
├── 📄 FILE_STRUCTURE.md            # This file
├── 📄 RESOURCES_REQUIRED.md        # Backend requirements
├── 📄 LICENSE                      # MIT License
├── 📄 .gitignore                   # Git ignore rules
├── 📄 .editorconfig               # Editor configuration
│
├── 📁 mobile/                      # Android app module
├── 📁 backend/                     # Backend server (future)
├── 📁 docs/                        # Additional documentation
├── 📁 assets/                      # Design assets
├── 📁 scripts/                     # Build scripts
└── 📁 .github/                     # GitHub workflows
```

---

## 📱 Mobile App Structure

```
mobile/app/src/main/java/com/disciplin/app/
│
├── 📄 DisciplineApp.kt              # Application class
├── 📄 MainActivity.kt               # Main entry point
│
├── 📁 data/                         # Data Layer (31 managers)
│   ├── 📄 AccessibilityManager.kt       # Accessibility service control
│   ├── 📄 AccountManager.kt             # User authentication & sync
│   ├── 📄 AchievementManager.kt         # Badge & achievement system
│   ├── 📄 AmbientSoundManager.kt        # Focus ambient sounds
│   ├── 📄 AppLimitsManager.kt           # Daily app usage limits
│   ├── 📄 BlockProfilesManager.kt       # Block profile presets
│   ├── 📄 CrashRecoveryManager.kt       # Session crash recovery
│   ├── 📄 DataManagers.kt               # Shared data utilities
│   ├── 📄 DisciplineCoachManager.kt     # AI coaching suggestions
│   ├── 📄 DisciplineScoreManager.kt     # Gamification scoring
│   ├── 📄 EmergencyBreakManager.kt      # Emergency exit handling
│   ├── 📄 EscalationRulesManager.kt     # Progressive blocking rules
│   ├── 📄 FocusNudgeManager.kt          # Smart reminders
│   ├── 📄 FocusTagsManager.kt           # Session tagging
│   ├── 📄 FocusThemesManager.kt         # Visual themes
│   ├── 📄 InAppSectionBlocker.kt        # Shorts/Reels blocking
│   ├── 📄 LeaderboardManager.kt         # Social leaderboards
│   ├── 📄 LiveRoomManager.kt            # Multiplayer focus rooms
│   ├── 📄 LocationScheduleManager.kt    # Geofence triggers
│   ├── 📄 NotificationFilterManager.kt  # Notification control
│   ├── 📄 OemCompatibilityManager.kt    # OEM-specific fixes
│   ├── 📄 PermissionHealthManager.kt    # Permission monitoring
│   ├── 📄 PomodoroManager.kt            # Pomodoro presets
│   ├── 📄 RegaBuddyManager.kt           # Motivational buddy
│   ├── 📄 ScreenTimeGoalsManager.kt     # Usage goals
│   ├── 📄 ScreenTimeTracker.kt          # Usage tracking
│   ├── 📄 SessionAutomationManager.kt   # Auto-start triggers
│   ├── 📄 SessionFeedbackManager.kt     # Post-session feedback
│   ├── 📄 StrictModeManager.kt          # Strictness + PIN
│   ├── 📄 StudyYoutubeModeManager.kt    # Educational YouTube mode
│   └── 📄 WiFiConditionManager.kt       # WiFi-based triggers
│
├── 📁 di/                           # Dependency Injection
│   └── 📄 AppModule.kt                  # DI module definitions
│
├── 📁 notification/                 # Notification Handlers
│   └── 📄 NotificationHelper.kt         # Notification utilities
│
├── 📁 receiver/                     # Broadcast Receivers
│   ├── 📄 BootReceiver.kt               # Handle device boot
│   ├── 📄 AlarmReceiver.kt              # Handle scheduled alarms
│   └── 📄 ScreenReceiver.kt             # Handle screen on/off
│
├── 📁 service/                      # Background Services
│   ├── 📄 BlockingService.kt            # App blocking overlay
│   ├── 📄 AccessibilityService.kt       # In-app detection
│   └── 📄 NotificationListenerService.kt # Notification filtering
│
├── 📁 tile/                         # Quick Settings Tiles
│   └── 📄 DisciplineTileService.kt      # Focus tile service
│
├── 📁 widget/                       # Home Screen Widgets
│   └── 📄 DisciplineWidgetProvider.kt   # Timer widget
│
├── 📁 worker/                       # WorkManager Workers
│   └── 📄 SyncWorker.kt                 # Background sync
│
├── 📁 util/                         # Utilities
│   ├── 📄 Extensions.kt                 # Kotlin extensions
│   └── 📄 Constants.kt                  # App constants
│
└── 📁 ui/                           # UI Layer (31 categories)
    │
    ├── 📁 achievements/             # Achievement Display
    │   └── 📄 AchievementsScreen.kt
    │
    ├── 📁 blocking/                 # App Blocking
    │   ├── 📄 AppSelectionScreen.kt     # Select apps to block
    │   ├── 📄 AppLimitsScreen.kt        # Set daily limits
    │   ├── 📄 InAppBlockingScreen.kt    # In-app section blocking
    │   ├── 📄 BlockingScreens.kt        # Blocking UI components
    │   ├── 📄 BlockingViewModel.kt      # Blocking state
    │   └── 📄 BlockingOverlay.kt        # Overlay UI
    │
    ├── 📁 components/               # Shared Components
    │   ├── 📄 CommonComponents.kt       # Reusable UI elements
    │   └── 📄 AnimatedComponents.kt     # Animated elements
    │
    ├── 📁 debug/                    # Developer Tools
    │   └── 📄 DebugScreen.kt            # Debug utilities
    │
    ├── 📁 dialogs/                  # Modal Dialogs
    │   ├── 📄 ConfirmationDialog.kt     # Confirm actions
    │   └── 📄 InputDialog.kt            # User input
    │
    ├── 📁 emergency/                # Emergency Break
    │   └── 📄 EmergencyBreakDialog.kt   # Emergency exit dialog
    │
    ├── 📁 explore/                  # Discover Features
    │   └── 📄 ExploreScreen.kt          # Feature discovery
    │
    ├── 📁 failsafe/                 # Failsafe Mechanisms
    │   ├── 📄 SessionRecoveryDialog.kt  # Recover crashed session
    │   └── 📄 PermissionLostScreen.kt   # Handle lost permissions
    │
    ├── 📁 feedback/                 # Session Feedback
    │   └── 📄 SessionCompletionScreen.kt # Post-session flow
    │
    ├── 📁 goals/                    # Screen Time Goals
    │   └── 📄 ScreenTimeGoalsScreen.kt  # Goal setting
    │
    ├── 📁 home/                     # Main Dashboard
    │   ├── 📄 HomeDashboardScreen.kt    # Home screen
    │   └── 📄 HomeViewModel.kt          # Dashboard state
    │
    ├── 📁 insights/                 # Analytics
    │   ├── 📄 ScreenTimeInsightsScreen.kt # Usage insights
    │   └── 📄 InsightsViewModel.kt      # Analytics state
    │
    ├── 📁 leaderboard/              # Social Rankings
    │   └── 📄 LeaderboardScreen.kt      # Leaderboard UI
    │
    ├── 📁 limits/                   # App Limits
    │   └── 📄 LimitsScreen.kt           # Limit configuration
    │
    ├── 📁 location/                 # Location Triggers
    │   └── 📄 LocationScheduleScreen.kt # Geofence setup
    │
    ├── 📁 multiplayer/              # Focus Rooms
    │   ├── 📄 FocusRoomsScreen.kt       # Room list
    │   ├── 📄 CreateRoomScreen.kt       # Create new room
    │   ├── 📄 JoinRoomScreen.kt         # Join existing room
    │   ├── 📄 RoomLobbyScreen.kt        # Room waiting area
    │   └── 📄 MultiplayerViewModel.kt   # Room state
    │
    ├── 📁 navigation/               # App Navigation
    │   └── 📄 AppNavigation.kt          # Navigation graph (30+ routes)
    │
    ├── 📁 onboarding/               # First-Time Setup
    │   ├── 📄 OnboardingScreens.kt      # Onboarding flow
    │   └── 📄 PermissionSetupScreen.kt  # Permission setup
    │
    ├── 📁 permissions/              # Permission Handling
    │   ├── 📄 PermissionScreens.kt      # Permission UI
    │   ├── 📄 PermissionDisclosure.kt   # Permission explanations
    │   └── 📄 PermissionRequestScreen.kt # Request flow
    │
    ├── 📁 pomodoro/                 # Pomodoro Timer
    │   └── 📄 PomodoroSetupScreen.kt    # Pomodoro configuration
    │
    ├── 📁 schedule/                 # Scheduled Blocks
    │   ├── 📄 ScheduledBlocksScreen.kt  # Block schedules
    │   └── 📄 ScheduleEditScreen.kt     # Edit schedules
    │
    ├── 📁 settings/                 # App Settings
    │   ├── 📄 SettingsScreen.kt         # Main settings
    │   ├── 📄 SettingsScreens.kt        # Settings sections
    │   ├── 📄 SettingsViewModel.kt      # Settings state
    │   ├── 📄 OEMGuidesScreen.kt        # OEM compatibility guides
    │   └── 📄 CloudSyncScreen.kt        # Cloud sync settings
    │
    ├── 📁 sounds/                   # Ambient Sounds
    │   └── 📄 AmbientSoundsScreen.kt    # Sound selection
    │
    ├── 📁 splash/                   # Splash Screen
    │   └── 📄 SplashScreen.kt           # App launch screen
    │
    ├── 📁 statistics/               # Usage Statistics
    │   ├── 📄 StatisticsScreen.kt       # Stats overview
    │   ├── 📄 DailyStatsScreen.kt       # Daily breakdown
    │   ├── 📄 WeeklyStatsScreen.kt      # Weekly overview
    │   └── 📄 AppUsageDetailScreen.kt   # Per-app details
    │
    ├── 📁 tags/                     # Focus Tags
    │   └── 📄 FocusTagsScreen.kt        # Tag management
    │
    ├── 📁 theme/                    # Theme System
    │   ├── 📄 Theme.kt                  # Material 3 theme
    │   └── 📄 Color.kt                  # Color definitions
    │
    ├── 📁 themes/                   # Theme Selection
    │   └── 📄 FocusThemesScreen.kt      # Theme picker
    │
    ├── 📁 timer/                    # Focus Timer
    │   ├── 📄 TimerScreen.kt            # Main timer UI
    │   ├── 📄 TimerViewModel.kt         # Timer state
    │   └── 📄 ThemedTimerDisplay.kt     # Themed timer visuals
    │
    ├── 📁 wifi/                     # WiFi Triggers
    │   └── 📄 WiFiConditionsScreen.kt   # WiFi-based automation
    │
    └── 📁 youtube/                  # YouTube Controls
        └── 📄 StudyYoutubeScreen.kt     # Study mode settings
```

---

## 📊 Summary

| Category | Count |
|----------|-------|
| Data Managers | 31 |
| UI Screen Directories | 31 |
| Background Services | 3 |
| Broadcast Receivers | 3 |
| Navigation Routes | 30+ |
| Total Kotlin Files | ~80 |

---

*Generated: December 28, 2025*