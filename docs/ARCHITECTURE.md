# System Architecture & Technical Specification

This document defines the package boundaries, coordinate conventions, data contracts, threading model, and extension points so all 5 team members can implement their modules in parallel without breaking compilation or integration.

---

## 1. Layered Package Architecture

```
com.quoridor
├── Main                         # IDE-friendly launcher delegating to QuoridorApp
├── model                        # [Kirllos] Pure immutable/copyable domain types & board state
├── rules                        # [Kirllos] PathFinder (BFS/A*) and MoveValidator
├── ai                           # [George] AIPlayer interface, TimeBudget, Random, Greedy, Minimax, HardAI
│   ├── eval                     # [George] EvaluationFunction, EvaluationWeights, HeuristicEvaluator
│   └── advanced                 # [Ahmed] Bonus: ZobristHash, TranspositionTable, MoveOrderer, OpeningBook, MctsAI
├── experiments                  # [Ahmed] Automated tournament and benchmark CLI
├── controller                   # [Mark] GameController, GameEventListener, UndoRedoManager
├── persistence                  # [Mark] Bonus: SaveData, GameSerializer (Gson), SaveLoadManager
└── ui                           # [Andro] JavaFX UI: QuoridorApp, MainWindow, BoardCanvas, HudPanel, SetupDialog
```

### Dependency Rules (Strict Acyclic Graph)
1. `model` depends on nothing outside Java stdlib (except `GameConfig` referencing `AILevel` and `Player` referencing `AILevel`).
2. `rules` depends only on `model`.
3. `ai.eval` depends on `model` and `rules`.
4. `ai.advanced` depends on `model`, `rules`, `ai` (`SearchStats`, `TimeBudget`, `AIPlayer`), and `ai.eval`.
5. `ai` depends on `model`, `rules`, `ai.eval`, and optionally uses `ai.advanced` hooks in `HardAI`.
6. `experiments` depends on `model`, `rules`, `ai`, `ai.eval`, `ai.advanced`.
7. `persistence` depends on `model` and `ai.AILevel`.
8. `controller` depends on `model`, `rules`, `ai`, `persistence`.
9. `ui` depends ONLY on `controller`, `model`, `rules` (for move preview highlighting via `MoveValidator`), and `ai` (`AILevel`, `SearchStats`). **The UI must never implement game rules or AI search directly.**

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

---

## 4. AI Search Architecture & Bonus Hooks

`HardAI` is designed with toggleable flags so George and Ahmed can test improvements independently:
- **Plain Alpha-Beta + Iterative Deepening** (`useTranspositionTable = false`, `useMoveOrdering = false`, `useOpeningBook = false`)
- **Enhanced Hard AI** (`useTranspositionTable = true`, `useMoveOrdering = true`, `useOpeningBook = true`)

This enables `BonusAIBenchmark` to measure exact node/depth/win-rate gains over plain Alpha-Beta cleanly.
