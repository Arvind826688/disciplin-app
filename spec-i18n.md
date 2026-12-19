# Spec — i18n (spec-i18n)

Localization posture for the Android app.

## 1. Current state (and why)

- **UI language:** English only — Compose strings inline today.
- **No resources extraction yet** — string resources (`res/values/strings.xml`)
  are partially present (app label); the full Compose string surface is
  inline, which blocks clean localization.

## 2. What is already locale-safe

| Aspect | State |
|---|---|
| app label / splash | resource-based (string resource) |
| Storage | preferences typed (locale-neutral) |
| Time formats | TimerState drives numeric display; no locale-sensitive parsing |
| RTL | `supportsRtl=true` |

## 3. Boundaries (documented, accepted)

- Inline Compose strings must move to resources before non-English support;
  tracked under roadmap §3 (product completion) or a dedicated i18n item if
  requested.
- The `FEATURES.md` inventory is English documentation.

## 4. Rules for contributors

1. Any new user-visible string goes into `res/values/strings.xml` and is
   referenced from Compose (`stringResource`) — do not hardcode.
2. Time/number formatting uses invariant patterns.
3. Keep `supportsRtl` true (already set).

## 5. Revisit triggers

Open an ADR before localizing if: Play Store distribution (store listing
languages) or non-English users are targeted. Estimated shape: full
`strings.xml` extraction + `values-XX/` files — a MINOR release.