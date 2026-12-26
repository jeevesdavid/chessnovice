---
name: update-map
description: Refresh GEMINI.md file map after structural code changes (added, deleted, renamed, or refactored files).
---

# Update Map

1. **Identify structural changes**: Run `git status` and `git diff --name-status` (or compare against recent commits / the current File Map if changes are already committed) to find added, renamed, deleted, or signature-changed Java files and any `engine/pom.xml` changes.
2. **Patch `GEMINI.md`**: Edit only the affected lines in `GEMINI.md` while keeping the entire file concise (target under 120 lines). Do not re-read unchanged files.
3. **Summarize**: Output a 1-line summary of what changed in `GEMINI.md` (or state that no update was needed).
