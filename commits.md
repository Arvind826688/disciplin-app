# Commits — Convention & History

Commit conventions plus the verified development history grounding
[changelog.md](changelog.md).

## 1. Convention

Conventional Commits style: `type: imperative summary` (lowercase, no
trailing period, ≤72 chars). Types: `feat`, `fix`, `test`, `ci`, `docs`,
`chore`, `build`. Dependabot graph updates use their own style and are
recorded as-is.

## 2. Remote-first workflow note

Changes land via the GitHub Contents API (file-by-file commits). **This
repo's default branch is `master`** — but its CI workflow targets
`main`/`develop`, so CI silently never runs on pushes; fixing that is
[roadmap.md](roadmap.md) §1.1.

## 3. Verified history

### v0.1.0-alpha — initial implementation (2026-12-18, as committed)
- Multi-module Gradle project (app/core/timer/native; Compose M3; SDK 34/26;
  NDK).
- Timer engines + unit tests; core models + `ModelsTest`; preferences.
- Services (TimerService FGS, DistractionBlockerService, BootReceiver,
  BlockedAppReceiver) + manifest permission catalog.
- 30+ data managers; Compose UI + navigation; splash theme.
- Backend Express `/health` stub.
- Full CI workflow **defined but untriggered** (branch mismatch).
- Detekt/ktlint configs; proguard; editorconfig.
- Docs: FEATURES/PROJECT_STATUS/PROJECT_STRUCTURE/FILE_STRUCTURE/
  RESOURCES_REQUIRED + `docs/` planning files + generator scripts.
- MIT LICENSE + SECURITY + CONTRIBUTING + templates + dependabot.
- Stray assets: root ChatGPT PNG (2 MB), `assets/snapzonelogo.png`
  (copied), brand ico/png.

### CI/dependency maintenance (as of restoration)
Only Dependabot graph runs exist (e.g. "gradle in /. - Update",
"npm_and_yarn in /backend - Update").

### Documentation restoration (2026-12-19)
`docs:` batch adding the 22-file documentation system with README
cross-links. No CI gate exists to verify it (the workflow never runs);
validated by file counts and traced claims.

## 4. Lessons encoded

1. **A CI workflow that never triggers is worse than none** — the badge
   lies green-by-absence. The docs flag the mismatch prominently
   ([spec-ci.md](spec-ci.md) §2) and make the trigger fix the top roadmap
   item.
2. **Sensitive permissions deserve top-of-docs treatment** — the
   usage-stats/accessibility posture is in security, privacy, and ToS, not a
   footnote ([security.md](security.md) §2).
3. **Managers without tests are claims** — 30+ untested feature classes
   scale the surface without verification; the test plan prioritizes the
   pure cores ([roadmap.md](roadmap.md) §1.3).
4. **Cross-repo asset bleed** — `assets/snapzonelogo.png` is a copied
   artifact from another project; flagged for removal (§1.4).

## 5. Pending maintainer decisions (recorded, not acted on)

- CI trigger fix (owner action; one-line workflow change) — roadmap §1.1.
- Backend stub keep/remove — ADR-DA-1.
- Manager persistence strategy — product-completion item.
- Stray-asset cleanup — roadmap §1.4.

## 6. Documentation commits

Docs land as `docs:` commits. Docs-only batches must not touch
`mobile/**`, `backend/**`, or Gradle files — the intended CI gate would be
the guard once the trigger is fixed ([spec-ci.md](spec-ci.md) §2).