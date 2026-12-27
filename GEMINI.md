# ChessNovice Engine

## Build & Test Commands
The Maven project lives under `engine/`, not the repository root. Run from the repo root with `-f engine/pom.xml` (or `cd engine`).

- Compile: `mvn -f engine/pom.xml compile`
- Package (shaded uber-JAR): `mvn -f engine/pom.xml package`
  - Uses `maven-shade-plugin:1.7.1` with main class `chessnovice.engine.main.Novice`.
  - Produces `engine/target/engine-0.0.1-SNAPSHOT.jar` (note: `engine/src/main/resources/ChessNoviceR0.03.bat` invokes `java -jar ChessNovice.jar`, so rename/copy if using the `.bat` launcher).
  - `engine/dependency-reduced-pom.xml` is committed from shade packaging.
- Full test suite: `mvn -f engine/pom.xml test`
- Single test class: `mvn -f engine/pom.xml test -Dtest=BoardTest` (or `-Dtest=EngineTest`)

## Tech Stack & Conventions
- **Build tool**: Maven (`chessnovice:engine:0.0.1-SNAPSHOT`, `jar`).
- **Java version**: Not specified in `engine/pom.xml` (no `maven-compiler-plugin` source/target configured). Uses diamond operator `<>` and `System.lineSeparator()`, so Java 7+ is required.
- **Test framework**: JUnit `3.8.1` (`junit.framework.TestCase` style, not annotations).
- **Dependencies**: `org.slf4j:slf4j-api:1.6.6`, `org.slf4j:slf4j-log4j12:1.6.6`.
- **Encoding & line endings**: `UTF-8` (`project.build.sourceEncoding`); source files use CRLF (`\r\n`).
- **Logging**: Configured in `engine/src/main/resources/log4j.xml` to write `INFO` (`chessnovice.engine`) / `ERROR` (root) to `novice.log` in the working directory.
- **Pitfalls**:
  - Call `Board.initializeStatic()` before `new Board()` when starting from the default position (done by `Engine.newGame()`, `GUIThread`, `MinMaxEngine` static block, and tests).
  - `ZobristKeyGenerator` is an unused stub whose static loop uses `pieceIndex <= 6` on a `new long[6][2][8][8]` array (`ArrayIndexOutOfBoundsException` if loaded).
  - `Engine` and `MinMaxEngine` hold mutable static state (not thread-safe for concurrent games).

## Guidelines
- Follow a modular architecture.
- Create tests for new functionality and bug fixes.

## Engine Architecture
- **Board representation**: 8×8 `Piece[][]` mailbox (`Board`), plus piece lists (`whitePieces`, `blackPieces`), `moveHistory`, castling flags, and halfmove/fullmove counters.
- **Move generation**: Pseudo-legal move generation in `MoveGenerator` (ranks/files/diagonals, knight, king with castling checks, pawn with promotions & en passant). Moves are roughly ordered: captures (pawn, minor, major) before quiet moves.
- **Search**: `Engine` uses iterative deepening negamax alpha-beta (`alphaBeta`) with PV move ordering (`globalPvMoves`), time-based abort (`SearchStoppedException`), and quiescence search (`quiescentSearch`, `qply=5`). Legality (leaving king in check) is detected by allowing king capture at the next ply (`INVALID`/`INFINITY`). `MinMaxEngine` is a legacy static minimax implementation. No transposition table is wired up.
- **Evaluation**: `Engine.eval(offset)` combines material (`PieceType`), mobility (`0.03f` per pseudo-legal move diff), opening castling bonus (`±0.2f`), endgame passed-pawn rank bonuses, and small random jitter. `Evaluator` adds opening piece-development and castled king-safety adjustments at the root.
- **Protocol**: WinBoard/XBoard (CECP) over stdin/stdout (`GUIThread` spawns a `WorkerThread` per command; supports `protover`, `ping`, `new`, `force`, `go`, `setboard`, `quit`, and coordinate moves).

## File Map
- `engine/src/main/java/chessnovice/engine/board/Board.java` — 8×8 mailbox board state, FEN loader, make/undo move, check detection | Key methods: `initializeStatic`, `newGame`, `newGame(String)`, `move`, `undoMove`, `isInCheck`, `getValidMoves`, `getCaptures`, `populateMoveDetails`
- `engine/src/main/java/chessnovice/engine/board/Constants.java` — Board max index constants (`R=7`, `C=7`) | Key methods: none (constants only)
- `engine/src/main/java/chessnovice/engine/board/Move.java` — Move representation, coordinate/FEN parsing, castling/en-passant/promotion flags | Key methods: `Move(String)`, `getLongPawnMove`, `getMoveString`, `isValidMove`, `equals`
- `engine/src/main/java/chessnovice/engine/board/MoveGenerator.java` — Pseudo-legal move & capture generation with basic capture ordering | Key methods: `getValidMoves`, `getValidCaptures`, `getPawnMoves`, `getKingMoves`, `getQueenMoves`, `getRookMoves`, `getBishopMoves`, `getKnightMoves`
- `engine/src/main/java/chessnovice/engine/board/Piece.java` — Enum of 12 colored pieces (`W_PN`..`B_KG`) | Key methods: `isWhite`, `isColor`, `getPieceType`, `getPiece`
- `engine/src/main/java/chessnovice/engine/board/PiecePosition.java` — Simple `(Piece, rank, col)` value object | Key methods: `getRank`, `getCol`, `getPiece`, `equals`
- `engine/src/main/java/chessnovice/engine/board/PieceType.java` — Enum of 6 piece types with material value & index | Key methods: `getPieceValue`, `getPieceIndex`, `fromChar`
- `engine/src/main/java/chessnovice/engine/main/CECPCommand.java` — Parses incoming CECP command line into type and parameter | Key methods: `getCommand`, `getCommandParam`, `getCommandType`
- `engine/src/main/java/chessnovice/engine/main/CECPCommandType.java` — Enum of supported CECP command prefixes | Key methods: `getStartsWith`, `fromString`
- `engine/src/main/java/chessnovice/engine/main/CECPEngineCommand.java` — Outgoing CECP response wrapper (optional wait flag) | Key methods: `isWait`, `getCommand`
- `engine/src/main/java/chessnovice/engine/main/Command.java` — Empty placeholder class | Key methods: none
- `engine/src/main/java/chessnovice/engine/main/Engine.java` — Main static engine: CECP handlers, iterative deepening alpha-beta, quiescence search, eval | Key methods: `getPingResponse`, `getFeaturesCommand`, `newGame`, `setBoard`, `move`, `go`, `search`, `alphaBeta`, `quiescentSearch`, `eval`, `getEngineMove`
- `engine/src/main/java/chessnovice/engine/main/Evaluator.java` — Opening development and castled king-safety heuristic bonuses/penalties | Key methods: `getOpeningPositionEval`, `getkingSafetyEval`, `getOpeningMoveEval`
- `engine/src/main/java/chessnovice/engine/main/GUIThread.java` — Reads CECP commands from `System.in` and dispatches to `WorkerThread` | Key methods: `run`
- `engine/src/main/java/chessnovice/engine/main/MinMaxEngine.java` — Legacy static minimax search engine (unused by `WorkerThread`) | Key methods: `newGame`, `setBoard`, `move`, `go`, `search`, `eval`, `getBestMove`
- `engine/src/main/java/chessnovice/engine/main/Novice.java` — Application entry point; starts `GUIThread` | Key methods: `main`
- `engine/src/main/java/chessnovice/engine/main/SearchStoppedException.java` — Runtime exception thrown to abort search on timeout | Key methods: none
- `engine/src/main/java/chessnovice/engine/main/WorkerThread.java` — Executes a single `CECPCommand` against `Engine` and prints replies | Key methods: `run`
- `engine/src/main/java/chessnovice/engine/main/ZobristKeyGenerator.java` — Unused Zobrist key array stub (has off-by-one loop bug) | Key methods: none
- `engine/src/test/java/chessnovice/engine/board/BoardTest.java` — JUnit 3 unit tests for `Board` make/unmake, castling, en passant, promotion, FEN | Key methods: `suite`, `testMakeUnMake`, `testCapturedPieceList` (and other `test*` methods)
- `engine/src/test/java/chessnovice/engine/main/EngineTest.java` — JUnit 3 unit tests for `Engine` search, stalemate, mate, PV, castling | Key methods: `testStalemate`, `testKingInCheck`, `testBasicSearch`, `testMate`, `testMateSearch`, `testPV`, `testCastlingInSearch`, `testSearchPosition`

## Token-Saving & Map Maintenance Rules
- Consult the File Map above before running broad directory listings, file searches, or text searches.
- Only update `GEMINI.md` when a file is added, deleted, or renamed, build/test commands or dependencies change, or a class's core responsibility or public entry-point signatures change. Never update `GEMINI.md` for internal logic tweaks, constant tuning, or bug fixes.
- When making targeted edits, run only the relevant single test class rather than the full suite unless asked or the change affects shared core logic.
- For structural changes affecting multiple files, use the `update-map` skill instead of rewriting `GEMINI.md` from scratch.
