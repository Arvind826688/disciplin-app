# Branching Strategy

Disciplin project follows a structured Git workflow for maintainability and collaboration.

## Branch Structure

### Main Branches

#### `main`
- **Purpose:** Production-ready code
- **Protection:** Requires PR approval, passing CI
- **Merges from:** `develop` via release PRs
- **Naming:** Always `main`

#### `develop`
- **Purpose:** Integration branch for features
- **Protection:** Requires PR approval, passing CI
- **Merges from:** Feature branches
- **Naming:** Always `develop`

### Supporting Branches

#### Feature Branches
- **Purpose:** New features or enhancements
- **Branch from:** `develop`
- **Merge to:** `develop`
- **Naming:** `feature/<description>`
- **Examples:**
  - `feature/timer-notifications`
  - `feature/user-analytics`
  - `feature/dark-mode`

#### Bugfix Branches
- **Purpose:** Non-critical bug fixes
- **Branch from:** `develop`
- **Merge to:** `develop`
- **Naming:** `bugfix/<description>`
- **Examples:**
  - `bugfix/timer-state-sync`
  - `bugfix/memory-leak`

#### Hotfix Branches
- **Purpose:** Critical production fixes
- **Branch from:** `main`
- **Merge to:** `main` AND `develop`
- **Naming:** `hotfix/<description>`
- **Examples:**
  - `hotfix/crash-on-api26`
  - `hotfix/data-loss`

#### Release Branches
- **Purpose:** Prepare for production release
- **Branch from:** `develop`
- **Merge to:** `main` AND `develop`
- **Naming:** `release/v<version>`
- **Examples:**
  - `release/v1.0.0`
  - `release/v1.1.0-beta`

## Workflow

### Creating a Feature

```bash
# Update develop
git checkout develop
git pull origin develop

# Create feature branch
git checkout -b feature/my-feature

# Make changes and commit
git add .
git commit -m "feat(timer): add pause functionality"

# Push to remote
git push origin feature/my-feature

# Create PR to develop
```

### Merging Features

1. Create PR from `feature/my-feature` → `develop`
2. CI must pass (build, tests, lint)
3. Code review required
4. Squash and merge
5. Delete feature branch

### Release Process

```bash
# Create release branch
git checkout develop
git pull origin develop
git checkout -b release/v1.0.0

# Update version numbers
# - mobile/app/build.gradle.kts (versionName, versionCode)
# - README.md
git commit -m "chore: bump version to 1.0.0"
git push origin release/v1.0.0

# Create PR to main
# After merge, tag the release
git checkout main
git pull origin main
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0

# Merge back to develop
git checkout develop
git merge main
git push origin develop
```

## Commit Message Format

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<scope>): <description>

[optional body]

[optional footer]
```

### Types
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style (formatting, no logic change)
- `refactor`: Code restructuring
- `perf`: Performance improvements
- `test`: Add or update tests
- `chore`: Build/tooling changes
- `ci`: CI configuration changes

### Scopes
- `app`: Mobile app module
- `core`: Core module
- `timer`: Timer module
- `native`: Native module
- `ci`: CI/CD
- `repo`: Repository-level changes

### Examples

```
feat(timer): implement pause/resume functionality
fix(app): resolve crash on API 26 devices
docs(readme): update installation instructions
test(timer): add state transition tests
ci(workflow): add detekt to pipeline
chore(deps): upgrade Kotlin to 1.9.20
```

## PR Guidelines

See [PR Checklist](pr-checklist.md) for detailed requirements.

### PR Title Format

Use commit message format:

```
feat(timer): add notification support
```

### PR Description Template

```markdown
## Description
Brief summary of changes

## Changes
- List of modified files/components
- Key implementation details

## Testing
- [ ] Unit tests added/updated
- [ ] Manual testing completed
- [ ] CI passes

## Verification Commands
```bash
./gradlew clean assembleDebug
./gradlew test
./scripts/verify_phase0.sh
```

## Screenshots (if applicable)
[Add screenshots for UI changes]

## Related Issues
Closes #123
```

## Protected Branch Rules

### `main`
- Require PR reviews: 1
- Require status checks: CI workflow
- Require branches up to date
- No force push
- No deletions

### `develop`
- Require PR reviews: 1
- Require status checks: CI workflow
- Require branches up to date
- No force push
- No deletions

## Best Practices

1. **Keep branches short-lived** — merge within 1-2 days
2. **Atomic commits** — one logical change per commit
3. **Rebase before merging** — keep history clean
4. **Delete merged branches** — reduce clutter
5. **Tag releases** — use semantic versioning
6. **Write descriptive messages** — explain why, not just what
7. **Update documentation** — in the same PR as code changes
