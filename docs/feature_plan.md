# Disciplin App - Detailed Feature Specification

**Version:** 1.5 (Production Scope - Verified Complete)
**Goal:** A premium, distraction-free focus timer enabling users to build sustainable habits.

## 1. Timer & Focus Engine
The core utility of the application.

### 1.1 Timer Modes
- **Pomodoro (Standard):**
  - Default: 25m Work / 5m Short Break.
  - Pattern: 4 Work Sessions → 15m Long Break.
- **Custom Timer:** User sets exact hours/minutes.
- **Stopwatch (Count-up):** Open-ended session tracking.
- **Multiplayer Focus Mode:**
  - Join global or friend-only focus rooms.
  - Real-time "Focusing Together" count.
  - Leaderboards for accountability.
  - **Exit Option:** Flexibility to leave group without penalty.
- **Strict Mode:**
  - Cannot exit session once started.
  - "Lockdown" level configurable (Difficult to cheat).
- **Scheduled Sessions:**
  - Schedule blocks in advance (e.g., "Studying" at 8 PM).
  - Auto-start option at scheduled time.

### 1.2 Controls & Interactions
- **Focus Music:** Integrated calming/productivity background sounds (White Noise, Rain, Lo-Fi).
- **Visual Ambience:** Focus themes (Zen, Dark, AMOLED) and Full Circle Display.
- **Start/Pause/Resume:** Instant response (<16ms).
- **Stop/Abandon:** Prompts "Abandon session?" to discourage quitting.
- **Tags/Labels:** Categorize sessions (e.g., "Math", "Coding", "Reading").
- **Pause Timer:** Temporarily halt session for unavoidable interruptions.
- **Auto-Pause:** Detects activity/inactivity to pause timer automatically.
- **Offline Mode:** Core timer and blocking functions work 100% without internet.

## 2. Deep Focus & App Blocking
Comprehensive protection against digital distractions.

### 2.1 Blocking Engine
- **Targeted Blocking:** Restrict flagged apps (Instagram, Snapchat) during focus.
- **Shorts/Reels Blocker:** Specifically detects short-form video feeds and blocks them.
- **Study YouTube Mode:** Blocks entertainment channels/shorts, allowing only educational content.
- **Loophole Protection:** Blocks remain active during short breaks (User Configurable).
- **Accessibility Intervention:** Auto-closes distractions locally.

### 2.2 System-Level Reliability
- **Permission Health Checks:** Periodic checks; prompts user if Accessibility/Usage revoked.
- **Launcher Mode:** Set Disciplin as home launcher to prevent OS from killing accessibility.
- **OEM Compatibility:** Handling for MIUI/OneUI battery optimizers.
- **Failsafe Blocking:** Retains blocking rules even after app crash/restart.
- **Soft Failure Handling:** Transparently informs user if a block fails due to system restriction.

## 3. Notification & Service Architecture

### 3.1 Foreground Service
- **Status:** Persistent notification showing remaining time.
- **Actions:** [Pause] [Stop] buttons directly in shade.
- **Updates:** Efficient updates (every second or minute).

### 3.2 Alerts & Guidance
- **Completion:** Customizable sounds & vibration.
- **Focus Nudges:** Subtle reminders for scheduled starts or approach limits.
- **Permission Onboarding:** Educational flow explaining *why* permissions are needed.

## 4. Data, Privacy & Business
Zero data loss guarantee & Privacy First.

### 4.1 Session History
- **Data Points:** UUID, Start/End Time, Duration, Type, Tags, Status.
- **Persistence:** Local SQLite (Room) database.
- **Backup & Restore:** Account sign-in for Cloud backup (Firebase/Drive).

### 4.2 Privacy & Trust
- **Local-First:** All blocking logic runs on-device.
- **No Ads:** Premium subscription model; no third-party ad networks.
- **Minimal Collection:** No selling of behavioral data.

### 4.3 Business Model
- **Free Feature Set:** Basic Timer, Stats.
- **Pro Features:** Deep Blocking, Cloud Backup, Multiplayer, Pomodoro.
- **Free Trial:** 7-Day trial for Pro features to test premium tools.

## 5. Gamification & Insights
Motivating the user to return.

### 5.1 Analytics
- **Daily Dashboard:** Rings/Bars for daily goals.
- **Insights:** Productive vs. Distracting screen time breakdown.
- **Screen Time Goals:** Set targets to reduce overall usage (e.g., -25% week over week).

### 5.2 Motivation
- **Streaks:** Consecutive daily focus tracking.
- **Achievement Cards:** Visual milestones ("Early Bird", "Marathoner").
- **Rega Assistant:** Built-in motivational guide with friendly nudges.
- **Explore Section:** Discovery panel for tips, hacks, and new feature highlights.
- **Support Channel:** In-app feedback for reporting issues.

## 6. Architecture & Tech Specs
- **Lightweight Footprint:** Optimized APK size.
- **Feature Flagging:** Backend control to roll out new features.
- **No Root Required:** Deep blocking without rooting.
