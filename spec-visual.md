# Spec — Visual (spec-visual)

Material 3 presentation standards.

## 1. Design system

| Element | Spec |
|---|---|
| Framework | Material 3 (Compose Material3 module) |
| Typography | Google Fonts (`ui-text-google-fonts`) |
| Icons | `material-icons-extended` |
| Splash | `Theme.Discipline.Splash` (core-splashscreen) |
| Dynamic color | Material 3 defaults (anchored by theme managers; `FocusThemesManager`) |

## 2. Key screens

| Screen | Contents |
|---|---|
| Main (MainActivity) | Compose host; navigation-compose graph |
| Timer | countdown ring, phase labels, controls |
| Session  | blocking indicators, nudge toasts |
| Settings | manager-grouped screens |
| Achievements/Score | gamification surfaces |

## 3. Visual states & feedback

| State | Presentation |
|---|---|
| Running | countdown + FGS notification |
| Phase change | animation (Compose animation module) |
| Blocked app | overlay/accessibility interruption |
| Session end | feedback flow + score delta |

## 4. Documentation voice & naming

- Statuses exactly: **Implemented (traced)**, **Implemented (CI-verified)**,
  **Planned**, **Proposed**, **Out of scope**.
- Naming: Kotlin camelCase; Compose file names PascalCase; docs kebab-case
  (`spec-engine.md`).
- Diagrams: `flowchart TD` for architecture (README's original, kept).

## 5. Badges (README header)

| Badge | Source |
|---|---|
| CI workflow | GitHub Actions badge — **currently misleading** (never triggered); roadmap §1.1 makes it truthful |
| Kotlin/Compose | static shield |
| License | MIT shield (LICENSE present) |