# Discipline App - Project Structure

> **Auto-generated on 2025-12-26 09:37:53**

---

## 📊 Project Statistics

| Metric | Count |
|--------|-------|
| Total Directories | 97 |
| Total Files | 173 |
| Data Managers | 29 |
| UI Screens | 45 |
| Services | 3 |
| Receivers | 3 |
| Widgets | 1 |
| Quick Tiles | 1 |

---

## ✅ Feature Implementation Status

| Status | Count | Description |
|--------|-------|-------------|
| ✅ Implemented | 95 | Features with complete code |
| ⚠️ Needs Backend | 4 | Server sync, API, push notifications |
| **Coverage** | **96%** | Total feature parity |

---

## 📂 Data Managers (29)

| Manager | Features |
|---------|----------|
| `AccessibilityManager` | Voice Prompts (TTS), Haptic Feedback, Reduced Motion... |
| `AccountManager` | Sign-in, Cloud Backup, Data Export... |
| `AchievementManager` | 25+ Badges, XP System, Levels... |
| `AmbientSoundManager` | 16 Sounds, 5 Categories, Volume Control... |
| `AppLimitsManager` | Daily Limits, Usage Warnings, Time Tracking |
| `BlockProfilesManager` | Study Profile, Work Profile, Deep Focus... |
| `CrashRecoveryManager` | Session Persistence, Heartbeat Monitor, Auto-Recovery |
| `DataManagers` | Core functionality |
| `DisciplineCoachManager` | 50+ Messages, Contextual Nudges, Streak Motivation |
| `DisciplineScoreManager` | Score Formula, Violation Penalties, Streak Bonuses |
| `EmergencyBreakManager` | Override Request, PIN Verification, Cooldown Penalty... |
| `EscalationRulesManager` | 4 Escalation Levels, Auto-Escalate, Lockout Period |
| `FeedbackManager` | Core functionality |
| `FocusNudgeManager` | Reminder Notifications, Quiet Hours, Daily Limits |
| `FocusTagsManager` | Session Categories, Custom Tags, Tag Stats |
| `FocusThemesManager` | 8 Visual Themes, 5 Timer Styles, AMOLED Mode |
| `LeaderboardManager` | Global Rankings, Weekly Stats, Offline Cache |
| `LiveRoomManager` | Focus Rooms, Participant Avatars, Room Codes... |
| `LocationScheduleManager` | Geofence Triggers, Location Presets, Auto-Start |
| `NotificationFilterManager` | Block App Notifications, Whitelist |
| `OemCompatibilityManager` | 8 OEM Handlers, Setup Guides, Autostart Intents |
| `PermissionHealthManager` | 5 Permission Types, Health Reports, Fix Guidance |
| `PomodoroManager` | 4 Presets, Custom Intervals, Auto-Start Breaks |
| `ScreenTimeGoalsManager` | Weekly Targets, Progress Tracking, Reduction Suggestions |
| `SessionAutomationManager` | Auto-Start Sessions, Loophole-Free Blocking, Inactivity Pause |
| `SessionFeedbackManager` | Post-Session Ratings, Mood Tracking, Notes... |
| `StrictModeManager` | 4 Strictness Levels, PIN Lock, Lockdown Mode |
| `StudyYoutubeModeManager` | Shorts Blocking, Channel Whitelist, Category Filtering |
| `WiFiConditionManager` | Network Triggers, Trusted/Public Modes, Auto-Detect |

---

## 🖥️ UI Screens (45)

| Screen | Description |
|--------|-------------|
| `AchievementsScreen` | Badges and achievements |
| `AmbientSoundsScreen` | Sound selection and mixing |
| `AppLimitsScreen` | Configure daily app limits |
| `AppSelectionScreen` | Select apps to block |
| `AppUsageDetailScreen` | UI component |
| `BlockingOverlay` | Overlay shown for blocked apps |
| `BlockingScreens` | UI component |
| `DataExportScreen` | UI component |
| `DebugScreen` | Developer diagnostics |
| `EmergencyBreakDialog` | Override request UI |
| `ExploreScreen` | Feature discovery |
| `FocusTagsScreen` | Session tag management |
| `FocusThemesScreen` | Visual theme selection |
| `HomeDashboardScreen` | Main dashboard with score, quick actions |
| `InAppBlockingScreen` | Configure in-app section blocking |
| `InsightsScreens` | UI component |
| `LeaderboardScreen` | Global rankings display |
| `LocationScheduleScreen` | Location trigger config |
| `MultiplayerScreen` | Focus rooms and multiplayer |
| `OEMGuidesScreen` | UI component |
| `OnboardingScreen` | First-time setup |
| `OnboardingScreens` | UI component |
| `PermissionLostScreen` | Permission revoked alert |
| `PermissionLostScreen` | Permission revoked alert |
| `PermissionScreens` | UI component |
| `PomodoroSetupScreen` | Pomodoro timer configuration |
| `RoomLobbyScreen` | UI component |
| `RoomScreens` | UI component |
| `ScheduleDialogs` | UI component |
| `ScheduleScreens` | UI component |
| `ScheduledBlocksScreen` | Schedule automatic blocks |
| `ScheduledBlocksScreen` | Schedule automatic blocks |
| `ScreenTimeGoalsScreen` | Weekly reduction targets |
| `ScreenTimeInsightsScreen` | Screen time analysis |
| `ScreenTimeTracker` | UI component |
| `SessionCompletionScreen` | Celebration and feedback |
| `SessionDialogs` | UI component |
| `SessionRecoveryDialog` | Crash recovery prompt |
| `SettingsScreen` | App settings |
| `SettingsScreens` | UI component |
| `SplashScreen` | App launch animation |
| `StatisticsScreen` | Usage statistics |
| `StudyYoutubeModeScreen` | YouTube mode settings |
| `TimerScreen` | Focus timer with controls |
| `WiFiConditionsScreen` | WiFi trigger config |

---

## ⚙️ Services & Components

### Services (3)
- `DisciplineAccessibilityService` - Background service
- `DistractionBlockerService` - Background service
- `TimerService` - Background service

### Receivers (3)
- `BlockedAppReceiver` - Broadcast receiver
- `BootReceiver` - Broadcast receiver
- `ScheduleAlarmReceiver` - Broadcast receiver

### Widgets (1)
- `DisciplineWidgetProvider` - Home screen widget

### Quick Tiles (1)
- `DisciplineTileService` - Quick settings tile

---

## 📱 In-App Blockable Sections (16)

| App | Sections |
|-----|----------|
| YouTube | Shorts, Home Feed, Comments |
| Instagram | Reels, Explore, Stories |
| TikTok | For You, Discover |
| Twitter/X | Timeline, Explore |
| Facebook | News Feed, Reels |
| Snapchat | Discover, Spotlight |
| Reddit | Feed, Popular |

---

## 🎨 Timer Styles (5)

1. **Circular** - Ring progress with gradient glow
2. **Minimal** - Large numbers only
3. **Digital** - Flip-clock style digit cards
4. **Analog** - Clock face with progress hand
5. **Progress Bar** - Horizontal bar with percentage

---

## 🔊 Ambient Sounds (16)

| Category | Sounds |
|----------|--------|
| Nature | Rain, Thunderstorm, Forest, Ocean, River |
| Focus | White Noise, Pink Noise, Brown Noise |
| Music | Lo-Fi, Classical, Piano |
| Urban | Cafe, Library, Office |
| Other | Fireplace, Wind, Birds |

---

## 🏆 Achievements (25+)

| Category | Examples |
|----------|----------|
| Streaks | 7-day, 30-day, 100-day |
| Focus | 1hr, 8hr, 24hr total |
| Blocking | 10, 100, 1000 distractions blocked |
| Milestones | First session, First room, First week |

---

## ⚠️ Backend Required Features

These features have client-side structure but need server infrastructure:

| Feature | Client Code | Backend Needed |
|---------|-------------|----------------|
| Real-time room sync | `LiveRoomManager` | WebSocket server |
| Global leaderboard API | `LeaderboardManager` | Database + REST API |
| Push notifications | `FocusNudgeManager` | Firebase Cloud Messaging |
| Cloud sync | `AccountManager` | Cloud storage backend |

---

## 📁 Directory Tree

```
├── 📋 FILE_STRUCTURE.md
├── 📋 LICENSE
├── 📋 PROJECT_STATUS.md
├── 📋 PROJECT_STRUCTURE.md
├── 📋 README.md
├── 📋 RESOURCES_REQUIRED.md
├── 📂 backend/
│   ├── 📋 README.md
│   ├── 📋 package.json
│   └── 📋 server.js
├── 📋 build.gradle.kts
├── 📋 build_log.txt
├── 📋 detekt-config.yml
├── 📋 discipline.ico
├── 📋 discipline.png
├── 📂 docs/
│   ├── 📋 NAVIGATION.md
│   ├── 📋 Phase_0_Implementation.txt
│   ├── 📋 architecture_plan.md
│   ├── 📋 branching.md
│   ├── 📋 dev-setup.md
│   ├── 📋 feature_plan.md
│   ├── 📋 pr-checklist.md
│   └── 📋 ui_plan.md
├── 📋 generate_project_structure.py
├── 📋 generate_structure.py
├── 📂 gradle/
│   └── 📂 wrapper/
│       ├── 📋 gradle-wrapper.jar
│       └── 📋 gradle-wrapper.properties
├── 📋 gradle.properties
├── 📋 gradlew
├── 📋 gradlew.bat
├── 📋 local.properties
├── 📂 mobile/
│   ├── 📂 app/
│   │   ├── 📋 build.gradle.kts
│   │   ├── 📋 proguard-rules.pro
│   │   └── 📂 src/
│   ├── 📂 core/
│   │   ├── 📋 build.gradle.kts
│   │   └── 📂 src/
│   ├── 📂 native/
│   │   ├── 📋 build.gradle.kts
│   │   └── 📂 src/
│   └── 📂 timer/
│       ├── 📋 build.gradle.kts
│       └── 📂 src/
├── 📂 scripts/
│   └── 📋 verify_phase0.sh
└── 📋 settings.gradle.kts
```

---

## 🚀 Build Commands

```bash
# Build debug APK
cd mobile
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test

# Generate structure
python generate_project_structure.py
```

---

*Generated by `generate_project_structure.py`*
