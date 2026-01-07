# Discipline App - Navigation Architecture

> **Complete Single-Activity Navigation with Jetpack Compose**

---

## 📊 Navigation Summary

| Component | Count |
|-----------|-------|
| Bottom Nav Items | 4 |
| Nested Graphs | 10 |
| Total Routes | 45+ |
| Deep Links | 5 |
| Modal Dialogs | 4 |
| **Total Screens** | **45** |

---

## 🧭 Bottom Navigation (Persistent)

| Tab | Route | Screen | Icon |
|-----|-------|--------|------|
| 🏠 Home | `home` | HomeDashboardScreen | Home |
| ⏱️ Focus | `timer/setup` | TimerScreen | Timer |
| 📅 Schedule | `schedule/list` | ScheduledBlocksScreen | CalendarMonth |
| 📊 Insights | `insights/home` | ScreenTimeInsightsScreen | Analytics |

---

## 🎯 Navigation Flows

### 1️⃣ Onboarding Flow
```mermaid
flowchart TD
  Splash --> Onboarding
  Onboarding --> PermRationale[permissions/rationale/usage]
  PermRationale --> PermVerify[permissions/verify/usage]
  PermVerify --> NextPerm[Next Permission...]
  NextPerm --> StrictModeSetup
  StrictModeSetup --> Home
  PermVerify -->|denied| ReducedFunctionality
  ReducedFunctionality --> Home
```

### 2️⃣ Focus Session Flow
```mermaid
flowchart TB
  Home --> TimerSetup[timer/setup]
  TimerSetup --> Start
  Start --> LiveFocus[timer/live]
  LiveFocus --> BlockOverlay[blocking/overlay]
  LiveFocus --> EmergencyBreak[modal/emergency]
  LiveFocus --> SessionComplete[timer/complete]
  SessionComplete --> Home
```

### 3️⃣ Multiplayer Flow
```mermaid
flowchart TB
  Home --> Multiplayer[multiplayer/rooms]
  Multiplayer --> CreateRoom[multiplayer/create]
  Multiplayer --> JoinRoom[multiplayer/join]
  CreateRoom --> RoomLobby[multiplayer/lobby/{code}]
  JoinRoom --> RoomLobby
  RoomLobby --> RoomLive[multiplayer/live/{code}]
  RoomLive --> RoomSummary[multiplayer/summary/{code}]
  RoomSummary --> Home
```

### 4️⃣ Settings Flow
```mermaid
flowchart TB
  Home --> Settings
  Settings --> Account[settings/account]
  Settings --> Privacy[settings/privacy]
  Privacy --> DataExport[settings/export]
  Settings --> PermissionHealth[settings/permissions]
  Settings --> OEMGuides[settings/oem]
```

---

## 📍 All Routes

### Main Navigation
| Route | Screen | Description |
|-------|--------|-------------|
| `home` | HomeDashboardScreen | Main dashboard |
| `timer/setup` | TimerScreen | Session configuration |
| `timer/live` | TimerScreen (live) | Active session |
| `timer/complete` | SessionCompletionScreen | Post-session feedback |
| `schedule/list` | ScheduledBlocksScreen | Week calendar |
| `schedule/add` | ScheduleAddScreen | Create schedule |
| `insights/home` | ScreenTimeInsightsScreen | Usage overview |
| `insights/stats` | StatisticsScreen | Detailed statistics |
| `insights/app/{pkg}` | AppUsageDetailScreen | Per-app drilldown |

### Multiplayer
| Route | Screen |
|-------|--------|
| `multiplayer/rooms` | MultiplayerScreen |
| `multiplayer/create` | RoomCreateScreen |
| `multiplayer/join` | RoomJoinScreen |
| `multiplayer/lobby/{code}` | RoomLobbyScreen |
| `multiplayer/live/{code}` | RoomLiveScreen |
| `multiplayer/summary/{code}` | RoomSummaryScreen |

### Settings
| Route | Screen |
|-------|--------|
| `settings` | SettingsScreen |
| `settings/account` | AccountScreen |
| `settings/privacy` | PrivacyScreen |
| `settings/export` | DataExportScreen |
| `settings/permissions` | PermissionHealthScreen |
| `settings/oem` | OEMGuidesScreen |
| `settings/help` | HelpScreen |

### Blocking
| Route | Screen |
|-------|--------|
| `blocking/apps` | AppSelectionScreen |
| `blocking/limits` | AppLimitsScreen |
| `blocking/sections` | InAppBlockingScreen |

### Secondary Features (Drawer)
| Route | Screen |
|-------|--------|
| `achievements` | AchievementsScreen |
| `leaderboard` | LeaderboardScreen |
| `explore` | ExploreScreen |
| `pomodoro` | PomodoroSetupScreen |
| `sounds` | AmbientSoundsScreen |
| `themes` | FocusThemesScreen |
| `tags` | FocusTagsScreen |
| `youtube` | StudyYoutubeModeScreen |
| `goals` | ScreenTimeGoalsScreen |

### Triggers
| Route | Screen |
|-------|--------|
| `triggers/location` | LocationScheduleScreen |
| `triggers/wifi` | WiFiConditionsScreen |

### Permissions
| Route | Screen |
|-------|--------|
| `permissions/rationale/{type}` | PermissionRationaleScreen |
| `permissions/verify/{type}` | PermissionVerificationScreen |
| `permissions/reduced` | ReducedFunctionalityScreen |
| `permissions/lost` | PermissionLostScreen |

### Modals
| Route | Dialog |
|-------|--------|
| `modal/emergency` | EmergencyBreakDialog |
| `modal/recovery` | SessionRecoveryDialog |
| `modal/conflict` | SchedulerConflictDialog |
| `modal/end_confirm` | SessionEndConfirmDialog |

---

## 🔗 Deep Links

| URI | Target | Purpose |
|-----|--------|---------|
| `discipline://start` | TimerScreen | Quick start |
| `discipline://start?profile=X&duration=Y` | TimerScreen | Preset start |
| `discipline://session/active` | TimerScreen (live) | Resume |
| `discipline://schedule/add` | ScheduleAddScreen | Add schedule |
| `discipline://room/join?code=X` | RoomJoinScreen | Join room |

---

## 📱 Quick Access

| Surface | Action |
|---------|--------|
| Quick Settings Tile | Opens `timer/setup` or toggles last profile |
| Home Widget | Opens `timer/setup` or `timer/live` if active |
| FAB (Home/Timer) | Opens `timer/setup` with last profile |
| App Bar Menu | Multiplayer, Account, Settings, Help |
| Navigation Drawer | Achievements, Leaderboard, Explore, + features |

---

## ⬅️ Back Stack Behavior

| Context | Behavior |
|---------|----------|
| Live Focus | Shows "End session?" confirmation dialog |
| Onboarding | Confirm dialog to avoid incomplete permission state |
| Settings sub-screens | Normal pop to Settings |
| Modals | Dismiss and return |
| Bottom Nav | Pop to Home, save/restore state |

---

## 🎬 Transitions

| Type | Animation | Duration |
|------|-----------|----------|
| Bottom nav switch | Crossfade | 150ms |
| Session start | Lock animation | 200-300ms |
| Blocking overlay | Fade + scale | 100ms |
| Modal appear | Slide up | 200ms |
| Screen push | Fade + slide | 150ms |

---

## ♿ Accessibility

- ✅ All icons have content descriptions
- ✅ Large tap targets (min 48dp)
- ✅ Keyboard navigation support
- ✅ TalkBack compatible
- ✅ Reduced motion preference respected
- ✅ High contrast theme available

---

## 📂 Key Files

| File | Purpose |
|------|---------|
| `AppNavigation.kt` | Routes, graphs, NavHost, bottom nav, drawer |
| `MainActivity.kt` | Single activity, theme, entry point |
| `OnboardingScreens.kt` | Splash, onboarding, strict mode setup |
| `PermissionScreens.kt` | Rationale, verification, reduced, health |
| `RoomScreens.kt` | Create, join, lobby, live, summary |
| `SettingsScreens.kt` | Settings hub, account, privacy, help |
| `ScheduleScreens.kt` | Add/edit scheduled blocks |
| `SessionDialogs.kt` | Emergency, recovery dialogs |
| `ScheduleDialogs.kt` | Conflict, auto-start dialogs |

---

## ✅ Implementation Status

- [x] Bottom Navigation (4 items)
- [x] App Bar with overflow menu
- [x] Navigation Drawer
- [x] 10 Nested navigation graphs
- [x] 45+ screen composables
- [x] Deep link support
- [x] Modal dialogs
- [x] Onboarding flow
- [x] Permission flow
- [x] Multiplayer flow
- [x] Settings flow
- [x] Session flow
- [x] MainActivity with theme
