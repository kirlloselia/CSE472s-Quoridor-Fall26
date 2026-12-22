# System Architecture & Technical Specification

This document defines the package boundaries, coordinate conventions, data contracts, threading model, and extension points so all 5 team members can implement their modules in parallel without breaking compilation or integration.

---

## 1. Layered Package Architecture

```
com.quoridor
├── Main                         # [Andro] IDE-friendly launcher delegating to QuoridorApp
├── model                        # [Kirllos] Pure immutable/copyable domain types & board state
├── rules                        # [Kirllos] PathFinder (BFS) and MoveValidator
├── ai                           # [George] AIPlayer interface, TimeBudget, Random, Greedy, Minimax, HardAI
│   ├── eval                     # [Andro] EvaluationFunction, EvaluationWeights, HeuristicEvaluator
│   └── advanced                 # [Ahmed] Bonus: ZobristHash, TranspositionTable, MoveOrderer, OpeningBook
│       └── MctsAI               # [Mark] Bonus: Monte Carlo Tree Search (UCT)
├── experiments                  # [Mark] Automated tournament and benchmark CLI
├── controller                   # [Ahmed] GameController, GameEventListener, UndoRedoManager
├── persistence                  # [George] Bonus: SaveData, GameSerializer (Gson), SaveLoadManager
└── ui                           # [Andro] JavaFX UI: QuoridorApp, MainWindow, BoardCanvas, HudPanel, SetupDialog
```

### Dependency Rules (Strict Acyclic Graph)
1. `model` depends on nothing outside Java stdlib (except `GameConfig` referencing `AILevel` and `Player` referencing `AILevel`).
2. `rules` depends only on `model`.
3. `ai.eval` depends on `model` and `rules`.
4. `ai.advanced` depends on `model`, `rules`, `ai` (`SearchStats`, `TimeBudget`, `AIPlayer`), and `ai.eval`.
5. `ai` depends on `model`, `rules`, `ai.eval`, and uses `ai.advanced` hooks (`MoveOrderer`, `TranspositionTable`, `ZobristHash`, `OpeningBook`) in `HardAI` plus candidate wall filtering (`MoveOrderer`) in `MinimaxAI`.
6. `experiments` depends on `model`, `rules`, `ai`, `ai.eval`, `ai.advanced`.
7. `persistence` depends on `model` and `ai.AILevel`.
8. `controller` depends on `model`, `rules`, `ai`, `ai.advanced` (`MctsAI`), and `persistence`.
9. `ui` depends ONLY on `controller`, `model`, `rules` (for move preview highlighting via `MoveValidator`), and `ai` (`AILevel`, `SearchStats`), and delegates live wall-hover legality checks to `GameController.isWallLegalForCurrentHuman(...)`. **The UI must never implement game rules or AI search directly.**

---

## 2. Canonical Coordinate System (CRITICAL)

Every member (`model`, `rules`, `ai`, `ui`, `persistence`) MUST adhere to this exact grid convention:

### 2.1 Board Squares `(row, col)`
- `boardSize` is an odd integer `>= 5` (default `9`).
- `0 <= row < boardSize`:
  - `row = 0` is the **Top (North)** edge.
  - `row = boardSize - 1` is the **Bottom (South)** edge.
- `0 <= col < boardSize`:
  - `col = 0` is the **Left (West)** edge.
  - `col = boardSize - 1` is the **Right (East)** edge.

### 2.2 Player Starts & Goals (`mid = boardSize / 2`)
| Player | Starting Square | Goal Condition | Used In |
| :--- | :--- | :--- | :--- |
| `P1` | `(boardSize - 1, mid)` (Bottom center) | `pos.row() == 0` (Top row) | 2P & 4P |
| `P2` | `(0, mid)` (Top center) | `pos.row() == boardSize - 1` (Bottom row) | 2P & 4P |
| `P3` | `(mid, 0)` (Left center) | `pos.col() == boardSize - 1` (Right col) | 4P only |
| `P4` | `(mid, boardSize - 1)` (Right center) | `pos.col() == 0` (Left col) | 4P only |

In 4-player mode, turns cycle sequentially by `PlayerId.index()` (`P1 → P2 → P3 → P4`). Custom wall counts support `0–20` walls per player (matching `SetupDialog` and `ZobristHash`'s `MAX_BOARD_SIZE = 11`, `MAX_WALLS_REMAINING = 20`).

### 2.3 Walls `(row, col, orientation)`
- A wall has anchor `(row, col)` where `0 <= row < boardSize - 1` and `0 <= col < boardSize - 1`.
- **`Orientation.HORIZONTAL`** at `(r, c)`:
  - Lies along the horizontal edge **between row `r` and row `r + 1`**, spanning columns `c` and `c + 1`.
  - Blocks orthogonal movement:
    - `(r, c) <-> (r + 1, c)`
    - `(r, c + 1) <-> (r + 1, c + 1)`
- **`Orientation.VERTICAL`** at `(r, c)`:
  - Lies along the vertical edge **between col `c` and col `c + 1`**, spanning rows `r` and `r + 1`.
  - Blocks orthogonal movement:
    - `(r, c) <-> (r, c + 1)`
    - `(r + 1, c) <-> (r + 1, c + 1)`

### 2.4 Wall Conflict Rules
Two walls `w1 = (r1, c1, o1)` and `w2 = (r2, c2, o2)` conflict (cannot coexist) iff:
1. **Exact duplicate or crossing at the same intersection:** `r1 == r2 && c1 == c2` (covers both same orientation overlap and perpendicular crossing `+`).
2. **Partial overlap (same orientation, shifted by 1 along wall axis):**
   - If `o1 == HORIZONTAL && o2 == HORIZONTAL`: `r1 == r2 && Math.abs(c1 - c2) == 1`.
   - If `o1 == VERTICAL && o2 == VERTICAL`: `c1 == c2 && Math.abs(r1 - r2) == 1`.

---

## 3. Turn Execution & Threading Model

Because **Hard AI** searches for up to **2.0 seconds** per move, running AI on the JavaFX Application Thread would freeze the GUI. `GameController` manages a single-thread background `ExecutorService`:

```mermaid
sequenceDiagram
    participant UI as MainWindow (FX Thread)
    participant CTRL as GameController
    participant EXEC as AI Executor Thread
    participant AI as HardAI

    UI->>CTRL: handleHumanMove(move)
    CTRL->>CTRL: Validate & applyMove, push UndoRedo
    CTRL-->>UI: Platform.runLater(onStateChanged)
    CTRL->>UI: onAIThinking(true, null)
    CTRL->>EXEC: submit(() -> ai.chooseMove(state.copy()))
    EXEC->>AI: chooseMove(snapshot)
    AI-->>EXEC: bestMove (<= 2000ms)
    EXEC->>CTRL: apply AI move on synchronized lock
    CTRL-->>UI: Platform.runLater(onAIThinking(false, stats))
    CTRL-->>UI: Platform.runLater(onStateChanged)
```

### Thread Safety Rules
- Always pass `state.copy()` to `AIPlayer.chooseMove(...)` so background search never mutates the live UI `GameState`.
- `MainWindow` wraps all `GameEventListener` callbacks in `Platform.runLater(...)` whenever not already on the JavaFX thread.
- Ignore human board clicks while `aiThinking == true` or `state.isTerminal() == true`.
- `GameController` increments an internal `sessionId` on every new game, reset, load, or undo/redo so any in-flight AI search from a prior state is silently discarded.
- `BoardCanvas` wall-hover previews call `GameController.isWallLegalForCurrentHuman(Wall)`, which validates legality on a synchronized `currentState.copy()` only while the AI worker is idle.
- Undo and Redo controls are disabled while `aiThinking == true`.
- **Multi-AI Visual Pacing:** When more than one AI participates (`AI_VS_AI` or multi-AI 4-player), `GameController` enforces a `DEFAULT_MULTI_AI_STEP_MS = 350ms` minimum delay per AI move on the background worker thread outside the controller lock so fast agents (`Easy Random` / `Easy Greedy`) animate step by step without affecting `Medium`/`Hard` or `Human vs AI` turn speed.
- **Startup & Setup Flow:** `QuoridorApp` invokes `MainWindow.showStartupMenu()` via `Platform.runLater(...)` so the user starts by choosing **New Game** (opening `SetupDialog` with asymmetric P1 vs P2 AI matchups and 4-player `0–4` AI lineups) or **Load Game**. Gameplay uses mouse clicks plus basic shortcuts (`1`/`2` mode switch, `R` rotate, `Ctrl+Z/Y/S/O/N/R`).

---

## 4. AI Search Architecture & Bonus Hooks

`HardAI` is designed with toggleable flags (`useMoveOrdering`, `useTranspositionTable`, `useOpeningBook`, `useIterativeDeepening`) so George, Ahmed, Andro, and Mark can benchmark each optimization independently:

### In-Place Make/Unmake & Fast Rules Engine
- **Make/Unmake Search:** `HardAI` and `MinimaxAI` copy `GameState` once at the root and mutate/restore a single working state using `GameState.applyMove(...)` and `GameState.undoMove(...)` (with `Player.incrementWalls()`). `HardAI` wraps `undoMove` in `try / finally` for timeout safety, while `MinimaxAI` calls it directly after each recursive call.
- **Primitive Board & Path Helpers:** `Move` is a compact Java 21 `record`. `Board` provides O(1) edge checks (`canMoveUp`, `canMoveDown`, `canMoveLeft`, `canMoveRight`, with `isBlockedBetween` delegating to them) and `hasWallConflict(r, c, orientation)`. `PathFinder` runs standard BFS shortest-path search, and `MoveValidator` uses a shortest-path intersection shortcut before running BFS during wall generation.

### HardAI Search Modes
- **Fixed-Depth Alpha-Beta (`HardAI.fixedDepthAlphaBeta(...)`):** Disables iterative deepening, move ordering, TT, and opening book so `Benchmarks.runPruning(...)` compares pure Alpha-Beta against `MinimaxAI` at identical depth.
- **Standard `HardAI` (used by GUI `AILevel.HARD`, `2000ms` in 2P / `1000ms` in 4P, and win-rate/depth benchmarks):** Minimax + Alpha-Beta + Iterative Deepening strictly within `TimeBudget` (default `2000ms` with a scaled `120ms` safety buffer stopping search near `~1880ms` minus setup time so wall-clock jitter stays `<= 2000ms`), branching-factor early stop (`remainingMs < iterMs * 3` after depth 2), a 6-ply depth cap when all players have 0 walls left, paired with `MoveOrderer` (`useMoveOrdering=true`, no TT/OpeningBook: PV move, winning goal steps, killer moves, advancing pawn moves, and walls near the closest opponent) and forced-win early stopping.
- **Enhanced Hard AI (`HardAI.withBonusOptimizations()` / `withBonusOptimizations(long)` — benchmarked in `Benchmarks.runBonus`):** Adds deterministic 64-bit `ZobristHash` keys, a `2^18`-entry `TranspositionTable` (`EXACT`, `LOWER_BOUND`, `UPPER_BOUND`), and a center-race `OpeningBook` (first 6 plies in 2-player and rounds 1–2 in 4-player), compared against plain Alpha-Beta (`useMoveOrdering=false`, no TT/Book). Also `MctsAI` uses the same scaled `120ms` safety buffer inside `2000ms` budgets (`1000ms` in 4-player mode) and caps pure pawn races (0 walls left) at `150ms`.
- **4-Player Mode Search & Pacing:** In 4-player matches, `GameController` allocates a `1000ms` per-AI turn budget so 3 consecutive AIs finish within `~3s` per round, and `GameConfig.startingPlayerIndex` lets the user start either Player 1 or AI / Player 2 first across `HUMAN_VS_AI`, `AI_VS_AI`, and mixed `FOUR_PLAYER` (`1–3` AI) lineups.

### Heuristic Evaluation (`HeuristicEvaluator`)
- **Shared Baseline Weights:** `EvaluationWeights.defaults()` (`10.0, 6.0, 0.5, 2.0, 2.0`) is used by default `MinimaxAI` (`AILevel.MEDIUM`, depth 3 with `MoveOrderer` candidate wall filtering), `HardAI`, `MctsAI`, and `Benchmarks.runPruning`.
- Clean 5-feature linear formula comparing against the closest opponent (working identically for 2-player and 4-player): `pathDiff * 10.0 + wallDiff * 6.0 + mobilityDiff * 0.5 + progressDiff * 2.0 + jumpBonus * 2.0`, plus terminal `±(WIN_SCORE - turnCount)`.

---

## 5. Experiments & Reproducibility Harness

- **Alternating Sides & Ply Cap:** `MatchSimulator` alternates starting sides via `aIsP1 = (g % 2 == 0)` (verified per series via `SeriesSummary` from `summarizeSeries(...)` / `countGamesAsP1For`), isolates parallel worker state via per-game `IntFunction<AIPlayer>` factories, caps matches at `DEFAULT_MAX_PLIES = 200` (recording unresolved games as `winner == null` draws), and tracks wall-clock per-move maximum time (`maxMoveTimeMsFor`, `<= 2000ms`).
- **Reproducibility Parameters:** `ExperimentRunner` seeds `RandomAI` deterministically per match (`42 + gameIndex`), `Benchmarks` samples 20 positions with seed `12345L` for pruning and depth benchmarks, and `MctsAI` uses rollout seed `0xC0FFEEL` (`HardAI` and `MinimaxAI` use unseeded `Random` for equal-score tie-breaking). Parallel matches auto-size worker threads to host CPU (`~75%` of logical cores, overridable via `--threads=N` or `-Dquoridor.threads=N`).
- **CLI Modes & Outputs:** Run via `mvn compile exec:java "-Dexec.args=<mode>"` (`all`, `winrates`, `pruning`, `depth`, `weights`, `bonus [games]` — default `10` bonus games, optionally with `--threads=N`). Exports `win_rates.csv`, `strength_targets.csv`, `pruning_comparison.csv`, `iterative_deepening_depth.csv`, `weight_sensitivity.csv` (with exact `BoardPosition`), and `bonus_ai_comparison.csv` under `experiments_output/`.
