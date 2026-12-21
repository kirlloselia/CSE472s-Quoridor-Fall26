# Team Roles, Ownership & Implementation TODOs (5 Members)

Every team member owns **both a core AI/algorithm component and an engineering module**, with zero overlapping source or test files.

| Member | Primary Role | AI / Algorithm Focus |
| :--- | :--- | :--- |
| **Kirllos** | Core Game Engine & Pathfinding Lead | BFS `PathFinder` & shortest-path wall pruning / jump rules |
| **George** | Classical Search & Persistence Engineer | Random, Greedy, Minimax, Alpha-Beta + ID + 2s budget |
| **Ahmed** | Search Optimizations & Controller Engineer | Zobrist Hashing, Transposition Table, Move Ordering, Opening Book |
| **Andro** | Heuristic Evaluation & JavaFX GUI Engineer | 5-Feature Linear Heuristic & Weight Tuning |
| **Mark** | MCTS & Experiments Lead | Monte Carlo Tree Search (UCT) & Benchmarking Suite |

---

## Kirllos — Core Game Engine & Pathfinding Lead
**Owned Packages:** `com.quoridor.model`, `com.quoridor.rules`
**Owned Tests:** `BoardAndStateTest`, `PathFinderTest`, `MoveValidatorTest`, `FourPlayerAndCustomConfigTest`

### Files & Responsibilities
- `model/Wall.java`, `Position.java`, `Orientation.java`, `GameMode.java`, `PlayerId.java`: Canonical coordinates & wall conflict rules.
- `model/Move.java`: Compact Java 21 `record` representing pawn moves and wall placements (`pawnMove`, `wallPlacement`).
- `model/Player.java`: Position, `wallsRemaining`, `moveTo`, `decrementWalls`, `incrementWalls`, and defensive `copy()`.
- `model/GameConfig.java`: Validation (`boardSize >= 5 && boardSize % 2 == 1`, `playerCount == 2 || playerCount == 4`, `wallsPerPlayer >= 0`, `startingPlayerIndex`).
- `model/Board.java`: Wall storage, O(1) conflict checks (`hasWallConflict`), primitive edge checks (`canMoveUp/Down/Left/Right`), `isBlockedBetween` delegating to them, and deep `copy()`.
- `model/GameState.java`: Initial 2P/4P setup, configurable `startingPlayerIndex`, `applyMove`, in-place `undoMove`, terminal detection, and deep `copy()`.
- `rules/PathFinder.java`: Standard BFS shortest-path length and path reconstruction for `P1`–`P4` and any odd `boardSize`.
- `rules/MoveValidator.java`: Orthogonal movement, straight/diagonal jumping (including 4P collisions), wall validation, shortest-path intersection shortcut before BFS, and masked wall generation (`getLegalWallsInMask`).

### Kirllos Checklist
- [x] Complete `model/*` (`Board`, `GameState`, `GameConfig`, `Move` record, `Player`, `Wall`)
- [x] Complete BFS `PathFinder` & `MoveValidator` (jumps, walls, path rule, 4P & custom sizes)
- [x] Pass all 4 test classes in `model/` and `rules/`

---

## George — Classical Search & Persistence Engineer
**Owned Packages:** `com.quoridor.ai`, `com.quoridor.persistence`
**Owned Tests:** `EasyAndMediumAITest`, `HardAITest`, `SaveLoadTest`

### Files & Responsibilities
- `ai/AIPlayer.java`, `AILevel.java`, `SearchStats.java`, `TimeBudget.java`: Core AI contracts and 2-second deadline timer.
- `ai/RandomAI.java` & `ai/GreedyAI.java`: Baseline Easy AI agents (uniform random legal move / BFS shortest-path follower).
- `ai/MinimaxAI.java`: Fixed-depth Minimax (`depth = 3`, NO alpha-beta pruning) using `EvaluationWeights.defaults()`, `MoveOrderer` candidate wall filtering, shuffled tie-breaking, 1-ply win shortcut, and in-place make/unmake.
- `ai/HardAI.java`: Minimax + Alpha-Beta Pruning + Iterative Deepening strictly inside `TimeBudget` (`2000ms` with scaled `120ms` safety buffer), branching-factor early stop (`remainingMs < iterMs * 3`), 6-ply 0-walls endgame cap, in-place make/unmake, and optional hooks for `MoveOrderer`, `TranspositionTable`, `ZobristHash`, and `OpeningBook` (2 constructors + `withBonusOptimizations(long)` + `fixedDepthAlphaBeta`).
- `persistence/SaveData.java`, `GameSerializer.java`, `SaveLoadManager.java`: Bonus Gson JSON serialization/deserialization (including `startingPlayerIndex`) with schema validation and clear error handling.

### George Checklist
- [x] Complete `RandomAI`, `GreedyAI`, `MinimaxAI` (d=3), and `HardAI` (Alpha-Beta + ID + 2s budget)
- [x] Complete `SaveData`, `GameSerializer`, and `SaveLoadManager`
- [x] Pass `EasyAndMediumAITest`, `HardAITest`, and `SaveLoadTest`

---

## Ahmed — Search Optimizations & Controller Engineer
**Owned Packages:** `com.quoridor.ai.advanced` *(except `MctsAI.java`)*, `com.quoridor.controller`
**Owned Tests:** `TranspositionTableTest`, `MoveOrdererTest`, `UndoRedoManagerTest`, `GameControllerTest`

### Files & Responsibilities
- `ai/advanced/ZobristHash.java`: Deterministic 64-bit Zobrist hashing (`computeHash`) supporting up to `11×11` boards and `20` walls/player.
- `ai/advanced/TranspositionTable.java`: Fixed-size hash table (`2^18` slots) storing `EXACT`, `LOWER_BOUND`, and `UPPER_BOUND` entries + best move for PV ordering.
- `ai/advanced/MoveOrderer.java`: Orders PV/TT move, winning goal steps, killer moves, advancing pawns, and walls near the closest opponent; unified radius-1 `buildRelevanceMask(...)` & `filterRelevantWalls(...)`.
- `ai/advanced/OpeningBook.java`: Curated 9×9 center-race openings for the first 6 plies in 2P and rounds 1–2 in 4P.
- `controller/UndoRedoManager.java`: Bonus Undo/Redo stacks of deep-copied `GameState` snapshots.
- `controller/GameEventListener.java` & `GameController.java`: Async single-thread AI execution (`2000ms` in 2P, `1000ms` in 4P, `350ms` multi-AI visual pacing, `sessionId` stale-result guard), thread-safe `isWallLegalForCurrentHuman(...)`, unified `applyHistoryStep` Undo/Redo, Reset, New Game, Save/Load, and `shutdown()`.

### Ahmed Checklist
- [x] Complete `ZobristHash`, `TranspositionTable`, `MoveOrderer`, and `OpeningBook`
- [x] Complete `UndoRedoManager` and `GameController` (2P, 4P, AI-first, asymmetric AIvAI)
- [x] Pass `TranspositionTableTest`, `MoveOrdererTest`, `UndoRedoManagerTest`, and `GameControllerTest`

---

## Andro — Heuristic Evaluation & JavaFX GUI Engineer
**Owned Packages:** `com.quoridor.ai.eval`, `com.quoridor.ui`, `src/main/java/com/quoridor/Main.java`, `src/main/resources/styles/theme.css`
**Owned Tests:** `EvaluationFunctionTest`, `BoardCoordinateMapperTest`

### Files & Responsibilities
- `ai/eval/EvaluationFunction.java`: Heuristic scoring contract used by `MinimaxAI`, `HardAI`, and `MctsAI`.
- `ai/eval/EvaluationWeights.java`: Immutable weight record providing `defaults()` (`10.0, 6.0, 0.5, 2.0, 2.0`) plus `withPathDiffWeight` / `withWallDiffWeight`.
- `ai/eval/HeuristicEvaluator.java`: Clean 5-feature linear formula comparing against the closest opponent (works for both 2P and 4P): `pathDiff * 10.0 + wallDiff * 6.0 + mobilityDiff * 0.5 + progressDiff * 2.0 + jumpBonus * 2.0`, terminal `±(100_000 - turnCount)`, plus `explainEvaluation(...)` breakdown for the report.
- `ui/BoardCoordinateMapper.java`: Pure geometric pixel ↔ cell / wall mapping (unified `nearestGapIndex` helper) for odd board sizes `5, 7, 9, 11`.
- `ui/BoardCanvas.java`: Board rendering, goal accents, legal-move highlights, placed walls, mouse hover preview (green/red via `GameController.isWallLegalForCurrentHuman`), 2P/4P pawns, right-click/`R` rotation.
- `ui/HudPanel.java`: Turn banner, per-player AI labels & wall counters, AI stats, status log, action buttons (`equalRow` helper).
- `ui/SetupDialog.java`: Modal dialog for all game modes (`HvH`, `HvAI`, asymmetric P1 vs P2 `AIvAI`, 4P `0–4` AI via `LineupOption` record), First Turn, board size (`5–11`), and wall count (`0–20`).
- `ui/MainWindow.java`, `QuoridorApp.java`, `Main.java`, & `theme.css`: Startup **New Game / Load Game** menu, mouse gameplay + basic action shortcuts (`1`/`2`, `R`, `Ctrl+Z/Y/S/O/N/R`), shared `createJsonChooser`, `Platform.runLater(...)`.

### Andro Checklist
- [x] Complete `EvaluationFunction`, `EvaluationWeights`, and `HeuristicEvaluator` (+ weight rationale for report)
- [x] Complete `BoardCoordinateMapper`, `BoardCanvas`, `HudPanel`, `SetupDialog`, `MainWindow`, `QuoridorApp`, `theme.css`
- [x] Pass `EvaluationFunctionTest` and `BoardCoordinateMapperTest`
- [ ] Capture clean UI screenshots for `README.md` and the Report

---

## Mark — MCTS & Experiments Lead
**Owned Packages:** `com.quoridor.ai.advanced.MctsAI`, `com.quoridor.experiments`
**Owned Tests:** `MctsAITest`, `ExperimentSuiteTest`

### Files & Responsibilities
- `ai/advanced/MctsAI.java`: Bonus Monte Carlo Tree Search (UCT selection, shuffled expansion, 16-ply shortest-path-biased rollout, unified 2P/4P backpropagation within `TimeBudget` + scaled `120ms` safety buffer).
- `experiments/MatchResult.java` & `MatchSimulator.java`: Alternating-side matches (`aIsP1 = g % 2 == 0`), `DEFAULT_MAX_PLIES = 200` draw cap, thread-isolated parallel series, `PlayerStats` + `SeriesSummary` helper (`summarizeSeries`), and real wall-clock `MaxMoveMs` tracking.
- `experiments/Benchmarks.java`: Consolidates `runPruning` (20 deterministic positions, `seed = 12345L`), `runDepth` (Hard AI avg/min/max depth & real `maxTimeMs <= 2000ms`), `runWeightSensitivity` (`depth = 2` position + `explainEvaluation`), and `runBonus` (plain `HardAI` vs `HardAI+Bonus` & `MctsAI`, default `10` alternating games).
- `experiments/CsvExporter.java` & `ExperimentRunner.java`: CLI runner (`all`, `winrates`, `pruning`, `depth`, `weights`, `bonus [games]`, `--threads=N`), auto-sizing worker threads to `~75%` host cores.
- **QA, Docs & Demo Coordination:** Verify end-to-end integration, generate CSVs & PNG charts (`scripts/GenerateCharts.java`), and coordinate final report PDF and demo video.

### Mark Checklist
- [x] Complete `MctsAI` and all 5 experiment runners + `CsvExporter`
- [x] Pass `MctsAITest` and `ExperimentSuiteTest`
- [ ] Run final `mvn clean test exec:java "-Dexec.args=all"`, regenerate charts, and finalize Report PDF + Demo Video
