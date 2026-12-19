# Privacy Policy

**Effective date:** 2026-12-19 · **Project:** disciplin-app · **Maintainer:**
Arvind826688 (UnnatSystems)

## 1. Scope

This policy covers the disciplin-app **software** (Android app, backend stub,
docs) and its **repository** on GitHub.

## 2. The short version

The app tracks **your own device usage locally** — that's the product: it
reads app-usage statistics and blocks distractions during your focus
sessions. **None of that data leaves your device.** There are no accounts
(no cloud), no telemetry, and the backend is a health-check stub that
receives nothing from the app. The permission-heavy design is honest about
what it touches — and this policy says exactly what that is.

## 3. Data the software processes

| Data | Source | Destination | Purpose |
|---|---|---|---|
| App usage statistics | PACKAGE_USAGE_STATS | **on-device only** | screen-time tracking, app blocking |
| Currently-foreground app events | accessibility service | **on-device only** | distraction blocking |
| Timer/session state | app | on-device (preferences/manager state) + FGS notification | focus sessions |
| Achievements/score/rooms | app | in-memory (not yet persisted) | gamification |
| Diagnostic context | crash recovery manager | on-device | recovery |

**None of the above is transmitted.** The app contains no networking code
that sends device data anywhere; the `backend/` stub serves `/health` only
and never receives app data.

## 4. Permission disclosure (please read)

Because blocking requires deep OS access, the app uses: usage-stats access,
an accessibility service, overlay permission, and QUERY_ALL_PACKAGES. These
are exactly as sensitive as they sound. Use the app only if you accept that
it inspects your app usage **on your device** to do its job; it does not
report it anywhere ([security.md](security.md) §2).

## 5. Data the project's infrastructure processes (GitHub)

Repository interactions are governed by [GitHub's Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-privacy-statement).
The planned CI builds public source on Ubuntu runners; no user data exists
in the repo; no secrets are used. Please do not attach real usage data or
screenshots with personal content to issues — synthetic examples only.

## 6. Your rights

- **App data:** you are the controller and processor — inspect (app usage is
  your device's data), erase (uninstall / clear app data).
- **Repository data:** for personal data in commits/issues you authored,
  open an issue and the maintainer will assist via GitHub's processes.
- The project performs no processing of personal data on behalf of its users
  ([research-log.md](research-log.md) R4 records the OSS-GDPR analysis).

## 7. Children

General-audience productivity app; no personal data is collected from anyone
by the project itself.

## 8. Changes

Material changes land as commits to this file with a new effective date and
a [changelog.md](changelog.md) note. Any feature adding sync, accounts, or
data transmission (all out of scope — [plan.md](plan.md) §2) requires a plan
revision, an ADR, and a fresh review of this policy first.

## 9. Contact

Open an issue at https://github.com/Arvind826688/disciplin-app/issues.