# Discipline App - Resources Required

> Complete list of ALL assets, resources, and content needed for the Discipline app.
> **Last Updated:** 2025-12-26

---

## 📱 App Icons

### Launcher Icons (REQUIRED)
| Asset | Densities | Format | Status |
|-------|-----------|--------|--------|
| `ic_launcher.png` | mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi | PNG | ✅ Provided (`discipline.png`) |
| `ic_launcher_foreground.xml` | N/A | Vector/PNG | ✅ Exists |
| `ic_launcher_background.xml` | N/A | Vector/Color | ✅ Exists |

### Notification Icons (REQUIRED)
| Asset | Size | Format | Purpose | Status |
|-------|------|--------|---------|--------|
| `ic_notification.png` | 24dp (all densities) | PNG (white on transparent) | Status bar | ❌ NEEDED |
| `ic_timer_active.png` | 24dp | PNG | Timer running notification | ❌ NEEDED |
| `ic_block_active.png` | 24dp | PNG | Blocking active notification | ❌ NEEDED |

**Tool:** [Android Asset Studio - Notification Icon Generator](https://romannurik.github.io/AndroidAssetStudio/icons-notification.html)

---

## 🎵 Audio Files (16 Ambient Sounds)

**Location:** `mobile/app/src/main/res/raw/`
**Format:** MP3 or OGG, 128-192 kbps, stereo, loopable (5-10 min)

### Nature Sounds
| Filename | Description | Status |
|----------|-------------|--------|
| `sound_rain.mp3` | Rain on window, gentle | ❌ NEEDED |
| `sound_forest.mp3` | Birds, leaves rustling | ❌ NEEDED |
| `sound_ocean.mp3` | Ocean waves, shore | ❌ NEEDED |
| `sound_thunder.mp3` | Distant thunder + rain | ❌ NEEDED |
| `sound_fire.mp3` | Crackling fireplace | ❌ NEEDED |
| `sound_wind.mp3` | Gentle breeze | ❌ NEEDED |

### Focus Sounds
| Filename | Description | Status |
|----------|-------------|--------|
| `sound_white_noise.mp3` | Static white noise | ❌ NEEDED |
| `sound_brown_noise.mp3` | Deeper brown noise | ❌ NEEDED |
| `sound_pink_noise.mp3` | Balanced pink noise | ❌ NEEDED |
| `sound_binaural.mp3` | Focus binaural beats (alpha waves) | ❌ NEEDED |

### Music
| Filename | Description | Status |
|----------|-------------|--------|
| `sound_lofi.mp3` | Lo-fi hip hop instrumental | ❌ NEEDED |
| `sound_piano.mp3` | Soft piano ambient | ❌ NEEDED |
| `sound_ambient.mp3` | Atmospheric synth pads | ❌ NEEDED |

### Urban
| Filename | Description | Status |
|----------|-------------|--------|
| `sound_cafe.mp3` | Coffee shop chatter | ❌ NEEDED |
| `sound_library.mp3` | Quiet library ambience | ❌ NEEDED |

**Royalty-Free Sources:**
- [Freesound.org](https://freesound.org) - CC-licensed
- [Pixabay Music](https://pixabay.com/music/) - Commercial use free
- [YouTube Audio Library](https://studio.youtube.com/channel/UCLMlQAYP-cTb_2o3J9IU1rg/music) - Free

---

## 🔊 UI Sound Effects (7 Files)

**Location:** `mobile/app/src/main/res/raw/`
**Format:** MP3 or OGG, short (0.1–3 sec)

| Filename | Duration | Description | Status |
|----------|----------|-------------|--------|
| `sfx_session_start.mp3` | 1-2s | Chime when focus starts | ❌ NEEDED |
| `sfx_session_complete.mp3` | 2-3s | Victory sound when complete | ❌ NEEDED |
| `sfx_block_triggered.mp3` | 0.5s | App blocked notification | ❌ NEEDED |
| `sfx_button_tap.mp3` | 0.1s | General button feedback | ❌ NEEDED |
| `sfx_toggle.mp3` | 0.1s | Switch toggle sound | ❌ NEEDED |
| `sfx_achievement.mp3` | 2s | Achievement unlocked | ❌ NEEDED |
| `sfx_level_up.mp3` | 2s | Level up fanfare | ❌ NEEDED |

---

## 🖼️ Onboarding Illustrations (5 Images)

**Location:** `mobile/app/src/main/res/drawable/`
**Format:** Vector XML (preferred) or PNG

| Filename | Description | Style | Status |
|----------|-------------|-------|--------|
| `onboard_welcome.xml` | Lock/shield icon | Minimal line art | ❌ NEEDED |
| `onboard_focus.xml` | Person focusing | Flat illustration | ❌ NEEDED |
| `onboard_block.xml` | Shield blocking apps | Minimal | ❌ NEEDED |
| `onboard_analytics.xml` | Chart/growth | Line art | ❌ NEEDED |
| `onboard_strict.xml` | Lock/padlock | Bold, serious | ❌ NEEDED |

**Sources:**
- [unDraw](https://undraw.co) - Free customizable SVG
- [Storyset](https://storyset.com) - Free animated illustrations

---

## 🏆 Achievement Badges (28 Icons)

Can use emoji-based badges (already implemented) OR custom icons.

### If Custom Icons:
| Category | Count | Examples |
|----------|-------|----------|
| Streak | 8 | 3-day, 7-day, 14-day, 30-day, 60-day, 100-day, 365-day |
| Focus Time | 6 | 1hr, 10hr, 24hr, 100hr, 500hr, 1000hr |
| Blocking | 5 | 10, 100, 500, 1000, 5000 blocks |
| Hardcore | 5 | Lockdown completions |
| First-time | 4 | First session, first block, first streak, first goal |

**Status:** ✅ Using emoji (no custom icons needed for MVP)

---

## 🎨 Theme Assets

### Focus Themes (8 Total) - Code-based
| Theme | Background | Accent | Status |
|-------|------------|--------|--------|
| Midnight | #121212 | #6200EE | ✅ Code |
| Forest | #1B3D2F | #4CAF50 | ✅ Code |
| Ocean | #0D1B2A | #2196F3 | ✅ Code |
| Sunset | #2D1F3D | #FF5722 | ✅ Code |
| Minimal | #000000 | #FFFFFF | ✅ Code |
| Focus Red | #1A0A0A | #E53935 | ✅ Code |
| Zen | #1E1E1E | #9E9E9E | ✅ Code |
| Aurora | #0F0C29 | #24C6DC | ✅ Code |

**Status:** ✅ All themes defined in code (no assets needed)

---

## 📝 Text Content

### Privacy Policy (REQUIRED for Play Store)
| File | Location | Status |
|------|----------|--------|
| `PRIVACY_POLICY.md` | `docs/` | ❌ NEEDED |

**Must Include:**
- Data collection practices
- Accessibility service usage disclosure
- Local-only storage statement
- No data selling statement
- User data export/deletion rights

### Terms of Service
| File | Location | Status |
|------|----------|--------|
| `TERMS_OF_SERVICE.md` | `docs/` | ❌ NEEDED |

---

## 📸 Play Store Assets

### Required Graphics
| Asset | Size | Format | Status |
|-------|------|--------|--------|
| Feature Graphic | 1024 x 500 | PNG/JPG | ❌ NEEDED |
| Hi-res Icon | 512 x 512 | PNG | ✅ Provided |
| Phone Screenshots | 1080 x 1920+ | PNG | ❌ NEEDED (8 max) |
| Tablet Screenshots | 1200 x 1920+ | PNG | ❌ NEEDED (optional) |

### Play Store Listing
| Content | Max Length | Status |
|---------|------------|--------|
| App Title | 30 chars | ❌ NEEDED |
| Short Description | 80 chars | ❌ NEEDED |
| Full Description | 4000 chars | ❌ NEEDED |

---

## 📋 Priority Summary

### 🔴 Critical (MUST have before release)
- [ ] Notification icons (3 files)
- [ ] Privacy Policy
- [ ] Play Store listing content

### 🟡 High Priority (Core features)
- [ ] Ambient sounds (15 files)
- [ ] UI sound effects (7 files)

### 🟢 Medium Priority (Polish)
- [ ] Onboarding illustrations (5 files)
- [ ] Feature graphic
- [ ] Screenshots

### ⚪ Low Priority (Nice to have)
- [ ] Custom achievement badges
- [ ] Terms of Service
- [ ] Tablet screenshots

---

## 🚀 Quick Start (Minimum for Testing)

To run the app immediately, you only need:

1. **Nothing!** - The app runs with placeholder audio and emoji badges
2. For notifications to work properly: add 1 notification icon

All other assets can be added incrementally.

---

## 📥 Download Script

```bash
# Create raw directory if not exists
mkdir -p mobile/app/src/main/res/raw

# Create drawable directories if not exists
mkdir -p mobile/app/src/main/res/drawable-mdpi
mkdir -p mobile/app/src/main/res/drawable-hdpi
mkdir -p mobile/app/src/main/res/drawable-xhdpi
mkdir -p mobile/app/src/main/res/drawable-xxhdpi
mkdir -p mobile/app/src/main/res/drawable-xxxhdpi

# Place audio files in res/raw/
# Place icons in appropriate drawable-*dpi/ folders
```

---

## 🛠️ Asset Creation Tools

| Tool | Purpose | Link |
|------|---------|------|
| Android Asset Studio | Icons | [romannurik.github.io](https://romannurik.github.io/AndroidAssetStudio/) |
| Figma | UI/illustrations | [figma.com](https://figma.com) |
| Audacity | Audio editing | [audacityteam.org](https://audacityteam.org) |
| SVGOMG | SVG optimization | [jakearchibald.github.io](https://jakearchibald.github.io/svgomg/) |
| Canva | Feature graphics | [canva.com](https://canva.com) |
