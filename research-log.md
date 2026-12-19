# Research Log

Sources consulted and findings applied during the documentation restoration
(2026-12-19). Format: what was researched → what was learned → where it
landed.

## R1 — Repo-state facts (verified, not assumed)

**Sources:**
- The repository API: tree (~90 files), metadata (MIT license **present**,
  default branch `master`), run history (Dependabot "gradle in /." and
  "npm_and_yarn in /backend" graph updates only).

**Findings applied:**
- **The root finding:** `.github/workflows/ci.yml` triggers on
  `main`/`develop` while the default branch is `master` — the complete CI
  pipeline (SDK/NDK setup, clean, assembleDebug, test, ktlint, detekt,
  artifact upload) has **never executed**. Documented prominently
  ([spec-ci.md](spec-ci.md) §2, [roadmap.md](roadmap.md) §1.1) and the README
  badge is flagged as potentially misleading.
- MIT LICENSE already present (one of the better-hygiene repos).
- Stray root ChatGPT image (2 MB) and a copied `snapzonelogo.png` in
  `assets/` — flagged for cleanup ([roadmap.md](roadmap.md) §1.4).

## R2 — Android permission rigor for focus/blocker apps

**Sources:**
- Android platform knowledge applied: usage-stats, accessibility-service,
  overlay, QUERY_ALL_PACKAGES are high-sensitivity permissions with clear
  Play-policy expectations.

**Findings applied:**
- The permission threat model is written honestly — deep OS visibility is
  the product, so the docs say exactly what is touched and where it stays
  ([security.md](security.md) §2–3, [privacy-policy.md](privacy-policy.md) §4).
- Distribution gates (Play policy review before store release) are a release
  roadmap item ([roadmap.md](roadmap.md) §2.2, [spec-delivery.md](spec-delivery.md) §4).

## R3 — Foreground-service + boot-restore patterns

**Sources:**
- The app's own manifest (FGS `specialUse` + subtype property,
  BOOT_COMPLETED receiver, accessibility config) traced as the reference.

**Findings applied:**
- The FGS/boot-restore contract is documented as the "survive navigation"
  guarantee ([spec-engine.md](spec-engine.md) §2, [spec-errors.md](spec-errors.md) §2)
  with instrumented tests planned ([roadmap.md](roadmap.md) §2.1).

## R4 — OSS/GDPR framing for an on-device sensor-y app

**Sources:**
- [TermsFeed – Will GDPR affect open-source projects?](https://www.termsfeed.com/blog/gdpr-open-source/)
- [GDPR.eu – privacy notice guidelines](https://gdpr.eu/privacy-notice/)

**Findings applied:**
- Local-only processing means the user stays controller/processor; the
  policy leads with the usage-stats disclosure ([privacy-policy.md](privacy-policy.md)
  §2–4).

## Accuracy checks performed during restoration

- Verified the CI trigger branches vs. the default branch via the API and
  the workflow file — the never-ran conclusion is evidence-based.
- Verified the manifest's permission/component catalog before documenting
  ([spec-backend.md](spec-backend.md) §2).
- Verified the module layout (app/core/timer/native) and test files from the
  tree before describing them.
- Handled the `SECURITY.md`/`security.md` case-collision the same way as
  Exam's repo (upstream kept, cross-referenced).

## Open questions raised (tracked, not decided)

1. CI trigger fix (retarget to `master`) — roadmap §1.1, owner action.
2. Backend stub: keep as baseline vs. remove until real endpoints — ADR-DA-1.
3. Manager persistence (score/achievements/rooms are in-memory) — product
  completion item.
4. Play-store readiness vs. sideload-only distribution — release gate.