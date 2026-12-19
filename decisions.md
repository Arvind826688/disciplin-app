# Decisions (Architecture Decision Records)

Significant decisions with lasting consequences, newest last. Format:
context → decision → consequences → status. Verified against the code before
recording.

---

## ADR-DA-1: Backend as a health stub (PROPOSED)

- **Status:** Proposed (2026-12-19, documentation pass)
- **Context:** `backend/` is an Express `/health` stub; the app is fully
  local and sends it nothing.
- **Decision options:** (a) remove the stub until real endpoints exist;
  (b) keep it as the health-check baseline with a test.
- **Recommendation:** (b) — it documents the future leaderboard/rooms
  seam cheaply ([roadmap.md](roadmap.md) §3.1); removal is also acceptable.
- **Decision needed from:** repo owner. No action taken in this docs pass.

## ADR-DA-2: Multi-module over single-module structure

- **Status:** Accepted (initial design; reaffirmed)
- **Context:** The feature set spans UI, engines, shared models, and native
  code.
- **Decision:** `app` + `core` + `timer` + `native` Gradle modules.
- **Consequences:** (+) Clean seams; core/timer have unit tests without a UI;
  NDK isolated. (−) Multi-module build complexity (already reflected in the
  CI's SDK/NDK setup).

## ADR-DA-3: 30+ managers as the feature architecture

- **Status:** Accepted (initial design; noted)
- **Context:** Every feature maps to a manager (screen time, limits, score,
  achievements, rooms…).
- **Decision:** Manager-per-feature with DI into the app layer.
- **Consequences:** (+) One file per concern; easy to audit. (−) Untested
  manager matrix (roadmap §1.3) — persistence is thin (in-memory for several
  key managers).

## ADR-DA-4: Sensitive-permission enforcement model

- **Status:** Accepted (initial design; reaffirmed with research)
- **Context:** Blocking requires usage-stats + accessibility + overlay.
- **Decision:** Use the deep-visibility permissions; keep processing local;
  gate distribution on policy documentation ([security.md](security.md) §2–6).
- **Consequences:** (+) The product works as intended. (−) Play-store
  approval friction; privacy exposure if the binary is compromised — both
  stated plainly.

## ADR-DA-5: Version baseline at 0.1.0-alpha

- **Status:** Accepted (as committed)
- **Context:** `versionName 0.1.0-alpha`, `versionCode 1`.
- **Decision:** Keep the alpha baseline; release checklist bumps it
  ([spec-delivery.md](spec-delivery.md) §3).
- **Consequences:** (+) Honest maturity signal; (−) anything requiring 1.0
  is gated on the roadmap's verification block.