# Team Roles, Ownership & Implementation TODOs (5 Members)

| Member | Primary Role |
| :--- | :--- |
| **Kirllos** | Core Game Engine & Rules Architect |
| **George** | Core AI Search & Evaluation Engineer |
| **Ahmed** | Advanced AI Innovations Engineer |
| **Andro** | JavaFX GUI & Save/Load Persistence Engineer |
| **Mark** | Controller, Undo/Redo & Experiments Lead |

---

## Kirllos — Core Game Engine & Rules Architect
**Owned Packages:** `com.quoridor.model`, `com.quoridor.rules`
**Owned Tests:** `BoardAndStateTest`, `PathFinderTest`, `MoveValidatorTest`, `FourPlayerAndCustomConfigTest`

### Files & Responsibilities
- `model/Wall.java`: Implement `conflictsWith(Wall other)`.
- `model/Player.java`: Implement `moveTo(Position)`, `decrementWalls()`, `incrementWalls()`, and defensive `copy()`.
- `model/GameConfig.java`: Implement validation (`boardSize >= 5 && boardSize % 2 == 1`, `playerCount == 2 || playerCount == 4`, `wallsPerPlayer >= 0`, `startingPlayerIndex`).
- `model/Board.java`: Implement wall storage, edge blocking queries (`isBlockedBetween`, primitive `canMoveUp/Down/Left/Right`), O(1) conflict checks (`hasWallConflict`), bounds checks, and deep `copy()`.
- `model/GameState.java`: Implement initial player setup (2P & 4P, configurable `startingPlayerIndex`), turn cycling (`applyMove`, in-place `undoMove`), terminal detection, and deep `copy()`.
- `rules/PathFinder.java`: Implement reusable scratch-buffer BFS shortest-path length and path reconstruction (`positionOf` cache) for any `PlayerId` (`P1`–`P4`) and any odd `boardSize`.
- `rules/MoveValidator.java`:
  - Orthogonal pawn movement.
  - Straight jump over adjacent opponent pawn.
  - Diagonal jump around opponent when straight jump is blocked by a wall, board edge, or a third pawn in 4-player mode.
  - Wall placement validation: remaining walls `> 0`, in-bounds, no overlap/cross, and `PathFinder.allPlayersHavePath(...)` after tentative wall placement (plus masked wall generation `getLegalWallsInMask` and fast `countLegalPawnMoves`).
  - Descriptive invalid-move error messages for the UI.

### Kirllos Checklist
- [ ] Complete `Wall.conflictsWith`, `Player`, `GameConfig`, `Board`, `GameState`
- [ ] Complete `PathFinder` (BFS shortest path + `allPlayersHavePath`)
- [ ] Complete `MoveValidator` (including all straight & diagonal jump edge cases)
- [ ] Support 4-player mode & custom board sizes (`5`, `7`, `9`, `11`)
- [ ] Enable & pass all JUnit tests in `model/` and `rules/`

---

## George — Core AI Search & Evaluation Engineer
**Owned Packages:** `com.quoridor.ai`, `com.quoridor.ai.eval`
**Owned Tests:** `EvaluationFunctionTest`, `EasyAndMediumAITest`, `HardAITest`

### Files & Responsibilities
- `ai/RandomAI.java`: Select a uniformly random legal move from `MoveValidator.getLegalMoves(state)`.
- `ai/GreedyAI.java`: Use `PathFinder.shortestPath(state, me)` to step along the shortest path (fallback to legal pawn move if needed).
- `ai/eval/EvaluationWeights.java`: Define immutable weight records, providing `defaults()` (`10.0, 6.0, 0.5, 2.0, 2.0`) plus `withPathDiffWeight(...)` / `withWallDiffWeight(...)`.
- `ai/eval/HeuristicEvaluator.java`:
  - Terminal scores (`+WIN_SCORE` / `-WIN_SCORE` adjusted by ply).
  - Shortest-path length difference (`opponentShortestPath - myShortestPath`) with diminishing returns above large leads so reserve walls are preserved.
  - Remaining walls difference plus diminishing `sqrt` wall reserve, endgame urgency, and tight-race endgame tempo.
  - Mobility, progress toward goal, and jump opportunity features.
  - `explainEvaluation(...)` breakdown string for the report.
- `ai/MinimaxAI.java`: Fixed-depth Minimax (`depth = 3`, NO alpha-beta pruning) using `HeuristicEvaluator` (`EvaluationWeights.defaults()`), `MoveOrderer` candidate wall filtering, and in-place make/unmake while tracking `nodesVisited` and `timeElapsedMs`.
- `ai/HardAI.java`:
  - Minimax + Alpha-Beta Pruning + Iterative Deepening (depth `1, 2, 3, ...`) strictly inside `TimeBudget` (default `2000ms` with a scaled `120ms` safety buffer), using make/unmake, Aspiration Windows, PVS, and conservative LMR.
  - Must never return an illegal move (track best completed-depth move; fall back to first legal move if interrupted at depth 1).
  - Integrate optional hooks for Ahmed's `MoveOrderer`, `TranspositionTable`, `ZobristHash`, and `OpeningBook`.

### George Checklist
- [ ] Complete `RandomAI` and `GreedyAI`
- [ ] Design & implement `HeuristicEvaluator` + tune `EvaluationWeights`
- [ ] Complete `MinimaxAI` (depth ≥ 3)
- [ ] Complete `HardAI` (Alpha-Beta + Iterative Deepening + 2s `TimeBudget`)
- [ ] Document evaluation features & weight rationale for the report
- [ ] Enable & pass all JUnit tests in `ai/`

---

## Ahmed — Advanced AI Innovations Engineer
**Owned Packages:** `com.quoridor.ai.advanced`
**Owned Tests:** `TranspositionTableTest`, `MoveOrdererTest`, `MctsAITest`

### Files & Responsibilities
- `ai/advanced/ZobristHash.java`: 64-bit Zobrist hashing with full-state computation and O(1) incremental XOR updates for pawn moves and walls.
- `ai/advanced/TranspositionTable.java`: Fixed-size bitmask-indexed hash table storing `EXACT`, `LOWER_BOUND`, and `UPPER_BOUND` entries + best move for PV ordering (and zero-allocation `probeEntry`).
- `ai/advanced/MoveOrderer.java`:
  - Prioritize TT/PV move, goal steps, killer moves, history heuristic, and walls that cut the opponent's active shortest path.
  - Implement `buildRelevanceMask(...)`, `generateCandidateMoves(...)`, `filterRelevantWalls(...)`, and 4-player focused candidate/opponent filtering (`filterFourPlayerOpponentMoves`) to cut branching factor safely.
- `ai/advanced/OpeningBook.java`: Curated 9×9 center-race opening moves for the first 6 plies in 2-player mode and rounds 1–2 in 4-player mode when no walls have been placed yet.
- `ai/advanced/MctsAI.java`: Bonus Monte Carlo Tree Search (UCT selection, ordered expansion, guided playout, 2P & 4P backpropagation within `TimeBudget` using a scaled `120ms` safety buffer).

### Ahmed Checklist
- [ ] Complete `ZobristHash` & `TranspositionTable`
- [ ] Complete `MoveOrderer` & `OpeningBook` (2P & 4P)
- [ ] Complete `MctsAI` (2P & 4P)
- [ ] Enable & pass all JUnit tests in `ai/advanced/`

---

## Andro — JavaFX GUI & Save/Load Persistence Engineer
**Owned Packages:** `com.quoridor.ui`, `com.quoridor.persistence`, `src/main/java/com/quoridor/Main.java`, `src/main/resources/styles/theme.css`
**Owned Tests:** `BoardCoordinateMapperTest`, `SaveLoadTest`

### Files & Responsibilities
- `ui/BoardCoordinateMapper.java`: Pure geometric mapping between pixel coordinates and board squares / wall slots (works for any odd `boardSize` `5, 7, 9, 11`).
- `ui/BoardCanvas.java`:
  - Draw board grid, goal line accents, placed walls, and pawns (2P & 4P distinct colors).
  - Highlight legal pawn moves for the active human player.
  - Hover and keyboard-cursor preview (`moveWallCursor`, `ensureWallCursorVisible`, `confirmHoveredWall`) for walls (green if legal, red if illegal via `GameController.isWallLegalForCurrentHuman(...)`) and click-to-move / click-to-place-wall.
  - Right-click or `R` key toggles wall orientation (`HORIZONTAL` ↔ `VERTICAL`).
- `ui/HudPanel.java`: Active turn banner, wall counters for 2P/4P with per-player AI difficulty labels (`Random`/`Greedy`/`Medium`/`Hard`/`MCTS`), AI thinking indicator + last `SearchStats` display, status/error message log, Move/Wall toggle, Rotate, Undo, Redo, Save, Load, New Game, Reset buttons with shortcut hints.
- `ui/SetupDialog.java`: Modal dialog for choosing `GameMode`, AI level (`Easy Random`, `Easy Greedy`, `Medium`, `Hard`, `Bonus MCTS` — including separate P1 vs P2 AI levels in Computer vs Computer mode), 4-Player Human/AI lineup (`1H vs 3AI`, `2H vs 2AI`, `3H vs 1AI`, `4 Human`, `0H vs 4AI`), First Turn (`Player 1 (P1)` / `AI / Player 2`), custom board size (`5`, `7`, `9`, `11`), and custom wall count (`0–20`).
- `ui/MainWindow.java`, `ui/QuoridorApp.java`, `Main.java`, & `styles/theme.css`: Wire everything to `GameController`, present the startup **New Game / Load Game** menu (`showStartupMenu`), register full keyboard controls (WASD/Arrows + diagonal `Q`/`E`/`Z`/`C`, wall cursor + `Enter`/`Space`, mode/Ctrl shortcuts), ensure all listener updates run on `Platform.runLater`, polish visual aesthetic.
- `persistence/SaveData.java`, `persistence/GameSerializer.java`, & `persistence/SaveLoadManager.java`: Serialize/deserialize `SaveData` (including `startingPlayerIndex`) to JSON files using `Gson` with schema validation and clear error handling.

### Andro Checklist
- [ ] Implement `BoardCoordinateMapper` & pass `BoardCoordinateMapperTest`
- [ ] Implement `BoardCanvas` rendering, move highlighting, and wall hover previews
- [ ] Implement `HudPanel` & `SetupDialog` (including custom board size / wall count / 4P / First Turn selector)
- [ ] Wire `MainWindow` + keyboard shortcuts + `theme.css`
- [ ] Implement `SaveData`, `GameSerializer`, & `SaveLoadManager` & pass `SaveLoadTest`
- [ ] Capture clean UI screenshots for `README.md` and the Report

---

## Mark — Controller, Undo/Redo & Experiments Lead
**Owned Packages:** `com.quoridor.controller`, `com.quoridor.experiments`
**Owned Tests:** `UndoRedoManagerTest`, `GameControllerTest`, `ExperimentSuiteTest`

### Files & Responsibilities
- `controller/UndoRedoManager.java`: Maintain `undoStack` and `redoStack` of deep-copied `GameState` snapshots; clear `redoStack` on new move.
- `controller/GameController.java`:
  - Validate and apply human moves via `MoveValidator` and provide thread-safe wall-hover checks (`isWallLegalForCurrentHuman(...)`).
  - Dispatch AI turns asynchronously via single-thread `ExecutorService` using `state.copy()` (`2000ms` budget in 2P; `1000ms` per AI turn in 4P; `DEFAULT_MULTI_AI_STEP_MS = 350ms` minimum visual step pacing in multi-AI matches), with a `sessionId` counter to discard stale results after resets/undos, and trigger immediate AI opening turns when AI starts first.
  - Handle Undo/Redo cleanly (in HvAI mode, undo back to the human's turn so it is the human's turn again).
  - Handle Reset, New Game, Save, Load, and `shutdown()`.
  - Notify all `GameEventListener` observers cleanly.
- `experiments/*`:
  - `MatchResult` & `MatchSimulator`: Run alternating-side matches (`g % 2 == 0`, verified with `countGamesAsP1For`), enforce `DEFAULT_MAX_PLIES = 200` draw cap, run thread-isolated parallel series via `IntFunction` factories, and record wall-clock per-move maximum times (`p1MaxTimeMs`, `p2MaxTimeMs`, `maxMoveTimeMsFor`) for `Easy vs Medium`, `Easy vs Hard`, `Medium vs Hard`, `Hard vs Random >= 90%`, and `Hard vs Greedy >= 70%`.
  - `PruningBenchmark`: Compare `MinimaxAI` vs `HardAI` (fixed depth, alpha-beta) nodes searched on ≥ 20 deterministic positions (`seed = 12345L`).
  - `DepthBenchmark`: Measure Hard AI average/min/max depth and real maximum move time (`maxTimeMs <= 2000ms`) across 20 positions.
  - `WeightSensitivityExperiment`: Construct a concrete mid-game position, log/export exact `BoardPosition`, and show that changing weights changes the AI's move.
  - `BonusAIBenchmark`: Compare plain Alpha-Beta vs TT + MoveOrderer + OpeningBook and vs MCTS with alternating sides, `MaxMoveMs` columns, optional custom game count (`bonus [games]`), host-scaled worker threads, and UCT tree-depth clarification.
  - `CsvExporter` & `ExperimentRunner`: Support CLI modes (`all`, `winrates`, `pruning`, `depth`, `weights`, `bonus [games]`), auto-size worker threads to host CPU/heap (`resolveWorkerThreads`: `~75%` cores, overridable via `--threads=N` or `-Dquoridor.threads=N`), log reproducibility parameters (`randomBaseSeed=42`, `positionSeed=12345`, `plyCap=200`), and export clean CSVs (including `MaxMoveMs` columns) to `experiments_output/`.
- **QA, Docs & Demo Coordination:**
  - Verify end-to-end integration between UI, Controller, Rules, and AI.
  - Coordinate final `README.md`, 6–10 page PDF report, and 3–5 minute demo video.

### Mark Checklist
- [ ] Implement `UndoRedoManager` & pass `UndoRedoManagerTest`
- [ ] Implement `GameController` (sync + async AI execution, 2P & 4P pacing, AI-first start) & pass `GameControllerTest`
- [ ] Complete all 5 experiment runners & `CsvExporter` & pass `ExperimentSuiteTest`
- [ ] Run full benchmarks and generate CSVs & charts for the report
- [ ] Perform full integration QA across 2P, 4P, custom sizes, Save/Load, Undo/Redo
- [ ] Coordinate Demo Video recording & final Report PDF assembly

---
