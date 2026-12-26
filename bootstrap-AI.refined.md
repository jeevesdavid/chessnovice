Scan this Java chess engine repository once and create two Markdown files to minimize token usage and prevent redundant exploration in future sessions. Do not modify any Java source or test files, and do not run the build unless needed to confirm a command.

> **Important repo context:** The Maven project lives under `engine/` (see `engine/pom.xml`), not at the repository root. Verify all commands, Java version, dependencies, and architecture directly from the files—do not guess.

1. Create `GEMINI.md` at the repository root (target under 120 lines so it stays compact in context):
   - **Build & Test Commands**: Exact CLI commands (using `-f engine/pom.xml` or noting `cd engine`) to compile, package (note if shaded/uber-JAR is produced, since `dependency-reduced-pom.xml` exists), run the full test suite, and run a single test class (e.g., `-Dtest=ClassName`).
   - **Tech Stack & Conventions**: Java version, build tool, test framework, and key external dependencies from `engine/pom.xml`. Include any critical repo conventions or pitfalls (e.g., encoding, platform-specific line endings, or non-obvious entry points).
   - **Engine Architecture**: Concise bullets covering only what actually exists in the code: board representation (e.g., bitboards, 0x88, mailbox), move generation approach, search algorithm (e.g., negamax, alpha-beta, quiescence, transposition table), evaluation components, and protocol (WinBoard/XBoard, UCI, or CLI).
   - **File Map**: One compact bullet per Java source and test file (21 files total) formatted as:
     `- engine/src/.../FileName.java — <1-line responsibility> | Key methods: <public/core entry points only>`
     If the codebase ever grows large enough to exceed 120 lines, group trivial DTOs/test helpers under a single package bullet rather than truncating core engine files.
   - **Token-Saving & Map Maintenance Rules**: Include these rules at the bottom of `GEMINI.md`:
     - Consult the File Map above before running broad directory listings, file searches, or text searches.
     - Only update `GEMINI.md` when a file is added, deleted, or renamed, build/test commands or dependencies change, or a class's core responsibility or public entry-point signatures change. Never update `GEMINI.md` for internal logic tweaks, constant tuning, or bug fixes.
     - When making targeted edits, run only the relevant single test class rather than the full suite unless asked or the change affects shared core logic.
     - For structural changes affecting multiple files, use the `update-map` skill instead of rewriting `GEMINI.md` from scratch.

2. Create `.agents/skills/update-map/SKILL.md` (modern Antigravity skill format; replaces the legacy `.agents/workflows/` directory) with valid YAML frontmatter:
   ```yaml
   ---
   name: update-map
   description: Refresh GEMINI.md file map after structural code changes (added, deleted, renamed, or refactored files).
   ---
   ```
   Containing a concise 3-step procedure:
   - Step 1: Identify structural changes using `git status` and `git diff --name-status` (or compare against recent commits / the current File Map if changes are already committed) to find added, renamed, deleted, or signature-changed Java files and any `engine/pom.xml` changes.
   - Step 2: Patch only the affected lines in `GEMINI.md` while keeping the entire file concise (target under 120 lines). Do not re-read unchanged files.
   - Step 3: Output a 1-line summary of what changed in `GEMINI.md` (or state that no update was needed).

After creating both files, confirm their exact paths, total line counts, and note any ambiguities or missing details found during the scan.
