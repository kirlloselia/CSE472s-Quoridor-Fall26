# CSE472s: Quoridor with Classical AI (Fall 2026)

A Java 21 & JavaFX implementation of the strategic board game **Quoridor** featuring a classical AI opponent (Minimax, Alpha-Beta Pruning, Iterative Deepening, and a hand-crafted heuristic evaluation function), an automated experiment suite, and all five course bonus extensions.

- **Course:** CSE472s — Artificial Intelligence (Fall 2026)
- **Deadline:** Thursday, 24 December 2026, 11:59 PM (Cairo time)
- **Repository:** [kirlloselia/CSE472s-Quoridor-Fall26](https://github.com/kirlloselia/CSE472s-Quoridor-Fall26)
- **Demo Video:** _TBD_

---

## Table of Contents

1. [Project Scope & Features](#project-scope--features)
2. [Tech Stack](#tech-stack)
3. [Architecture Overview](#architecture-overview)
4. [Quickstart & Commands](#quickstart--commands)
5. [Controls & Gameplay](#controls--gameplay)
6. [Team Roles (5 Members)](#team-roles-5-members)
7. [Documentation Index](#documentation-index)
8. [Screenshots](#screenshots)

---

## Project Scope & Features

### Core Requirements
- [ ] **Standard 9×9 Quoridor Ruleset:** Orthogonal pawn movement, straight and diagonal pawn jumping, 2-square wall placement without overlaps/crossings, and BFS/A* path-rule enforcement so neither player is ever completely blocked.
- [ ] **Game Modes:** Human vs Human (same computer), Human vs Computer (selectable AI difficulty and starting player), and Computer vs Computer (independent P1 vs P2 AI matchups and starting player).
- [ ] **JavaFX GUI:** Startup New Game / Load Game menu, clear board/pawn/wall rendering, full mouse & keyboard controls, turn indicator, per-player AI labels & walls remaining counter, legal-move highlighting, wall hover/cursor preview, illegal move feedback, winner banner, and game reset.
- [ ] **Three Required AI Levels:**
  - **Easy:** Random legal move / Greedy shortest-path follower.
  - **Medium:** Fixed-depth Minimax (`depth = 3`) with custom heuristic evaluation (`EvaluationWeights.defaults()`) and candidate wall filtering.
  - **Hard:** Minimax + Alpha-Beta Pruning + Iterative Deepening strictly within a **2-second** per-move budget + Move Ordering.
- [ ] **Experiments Suite:** Automated 50+ alternating-side tournaments with 200-ply draw cap and per-move max-time verification (`<= 2000ms`) (target: Hard ≥ 90% vs Random, Hard ≥ 70% vs Greedy), 20+ position alpha-beta pruning comparison, iterative deepening depth & max-time telemetry, and weight-sensitivity analysis with exact board position export.

### Bonus Extensions
- [ ] **Save & Load Game State** (JSON serialization via Gson).
- [ ] **Undo & Redo** (turn-safe undo/redo stacks in both HvH and HvAI).
- [ ] **4-Player Mode** (4 pawns starting on North/South/West/East edges, 5 walls each, configurable `1H vs 3AI`, `2H vs 2AI`, `3H vs 1AI`, `4 Human`, or `0H vs 4AI` lineup).
- [ ] **Custom Board Sizes & Wall Counts** (5×5, 7×7, 9×9, 11×11 boards and custom 0–20 wall counts selectable in GUI).
- [ ] **AI Innovations:** Zobrist Hashing + Transposition Table, Killer/Heuristic Move Ordering & Far-Wall Pruning, Opening Book, and Monte Carlo Tree Search (MCTS) benchmarked against plain Alpha-Beta.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language | Java 21 |
| Build Tool | Apache Maven 3.9+ |
| GUI Framework | JavaFX 21 (`javafx-controls`, `javafx-fxml`) |
| Serialization | Google Gson 2.11 |
| Testing | JUnit 5 (Jupiter 5.11) |

---

## Architecture Overview

```mermaid
flowchart TB
    UI["com.quoridor.ui (JavaFX Canvas, HUD, Dialogs)"] --> CTRL["com.quoridor.controller (GameController, UndoRedo)"]
    CTRL --> RULES["com.quoridor.rules (PathFinder, MoveValidator)"]
    CTRL --> MODEL["com.quoridor.model (Board, GameState, Player, Wall, Move)"]
    CTRL --> PERSIST["com.quoridor.persistence (SaveLoadManager, Gson)"]
    CTRL --> AI["com.quoridor.ai (Random, Greedy, Minimax, HardAI)"]
    AI --> EVAL["com.quoridor.ai.eval (HeuristicEvaluator, Weights)"]
    AI --> ADV["com.quoridor.ai.advanced (TT, Zobrist, MoveOrderer, Book, MCTS)"]
    EXP["com.quoridor.experiments (ExperimentRunner, Benchmarks)"] --> AI
    EXP --> RULES
    RULES --> MODEL
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the full coordinate system specification, threading model, and sequence diagrams.

---

## Quickstart & Commands

### Prerequisites
- **JDK 21** installed and on `PATH` (`java -version`)
- **Apache Maven 3.9+** installed and on `PATH` (`mvn -version`)

### Build & Run Tests
```bash
mvn clean test
# Run a single test class:
mvn test "-Dtest=HardAITest"
# Or in IntelliJ: right-click src/test/java -> Run 'All Tests' (47 JUnit 5 tests)
```

### Launch JavaFX GUI
```bash
mvn javafx:run
# Or in IntelliJ: run com.quoridor.Main directly
```

### Run AI Experiments & Export CSVs
```bash
# Run all unit tests + all benchmarks in one command (50 tournament games, 20 bonus games)
mvn clean test exec:java "-Dexec.args=all"

# Extended bonus run (50 tournament games + 50 bonus games)
mvn clean test exec:java "-Dexec.args=all 50"

# Or run a specific benchmark after compiling
mvn compile exec:java "-Dexec.args=winrates"
mvn compile exec:java "-Dexec.args=pruning"
mvn compile exec:java "-Dexec.args=depth"
mvn compile exec:java "-Dexec.args=weights"
mvn compile exec:java "-Dexec.args=bonus"      # 20 games (or pass e.g. "bonus 50")

# Worker threads auto-scale to host CPU/heap (~75% cores); override if desired:
mvn compile exec:java "-Dexec.args=all --threads=10"
# or: mvn compile exec:java -Dquoridor.threads=10 "-Dexec.args=all"
```
Generated CSV reports are written to `experiments_output/` and include per-move `MaxMoveMs`, alternating-side game counts, deterministic seeding logs, and exact `BoardPosition` metadata for weight sensitivity.

---

## Controls & Gameplay

- **Move Pawn:** Click a highlighted legal square, or press **Arrow keys / `W` `A` `S` `D`** (auto-handles straight jumps; use **`Q` `E` `Z` `C`** for diagonal jumps).
- **Place Wall:** Toggle **Wall Mode** (`2` or `Tab`), aim with the mouse or move the wall cursor with **Arrow keys / `W` `A` `S` `D`**, press **`R`** (or right-click) to rotate, and click or press **`Enter` / `Space`** to place.
- **Shortcuts:**
  - `1` / `M` — Move Pawn mode (`Esc` also cancels back to Move mode)
  - `2` — Place Wall mode (`Tab` toggles Move ↔ Wall)
  - `R` — Rotate wall orientation (`HORIZONTAL` ↔ `VERTICAL`)
  - `Ctrl + Z` / `Ctrl + Y` — Undo / Redo move
  - `Ctrl + S` / `Ctrl + O` — Save / Load game
  - `Ctrl + R` / `Ctrl + N` — Reset match / New Game dialog

---

## Team Roles (5 Members)

| Member | Package Ownership | Primary Focus |
| :--- | :--- | :--- |
| **Kirllos** | `com.quoridor.model`, `com.quoridor.rules` | Board/GameState, PathFinder (BFS/A*), MoveValidator, Jump & Path rules, 4P & Custom Board rules |
| **George** | `com.quoridor.ai`, `com.quoridor.ai.eval` | AIPlayer contract, Easy (Random/Greedy), Medium (Minimax), Hard (Alpha-Beta + ID + 2s budget), Heuristic Evaluation |
| **Ahmed** | `com.quoridor.ai.advanced` | Zobrist Hashing, Transposition Table, MoveOrderer, OpeningBook, Monte Carlo Tree Search (MCTS) |
| **Andro** | `com.quoridor.ui`, `com.quoridor.persistence`, `styles/theme.css` | BoardCoordinateMapper, BoardCanvas, HudPanel, SetupDialog, MainWindow, Styling, JSON Save/Load |
| **Mark** | `com.quoridor.controller`, `com.quoridor.experiments` | GameController, Async AI thread orchestration, Undo/Redo, Tournament & Benchmark Suite, CSV Exporter |

Full member checklists, deliverables, and ownership details are in [docs/TEAM_ROLES.md](docs/TEAM_ROLES.md).

---

## Documentation Index

- [Architecture & Coordinate Specification](docs/ARCHITECTURE.md)
- [Team Roles, Ownership & TODOs](docs/TEAM_ROLES.md)
- [Course Project Specification PDF](CSE472s_Quoridor_Project_Fall2026.pdf)

---

## Screenshots
