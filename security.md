# Security (security.md)

Threat model for disciplin-app — an **Android app with genuinely sensitive
permissions** (usage stats, accessibility, overlay, query-all-packages) plus
a local-first data model. This is the most permission-heavy repo in the
set, and the docs treat it accordingly.

*(This restored file coexists with the pre-existing `SECURITY.md` policy,
which remains authoritative for the disclosure process.)*

## 1. Security stance (plain statement)

The app is a focus enforcer: it needs deep OS visibility (usage stats,
accessibility) to block distractions. Those permissions are the attack
surface — a compromised or malicious build could read app usage or
intercept UI flows. The threat model below is honest about that, and the
mitigations are: local-only data, no transmission, deterministic manager
logic, and the Play-policy gates the release roadmap requires.

## 2. Permission threat model

| Permission | Legit use | Risk if abused | Posture |
|---|---|---|---|
| PACKAGE_USAGE_STATS | screen-time tracking for blocking | usage-pattern disclosure | **Local-only processing**; no transmission exists |
| Accessibility service | interruption of blocked apps | UI interception/keystroke views | Strict service scope (blocked-app events only); shipped config in `res/xml/accessibility_service_config.xml` |
| SYSTEM_ALERT_WINDOW | overlay during blocking | overlay phishing | Rendered only during active sessions |
| QUERY_ALL_PACKAGES | enumerate apps to block | app-list disclosure | Filtered to blocking pipeline; Play requires declaration rationale |
| POST_NOTIFICATIONS | FGS notifications | spamming | Standard permission UX |

## 3. Data & transmission posture

| Fact | Detail |
|---|---|
| Data residency | on-device (preferences/manager state) |
| Network | none from the app (backend stub is optional and health-only) |
| Usage stats | processed locally; not persisted beyond app usage |
| Backend | stub `/health` — receives nothing from the app |

## 4. Threat model (STRIDE-lite)

| Threat | Status |
|---|---|
| Spoofing | n/a (no accounts/network) |
| Tampering (permission abuse by malicious build) | **Mitigated by distribution policy** — sideload gates, Play policy review before release (roadmap §2.2/§4) |
| Repudiation | **Accepted** — no audit trail (local app) |
| Information disclosure (usage/app list) | **Local-only**; privacy-policy states it |
| DoS (FGS abuse, notification spam) | Bounded by design; OEM compatibility manager |
| Elevation of privilege | Accessibility service bounded to its config scope |

## 5. Implemented controls (traced)

- Accessibility service requires `BIND_ACCESSIBILITY_SERVICE` + config
  resource.
- FGS is `specialUse` with a declared subtype property.
- Receivers are `exported=false` except the launcher.
- Android static analysis: detekt + ktlint gates configured (currently
  unrun — roadmap §1.1).

## 6. Distribution gates (release)

Google Play requires justification for usage-stats/accessibility/
QUERY_ALL_PACKAGES. Until documented + audited (roadmap §2.2), distribution
is sideload/emulator only ([spec-delivery.md](spec-delivery.md) §4).

## 7. Reporting

Personal educational project — no bounty/SLA. Open an issue at
https://github.com/Arvind826688/disciplin-app/issues. The pre-existing
SECURITY.md covers the disclosure-process posture.