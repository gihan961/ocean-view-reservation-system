# 🌿 Git Workflow Guide

**Ocean View Reservation System - Git Workflow Documentation**

---

## Table of Contents

1. [Branch Strategy](#branch-strategy)
2. [Daily Workflow](#daily-workflow)
3. [Feature Implementation](#feature-implementation)
4. [Commit Guidelines](#commit-guidelines)
5. [Pull Request Process](#pull-request-process)
6. [Merging Strategy](#merging-strategy)
7. [Release Process](#release-process)
8. [Troubleshooting](#troubleshooting)

---

## Branch Strategy

### Git Flow Model

```
main (production) ← releases only
  ↑
development (integration) ← feature PRs
  ↓
feature/auth
feature/reservation
feature/billing
```

### Branch Rules

| Branch | Protection | Owner | Merge From | Merge To |
|--------|-----------|-------|-----------|----------|
| `main` | 🔒 Protected | Release Team | `development` | (manual) |
| `development` | ⚠️ Semi-protected | Dev Lead | `feature/*` | `main` |
| `feature/*` | ❌ Unprotected | Developer | `development` | `development` |
| `hotfix/*` | ⚠️ Semi-protected | Dev Lead | `main` | `main` + `development` |

---

## Daily Workflow

### Morning - Start Your Day

```bash
# 1. Update your local branches
git checkout development
git pull origin development

# 2. Create your feature branch (if new)
git checkout -b feature/auth

# 3. Start coding!
```

### During Development - Commit Regularly

```bash
# 1. Check what changed
git status

# 2. Stage your changes
git add .
# or specific files
git add src/main/java/com/oceanview/

# 3. Commit with meaningful message
git commit -m "feat(auth): add JWT token validation

- Implement token validation in JwtAuthenticationFilter
- Add token expiration handling
- Add refresh token mechanism"

# 4. Repeat throughout the day with frequent commits
# Good: Small, focused commits
# Bad: Large commits with multiple unrelated changes
```

### End of Day - Push Your Work

```bash
# 1. Ensure tests pass
mvn test

# 2. Push your branch
git push origin feature/auth

# 3. Create/update Pull Request
# Go to GitHub and create PR (or update existing)
```

---

## Feature Implementation

### Creating a New Feature

```bash
# 1. Update development branch
git checkout development
git pull origin development

# 2. Create feature branch
git checkout -b feature/auth
# or
git switch -c feature/auth

# 3. Make changes
# Edit files...

# 4. Commit changes with meaningful messages
git add .
git commit -m "feat(auth): implement JWT token generation"

# 5. Push to remote
git push origin feature/auth
# On first push, use:
git push -u origin feature/auth
```

### Commit Pattern for Feature

```
Day 1: Setup
  commit: "feat(auth): setup authentication infrastructure"
  - Add security dependencies
  - Create security configuration classes

Day 2: Implementation
  commit: "feat(auth): implement JWT token generation"
  - Add JwtTokenProvider class
  - Implement token creation method

Day 3: Validation
  commit: "feat(auth): add token validation filter"
  - Add JwtAuthenticationFilter
  - Implement token validation logic

Day 4: Testing
  commit: "test(auth): add JWT token tests"
  - Add JwtTokenProviderTests
  - Add filter tests

Day 5: Documentation & Polish
  commit: "docs(auth): add authentication documentation"
  - Document JWT flow
  - Add API examples
  
  commit: "fix(auth): handle edge cases"
  - Handle expired tokens
  - Handle invalid tokens
```

---

## Commit Guidelines

### Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Commit Types

| Type | Usage | Example |
|------|-------|---------|
| `feat` | New feature | `feat(auth): add JWT refresh token` |
| `fix` | Bug fix | `fix(reservation): validate dates correctly` |
| `docs` | Documentation | `docs(readme): update setup guide` |
| `style` | Code style | `style(controller): format method signatures` |
| `refactor` | Code refactoring | `refactor(service): extract calculation logic` |
| `perf` | Performance | `perf(query): add database index` |
| `test` | Test changes | `test(service): add unit tests` |
| `ci` | CI/CD changes | `ci(github): setup workflows` |
| `chore` | Maintenance | `chore(deps): update Spring Boot` |

### Good Commits

```bash
# ✅ GOOD: Clear and specific
git commit -m "feat(auth): implement JWT token generation

- Add JwtTokenProvider class with token creation
- Implement token refresh mechanism
- Add configurable token expiration time
- Handles: token generation, validation, refresh"

# ✅ GOOD: Bug fix with context
git commit -m "fix(reservation): validate checkout date after checkin

- Prevent same-day check-in and check-out
- Add validation in ReservationService
- Handle edge case for midnight bookings
- Fixes issue #42"

# ✅ GOOD: Test with count
git commit -m "test(service): add ReservationService tests

- Test booking availability checking
- Test price calculation with different durations
- Test cancellation status changes
- Added: 12 test cases, 95% coverage"
```

### Bad Commits

```bash
# ❌ BAD: Vague message
git commit -m "update code"

# ❌ BAD: Too broad
git commit -m "feat: lots of changes everywhere"

# ❌ BAD: No context
git commit -m "fix: bug"

# ❌ BAD: Multiple unrelated changes
git commit -m "feat(auth): add login AND fix reservation AND update docs"
```

---

## Pull Request Process

### Creating a Pull Request

```bash
# 1. Push your branch
git push origin feature/auth

# 2. Go to GitHub
# - Click "Compare & pull request"
# - Or go to Pull Requests tab and click "New"

# 3. Fill in PR template
# - Title: "feat(auth): add JWT authentication"
# - Description: Detailed explanation
# - Link issues: "Fixes #42"
# - Choose reviewers
```

### PR Title Format

```
<type>(<scope>): <subject> [WIP]

Examples:
- "feat(auth): add JWT token generation"
- "fix(reservation): validate dates"
- "docs(readme): update setup guide"
- "[WIP] feat(auth): JWT refresh token" (work in progress)
```

### PR Description Template

```markdown
## Description
Implemented JWT token generation and validation for secure authentication.

## Type of Change
- [x] New feature (adds functionality)
- [ ] Bug fix
- [ ] Documentation update

## Related Issue
Fixes #42

## Changes Made
- Add JwtTokenProvider class
- Implement token creation and validation
- Add token refresh mechanism
- Add comprehensive tests

## Testing
- [x] All tests pass: `mvn test`
- [x] Coverage > 85%
- [x] Manual testing completed

## Checklist
- [x] Code follows style guidelines
- [x] Tests added/updated
- [x] Documentation updated
- [x] No merge commits
```

### Reviewing a Pull Request

```bash
# Pull down PR locally to test
git fetch origin pull/123/head:review-pr-123
git checkout review-pr-123

# Test the code
mvn clean test

# Check code coverage
mvn jacoco:report

# Review changes
git log origin/development..HEAD
git diff origin/development...HEAD
```

---

## Merging Strategy

### Merging to Development

```bash
# Option 1: Squash and Merge (Recommended for features)
# GitHub UI: "Squash and merge"
# Result: One clean commit in development

# Option 2: Create a Merge Commit
# GitHub UI: "Create a merge commit"
# Result: Preserves feature branch history

# Option 3: Rebase and Merge
# GitHub UI: "Rebase and merge"
# Result: Linear commit history
```

### Local Merge (if needed)

```bash
# 1. Update development
git checkout development
git pull origin development

# 2. Merge feature branch
git merge feature/auth
# or with squash
git merge --squash feature/auth

# 3. Push
git push origin development

# 4. Delete feature branch (optional)
git branch -d feature/auth
git push origin --delete feature/auth
```

---

## Release Process

### Preparing a Release

```bash
# 1. Create release branch
git checkout -b release/v1.0.0 development

# 2. Update version numbers
# - Update pom.xml: <version>1.0.0</version>
# - Update package.json: "version": "1.0.0"

# 3. Update CHANGELOG
# - Document changes
# - Document breaking changes
# - Link to issues/PRs

# 4. Commit
git commit -m "chore(release): bump version to 1.0.0"

# 5. Create tag
git tag -a v1.0.0 -m "Release version 1.0.0"

# 6. Merge to main
git checkout main
git pull origin main
git merge --no-ff release/v1.0.0
git push origin main

# 7. Merge back to development
git checkout development
git pull origin development
git merge --no-ff release/v1.0.0
git push origin development

# 8. Push tags
git push origin v1.0.0
git push origin --tags

# 9. Delete release branch
git branch -d release/v1.0.0
git push origin --delete release/v1.0.0

# 10. Create release notes on GitHub
```

---

## Troubleshooting

### Scenario 1: Accidentally Committed to Wrong Branch

```bash
# 1. Save your commit
git log --oneline -1  # Note the commit hash

# 2. Undo the commit on current branch
git reset --soft HEAD~1

# 3. Switch to correct branch
git checkout feature/auth

# 4. Apply the commit
git commit -m "your message"
```

### Scenario 2: Need to Update Branch with Latest Development

```bash
# Option 1: Merge development into feature
git checkout feature/auth
git pull origin development

# Option 2: Rebase feature on development
git checkout feature/auth
git rebase origin/development
git push origin feature/auth --force-with-lease

# If conflicts:
# 1. Resolve conflicts in editor
# 2. git add .
# 3. git rebase --continue
```

### Scenario 3: Accidentally Pushed to Main

```bash
# 1. Revert the commit
git revert HEAD
git push origin main

# 2. OR: Reset (only if no one else has pulled)
git reset --hard HEAD~1
git push origin main --force-with-lease
```

### Scenario 4: Lost Commits

```bash
# Find lost commits
git reflog

# Recover a commit
git checkout <commit-hash>

# Create branch from recovered commit
git checkout -b recovered-branch
```

### Scenario 5: Merge Conflicts

```bash
# 1. Update your branch
git pull origin development

# 2. View conflicts
git status
cat path/to/conflicted/file.java

# 3. Resolve conflicts manually
# Edit file, remove conflict markers
# <<<<<<< HEAD
# your code
# =======
# their code
# >>>>>>>

# 4. Mark as resolved
git add path/to/conflicted/file.java

# 5. Continue
git merge --continue
# or for rebase
git rebase --continue

# 6. Push
git push origin feature/auth
```

---

## Useful Commands

### View History

```bash
# See commits
git log --oneline
git log --graph --all --decorate

# See what changed
git diff
git diff main..development

# See specific commit
git show <commit-hash>
```

### Undo Changes

```bash
# Undo uncommitted changes
git checkout file.java
git restore file.java

# Undo staged changes
git reset HEAD file.java
git restore --staged file.java

# Undo last commit (keep changes)
git reset --soft HEAD~1

# Undo last commit (discard changes)
git reset --hard HEAD~1

# Undo published commit
git revert <commit-hash>
```

### Stash Changes

```bash
# Save changes temporarily
git stash save "WIP: feature auth"

# List stashed changes
git stash list

# Apply stashed changes
git stash apply
git stash apply stash@{0}

# Apply and remove
git stash pop

# Discard stash
git stash drop
```

### Branch Management

```bash
# List branches
git branch -a
git branch -vv

# Delete branch
git branch -d feature/auth
git push origin --delete feature/auth

# Rename branch
git branch -m feature/auth feature/authentication

# Checkout old branch
git checkout -
```

---

**Remember**: Good commit hygiene makes code reviews, debugging, and team collaboration much easier! 

🎉 Happy coding!

