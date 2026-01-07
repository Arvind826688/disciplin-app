# Disciplin App - UI/UX Design System & Layouts

**Design Philosophy:** "Invisible Interface" - The UI should fade away when the user is focusing.

## 1. Design System (Material 3)

### 1.1 Color Palette
- **Primary (Focus):** `Electric Indigo` (#6200EE) - Promotes calmness and focus.
- **Secondary (Break):** `Teal 200` (#03DAC6) - Refreshing and distinct from work mode.
- **Surface:** `Neu-White` (#F5F5F7) for Light Mode, `True Black` (#000000) for Dark Mode (OLED savings).
- **Error:** `Soft Red` (#B00020) - For "Abandon Session" dialogs.

### 1.2 Typography
- **Headings:** *Outfit* (Bold) - Modern, geometric sans-serif.
- **Body:** *Inter* (Regular) - Highly readable.
- **Timer Digits:** *JetBrains Mono* or *Roboto Mono* - Monospaced to prevent jitter as numbers change.

### 1.3 Components
- **Buttons:** Large, pill-shaped buttons with haptic feedback on press.
- **Cards:** Low elevation (1dp), rounded corners (16dp).
- **Dialogs:** Bottom Sheets preferred over modal popups for one-handed use.

## 2. Screen Layouts

### 2.1 Main Timer Screen (Home)
The default landing screen.
- **Center:** Large Ring Progress Bar (Thickness: 12dp).
  - Inside Ring: DD:HH:MM:SS text (DYNAMIC sizing).
  - Below Time: "Focusing..." or "Break" label.
- **Bottom Quarter:** Controls Row.
  - **Left:** [-5m] Ghost Button.
  - **Center:** [Play/Pause] FAB (Large, Floating).
  - **Right:** [+5m] Ghost Button.
  - **Below:** "Stop" Text Button (to prevent accidental clicks, requires long press or distinct tap).
- **Blocking Controls (New):**
  - Dedicated section/card below controls to quickly toggle "Deep Focus", "Strict Mode", or "App Limits" directly from Home.
- **Top Right:** Settings Icon (IconButton).
- **Top Left:** Stats Icon (IconButton).

### 2.2 Statistics Screen
- **Header:** "Your Progress".
- **Top Card:** "Today's Focus" - Big bold number (e.g., "3h 45m").
- **Chart:** Weekly Bar Chart (Mon-Sun).
  - Y-axis: Hours.
  - X-axis: Days.
  - Interaction: Tap bar to see exact time.
- **List:** Recent History.
  - Row Item: [Icon (Work/Break)] [Time (2:00 PM)] [Duration (25m)]

### 2.3 Settings Screen
- **Section: Timer**
  - "Work Duration" (Slider + specific number input).
  - "Short Break" (Slider).
  - "Long Break" (Slider).
- **Section: Behavior**
  - "Auto-start Break" (Switch).
  - "Vibration" (Switch).
- **Section: Theme**
  - Segmented Control: [Light] [Dark] [System].

## 3. Micro-Interactions
- **Start:** The Ring fills up 100% → 0% (Countdown).
- **Pause:** The Ring dims / desaturates. Time digits blink slowly.
- **Complete:** Screen flashes (Pulse animation). Confetti overlay (optional, subtle).
- **Scroll:** Smooth inertia on history lists.

## 4. Accessibility
- **Touch Targets:** All interactive elements min 48x48dp.
- **Screen Reader:** Content descriptions on all buttons (e.g., "Start Timer", "Open Settings").
- **Contrast:** High contrast mode support for visibility in sunlight.
