# Disciplin App - Systems Architecture Plan

**Goal:** Build a scalable, maintainable, and high-performance Android application supporting complex features like App Blocking and Native Timer logic.

## 1. High-Level Architecture
The app follows **Modern Android Architecture (MAD)** principles:
- **UI Layer:** Jetpack Compose (Declarative UI).
- **Domain Layer:** Pure Kotlin Use Cases (Business Logic).
- **Data Layer:** Repositories for abstracting Room types, DataStore, and Native calls.

```mermaid
graph TD
    UI[UI Layer (Compose)] --> VM[ViewModels]
    VM --> UC[Use Cases]
    UC --> Repo[Repositories]
    Repo --> Local[Room DB / DataStore]
    Repo --> Remote[Retrofit / Firebase]
    Repo --> Native[JNI / C++]
    Repo --> Sys[System Services (Accessibility)]
```

## 2. Module Structure
Monorepo with clear separation of concerns.

| Module | namespace | Purpose | Dependencies |
| :--- | :--- | :--- | :--- |
| `:mobile:app` | `com.disciplin.app` | UI, DI Integration, Application Entry. | `:core`, `:timer`, `:native` |
| `:mobile:core` | `com.disciplin.core` | Domain Models, Database, Shared Util. | None |
| `:mobile:timer` | `com.disciplin.timer` | Timer State Machine (Pure Logic). | None |
| `:mobile:native` | `com.disciplin.nativelib` | High-perf C++ logic. | NDK |

## 3. Key Technical Implementations

### 3.1 App Blocking & Accessibility
- **Service:** `DistractionBlockingService` extends `AccessibilityService`.
- **Detection:**
    - Monitor `AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED`.
    - Check package name against user's Block List.
    - **Performance:** Cache block list in memory to avoid DB hits on every event.
- **Shorts/Reels Detection:**
    - Scan UI node hierarchy for specific IDs (e.g., `com.instagram.android:id/reel_viewer`).
    - Action: Simulate 'Back' press automatically.
- **Privacy Engine:**
    - Logic runs entirely in-process. No accessibility events are logged to disk or network.

### 3.2 System Reliability & OEM Handling
- **Permission Health Check:**
    - Background Worker (`PermissionCheckWorker`) runs periodically.
    - If permissions revoked: Updates `DataStore`. Next UI launch prompts user.
- **Battery Optimization:**
    - Intent helper to guide users to "Don't Kill My App" settings for specific OEMs (MIUI, OneUI).
- **Failsafe:**
    - `BOOT_COMPLETED` receiver to restart services after reboot.
    - `Sticky` Service for the Timer to resist OOM kills.

### 3.3 Timer Engine (Hybrid)
- **Primary:** Kotlin Coroutines (`flow`) for UI updates.
- **Precision:** `System.nanoTime()` for drift correction.
- **Deep Focus:**
    - `WakeLock` (PARTIAL) acquired during strict sessions.
    - **Native Check:** Call C++ `getMonotonicTime()` for tamper-proof duration validation.

### 3.4 Data & Sync
- **Local:** Room Database with TypeConverters.
- **Backup:**
    - JSON Export/Import (Offline).
    - Cloud Sync (Encrypted payload to Firebase).
- **Privacy:**
    - No analytics SDKs for usage data. Crashlytics only (opt-in).

### 3.5 Multiplayer (Real-time)
- **Protocol:** WebSocket (using OkHttp or Ktor).
- **Events:** `JOIN_ROOM`, `UPDATE_STATUS`, `SYNC_CLOCK`.
- **State:** `MultiplayerSessionManager` to handle disconnects/reconnects.

## 4. WorkManager Strategy
Used for deferrable background tasks.
- **DailyResetWorker:** Reset daily limits at 12:00 AM.
- **PermissionCheckWorker:** Validate system access daily.
- **StatsWorker:** Calculate complex stats (via Native) and cache results.

## 5. Security & Stability
- **Anti-Tamper:** Detect time changes (System clock jumps).
- **Crash Safety:** `try-catch` blocks in Accessibility Service `onAccessibilityEvent` to prevent system-wide lag or crashes.
