# Spec — UX (spec-ux)

The focus-app experience.

## 1. Product shape

Session-first: start a focus session (pomodoro or custom), the app stays
above the surface via the foreground service, and blocking/nudges handle the
temptation layer. Gamified feedback (score, achievements) closes the loop.

## 2. Core flows

| Flow | Elements |
|---|---|
| Session start | pick timer config → start → FGS + notification |
| During session | countdown (Compose), phase transitions, blocker active, nudges/ambient sound optional |
| Break/skip | emergency break (gated), pomodoro schedule |
| Session end | feedback prompt → score/achievement updates |
| Settings | manager surfaces (themes, tags, limits, profiles) |
| Permission onboarding | permission health manager guides usage-stats/accessibility/overlay |

## 3. Interaction principles

1. **The timer is always visible** — FGS notification + (optional) overlay
   means focus survives app-switching.
2. **Blocking is the product** — the accessibility/usage-stats deterrent is
   the anti-distraction core; overrides flow through escalation rules.
3. **Feedback is immediate** — session outcomes move the score at the end of
   the session.
4. **Settings are deep but grouped** — 30+ managers surface via grouped
   settings screens.

## 4. UX anti-goals (scope)

No social feed (live rooms are local), no cloud accounts, no ads, no
widgets yet, no iOS/desktop. Scope in [plan.md](plan.md) §2.