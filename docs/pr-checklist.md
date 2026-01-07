# Pull Request Checklist

Use this checklist before submitting and reviewing PRs.

## Author Checklist

Before creating a PR, ensure all items are completed:

### Code Quality
- [ ] Code compiles without errors or warnings
- [ ] No commented-out code or TODO stubs (unless documented in `/docs`)
- [ ] Code follows Kotlin style guide
- [ ] ktlint formatting passes: `./gradlew ktlintCheck`
- [ ] detekt analysis passes: `./gradlew detekt`
- [ ] No new lint warnings introduced

### Testing
- [ ] Unit tests added for new functionality
- [ ] Unit tests updated for modified functionality
- [ ] All tests pass locally: `./gradlew test`
- [ ] Manual testing completed on API 26 emulator
- [ ] Manual testing completed on API 34+ device (if available)

### Build
- [ ] Clean build succeeds: `./gradlew clean assembleDebug`
- [ ] Debug APK installs and runs on emulator
- [ ] No new build warnings
- [ ] Native libraries build successfully (if applicable)

### Documentation
- [ ] Updated relevant documentation in `/docs`
- [ ] Updated README.md (if user-facing changes)
- [ ] Added inline code comments for complex logic
- [ ] Updated module README (if applicable)

### Git
- [ ] Commits follow conventional commit format
- [ ] PR title follows format: `type(scope): description`
- [ ] PR description includes verification commands
- [ ] Branch is up-to-date with base branch
- [ ] No merge conflicts

### CI
- [ ] GitHub Actions workflow passes
- [ ] All CI checks are green

## PR Description Template

Use this template for PR descriptions:

```markdown
## Description
[Brief summary of what this PR does]

## Type of Change
- [ ] New feature
- [ ] Bug fix
- [ ] Refactoring
- [ ] Documentation
- [ ] CI/CD
- [ ] Performance improvement

## Changes Made
- [List key changes]
- [Modified files/modules]
- [Implementation details]

## Testing Performed
- [ ] Unit tests: ./gradlew test
- [ ] Manual testing on emulator (API 26)
- [ ] Manual testing on device (API 34)
- [ ] Verified native integration (if applicable)

## Verification Commands
```bash
# Build
./gradlew clean assembleDebug

# Tests
./gradlew test

# Code quality
./gradlew ktlintCheck detekt

# Complete verification
./scripts/verify_phase0.sh

# Install APK
adb install -r mobile/app/build/outputs/apk/debug/app-debug.apk
```

## Screenshots/Logs
[Add if UI changes or important log output]

## Breaking Changes
[List any breaking changes, or "None"]

## Related Issues
Closes #[issue number]
Related to #[issue number]

## Additional Notes
[Any other context reviewers should know]
```

## Reviewer Checklist

When reviewing a PR, verify:

### Code Review
- [ ] Code is readable and maintainable
- [ ] Logic is sound and efficient
- [ ] No security vulnerabilities introduced
- [ ] Error handling is appropriate
- [ ] Resources are properly managed (no leaks)
- [ ] Thread safety considered (if applicable)

### Architecture
- [ ] Changes fit overall architecture
- [ ] Module boundaries respected
- [ ] Dependencies are appropriate
- [ ] Interfaces are well-defined

### Testing
- [ ] Test coverage is adequate
- [ ] Tests are meaningful (not just mocks)
- [ ] Edge cases are tested
- [ ] Tests are deterministic

### Documentation
- [ ] Code is self-documenting or well-commented
- [ ] Public APIs are documented
- [ ] Complex algorithms explained

### Verification
- [ ] Checked out branch locally
- [ ] Built successfully: `./gradlew assembleDebug`
- [ ] Tests pass: `./gradlew test`
- [ ] Ran on emulator/device
- [ ] Verified claimed functionality

## Automated Checks (CI)

The following must pass before merge:

1. **Build** — `./gradlew clean assembleDebug`
2. **Unit Tests** — `./gradlew test`
3. **Code Formatting** — `./gradlew ktlintCheck`
4. **Static Analysis** — `./gradlew detekt`
5. **Lint** — Android Lint checks

## Merge Requirements

- [ ] At least 1 approval from code owner
- [ ] All CI checks passing
- [ ] No unresolved conversations
- [ ] Branch up-to-date with base
- [ ] No merge conflicts

## Post-Merge

After merging:

1. Delete feature branch (automated)
2. Verify develop/main branch CI passes
3. Update related issues/project boards
4. Notify team if breaking changes

## Common Rejection Reasons

PRs may be rejected for:

- Failing CI checks
- Insufficient test coverage
- Commented-out TODO code
- Undocumented breaking changes
- Merge conflicts
- Code quality issues (ktlint/detekt failures)
- Missing documentation updates
- Half-implemented features

## Tips for Fast Review

- Keep PRs focused and small (<500 lines)
- Write clear PR descriptions
- Respond promptly to feedback
- Use draft PRs for work-in-progress
- Request specific reviewers
- Add screenshots for UI changes
- Link related issues
