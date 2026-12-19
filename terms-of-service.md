# Terms of Service

**Effective date:** 2026-12-19 · **Project:** disciplin-app · **Maintainer:**
Arvind826688 (UnnatSystems)

These terms govern use of the disciplin-app **source code, APKs,
documentation, and repository services** (issues, PRs, CI). By cloning,
building, installing, or contributing, you agree to them. The code is
MIT-licensed ([LICENSE](LICENSE)); these terms add repository-usage
expectations and do not narrow the license.

## 1. License grant

MIT: use, copy, modify, merge, publish, distribute, sublicense, and sell —
with the copyright/permission notice retained.

## 2. What this software is (and is not)

An **Android focus enforcer**: local device-usage tracking, distraction
blocking via accessibility/usage-stats, structured focus sessions, and local
gamification. It is not: a medical/behavioral guarantee, a cloud service, or
a stored record of your activity (nothing is transmitted).

## 3. Permission awareness

By installing, you grant the permissions the app declares (usage statistics,
accessibility, overlay, notifications). You may revoke them any time; core
blocking features degrade gracefully. The app's permission posture is fully
documented ([security.md](security.md) §2, [privacy-policy.md](privacy-policy.md) §4).

## 4. Acceptable use (repository services)

- Be civil; no harassment, hate, or abuse ([GitHub Community Guidelines](https://docs.github.com/en/site-policy/github-terms/github-community-guidelines) as baseline).
- No spam, advertising, or off-topic flooding; no malicious payloads; no CI
  abuse.
- Do not attach real usage data or personal screenshots to issues.

The maintainer may remove content or restrict repository features for
violations.

## 5. Contributions

- Welcome within the documented scope ([plan.md](plan.md) §2) — check
  [roadmap.md](roadmap.md) and [decisions.md](decisions.md) first.
- Contributions are licensed back under MIT (standard PR licensing).
- Conventions: [commits.md](commits.md); manager changes need unit tests
  ([roadmap.md](roadmap.md) §1.3); permission changes need a
  [security.md](security.md) review.

## 6. Warranty and liability

Provided **"AS IS", WITHOUT WARRANTY OF ANY KIND**; the authors are **not
liable** for any claim or damages — including imperfect distraction
blocking, OEM incompatibilities, and the effect of aggressive blocking on
your device usage. **Do not use the app to enforce focus on someone else's
device without their consent.**

## 7. Availability

Best-effort, zero-SLA personal project. The CI pipeline's trigger bug is
documented ([spec-ci.md](spec-ci.md) §2).

## 8. Third-party services

- **GitHub** hosts the project under [GitHub's Terms](https://docs.github.com/en/site-policy/github-terms/github-terms-of-service).
- The app contacts **no third-party services** (backend stub receives
  nothing; [privacy-policy.md](privacy-policy.md) §3).

## 9. Changes to these terms

Changes land as commits to this file with a new effective date and a
[changelog.md](changelog.md) note. Continued use of repository services after
a change constitutes acceptance.

## 10. Contact

Open an issue at https://github.com/Arvind826688/disciplin-app/issues.