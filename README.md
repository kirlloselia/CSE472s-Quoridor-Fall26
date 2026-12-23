# CSE472s: Quoridor with Classical AI (Fall 2026)

A Java 21 & JavaFX implementation of the strategic board game **Quoridor** featuring a classical AI opponent (Minimax, Alpha-Beta Pruning, Iterative Deepening, and a hand-crafted heuristic evaluation function), an automated experiment suite, and all five course bonus extensions.

- **Course:** CSE472s — Artificial Intelligence (Fall 2026)
- **Deadline:** Thursday, 24 December 2026, 11:59 PM (Cairo time)
- **Repository:** [kirlloselia/CSE472s-Quoridor-Fall26](https://github.com/kirlloselia/CSE472s-Quoridor-Fall26)
- **Demo Video:** [https://drive.google.com/file/d/18SiGuTO-F7m5PJWYXE7tJLvxQHMWieqc/view?usp=sharing](https://drive.google.com/file/d/18SiGuTO-F7m5PJWYXE7tJLvxQHMWieqc/view?usp=sharing)

---

## Table of Contents

1. [Project Scope & Features](#project-scope--features)
2. [Tech Stack](#tech-stack)
3. [Architecture Overview](#architecture-overview)
4. [Quickstart & Commands](#quickstart--commands)
5. [Controls & Gameplay](#controls--gameplay)
6. [Team Roles (5 Members)](#team-roles-5-members)
7. [Documentation Index](#documentation-index)
8. [Experiment Charts & Screenshots](#experiment-charts--screenshots)

---

## Project Scope & Features

### Core Requirements
- [x] **Standard 9×9 Quoridor Ruleset:** Orthogonal pawn movement, straight and diagonal pawn jumping, 2-square wall placement without overlaps/crossings, and BFS path-rule enforcement so neither player is ever completely blocked.
- [x] **Game Modes:** Human vs Human (same computer), Human vs Computer (selectable AI difficulty and starting player), and Computer vs Computer (independent P1 vs P2 AI matchups and starting player).
- [x] **JavaFX GUI:** Startup New Game / Load Game menu, clear board/pawn/wall rendering, mouse controls with basic action shortcuts, turn indicator, per-player AI labels & walls remaining counter, legal-move highlighting, wall hover preview, illegal move feedback, winner banner, and game reset.
- [x] **Three Required AI Levels:**
  - **Easy:** Random legal move / Greedy shortest-path follower.
  - **Medium:** Fixed-depth Minimax (`depth = 3`) with custom heuristic evaluation (`EvaluationWeights.defaults()`) and candidate wall filtering.
  - **Hard:** Minimax + Alpha-Beta Pruning + Iterative Deepening strictly within a **2-second** per-move budget + Move Ordering.
- [x] **Experiments Suite:** Automated 50+ alternating-side tournaments with 200-ply draw cap and per-move max-time verification (`<= 2000ms`) (target: Hard ≥ 90% vs Random, Hard ≥ 70% vs Greedy), 20+ position alpha-beta pruning comparison, iterative deepening depth & max-time telemetry, and weight-sensitivity analysis with exact board position export.

### Bonus Extensions
- [x] **Save & Load Game State** (JSON serialization via Gson).
- [x] **Undo & Redo** (turn-safe undo/redo stacks in both HvH and HvAI).
- [x] **4-Player Mode** (4 pawns starting on North/South/West/East edges, 5 walls each, configurable `1H vs 3AI`, `2H vs 2AI`, `3H vs 1AI`, `4 Human`, or `0H vs 4AI` lineup).
- [x] **Custom Board Sizes & Wall Counts** (5×5, 7×7, 9×9, 11×11 boards and custom 0–20 wall counts selectable in GUI).
- [x] **AI Innovations:** Zobrist Hashing + Transposition Table, Killer-Move Ordering & Relevant-Wall Filtering, Opening Book, and Monte Carlo Tree Search (MCTS) benchmarked against plain Alpha-Beta.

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
# Run all unit tests + all benchmarks in one command (50 tournament games, 10 bonus games)
mvn clean test exec:java "-Dexec.args=all"

# Extended bonus run (50 tournament games + 50 bonus games)
mvn clean test exec:java "-Dexec.args=all 50"

# Or run a specific benchmark after compiling
mvn compile exec:java "-Dexec.args=winrates"
mvn compile exec:java "-Dexec.args=pruning"
mvn compile exec:java "-Dexec.args=depth"
mvn compile exec:java "-Dexec.args=weights"
mvn compile exec:java "-Dexec.args=bonus"      # 10 games (or pass e.g. "bonus 50")

# Worker threads auto-scale to host CPU (~75% cores); override if desired:
mvn compile exec:java "-Dexec.args=all --threads=10"
# or: mvn compile exec:java -Dquoridor.threads=10 "-Dexec.args=all"
```
Generated CSV reports are written to `experiments_output/` and include per-move `MaxMoveMs`, alternating-side game counts, deterministic seeding logs, and exact `BoardPosition` metadata for weight sensitivity.

### Generate PNG Charts from CSVs
Use the zero-dependency Java 21 chart generator ([scripts/GenerateCharts.java](scripts/GenerateCharts.java)) after running experiments to render high-DPI report charts into `experiments_output/`:
```bash
# Run directly with JDK 21 (defaults to reading/writing experiments_output/)
java scripts/GenerateCharts.java

# Windows PowerShell (if JAVA_HOME is not on PATH):
# & "$env:JAVA_HOME\bin\java.exe" scripts\GenerateCharts.java

# Or specify a custom CSV/output directory:
java scripts/GenerateCharts.java experiments_output
```
This exports:
- `experiments_output/chart_win_rates.png`
- `experiments_output/chart_strength_targets.png`
- `experiments_output/chart_pruning_comparison.png`
- `experiments_output/chart_iterative_deepening_depth.png`
- `experiments_output/chart_bonus_ai_comparison.png`

---

## Controls & Gameplay

- **Move Pawn:** Click a highlighted legal square in **Move Pawn** mode (`1`).
- **Place Wall:** Switch to **Place Wall** mode (`2`), aim with the mouse, right-click or press **`R`** to rotate (`HORIZONTAL` ↔ `VERTICAL`), and left-click to place.
- **Shortcuts:**
  - `1` / `2` — Move Pawn / Place Wall mode
  - `R` — Rotate wall orientation (`HORIZONTAL` ↔ `VERTICAL`)
  - `Ctrl + Z` / `Ctrl + Y` — Undo / Redo move
  - `Ctrl + S` / `Ctrl + O` — Save / Load game
  - `Ctrl + R` / `Ctrl + N` — Reset match / New Game dialog

---

## Team Roles (5 Members)

Every member owns a core AI algorithm/component alongside an engineering module:

| Member | Package Ownership | AI / Engineering Focus |
| :--- | :--- | :--- |
| **Kirllos** | `com.quoridor.model`, `com.quoridor.rules` | BFS `PathFinder` & shortest-path wall pruning / jump rules (`MoveValidator`), core 2P/4P/custom-board domain model (`Move` record, `Board`) |
| **George** | `com.quoridor.ai`, `com.quoridor.persistence` | Classical search (`RandomAI`, `GreedyAI`, `MinimaxAI`, `HardAI` Alpha-Beta + ID + 2s budget), JSON Save/Load (`Gson`) |
| **Ahmed** | `com.quoridor.ai.advanced` *(excl. `MctsAI`)*, `com.quoridor.controller` | `ZobristHash`, `TranspositionTable`, `MoveOrderer`, `OpeningBook`, async `GameController`, Undo/Redo |
| **Andro** | `com.quoridor.ai.eval`, `com.quoridor.ui`, `Main.java`, `styles/theme.css` | `HeuristicEvaluator` & `EvaluationWeights`, JavaFX GUI (`BoardCoordinateMapper`, `BoardCanvas`, `HudPanel`, `SetupDialog`, `MainWindow`) |
| **Mark** | `com.quoridor.ai.advanced.MctsAI`, `com.quoridor.experiments` | Monte Carlo Tree Search (`MctsAI`), tournament & benchmark suite (`MatchSimulator`, `Pruning`, `Depth`, `Weights`, `Bonus`), CSV exporter |

Full member checklists, deliverables, and ownership details are in [docs/TEAM_ROLES.md](docs/TEAM_ROLES.md).

---

## Documentation Index

- [Architecture & Coordinate Specification](docs/ARCHITECTURE.md)
- [Team Roles, Ownership & TODOs](docs/TEAM_ROLES.md)

---

## Experiment Charts & Screenshots

### Latest Verified Benchmark Results (`2026-12-22`, 9 threads, `47/47` tests)

| Benchmark | Result | Max Move Time | Status |
| :--- | :--- | :--- | :--- |
| **Hard vs Random** (50 alt. games) | **100.0%** (50–0, 0 draws) | `1,890 ms` | PASS (≥ 90%) |
| **Hard vs Greedy** (50 alt. games) | **100.0%** (50–0, 0 draws) | `1,882 ms` | PASS (≥ 70%) |
| **Hard vs Medium (d=3)** (50 alt. games) | **96.0%** (48–2, 0 draws) | `1,907 ms` (`Med: 2,500 ms`) | — |
| **Alpha-Beta Pruning** (d=3, 20 positions) | `252,563.3` → `7,762.1` (**96.93%** saved) | — | — |
| **Iterative Deepening Depth** (20 positions) | **avg = 4.70** (`min=4, max=5`) | `1,882 ms` | ≤ 2,000 ms |
| **Bonus: Hard vs Hard+Bonus** (10 alt. games) | **5–5** (`avgDepth: 4.69 vs 5.48`) | `1,886 / 1,884 ms` | ≤ 2,000 ms |
| **Bonus: Hard vs MctsAI** (10 alt. games) | **6–4** (`avgDepth: 5.05 vs 7.90` UCT) | `1,904 / 1,943 ms` | ≤ 2,000 ms |

### Experiment Results Charts

#### AI Win Rates (50 Alternating Games per Matchup)
![AI Win Rates](experiments_output/chart_win_rates.png)

#### Hard AI Strength Targets Verification
![Hard AI Strength Targets](experiments_output/chart_strength_targets.png)

#### Alpha-Beta Pruning Efficiency (Fixed Depth = 3, 20 Positions)
![Alpha-Beta Pruning Efficiency](experiments_output/chart_pruning_comparison.png)

#### Hard AI Iterative Deepening Depth Within 2s Budget
![Hard AI Iterative Deepening Depth](experiments_output/chart_iterative_deepening_depth.png)

#### Bonus AI Innovations Comparison
![Bonus AI Comparison](experiments_output/chart_bonus_ai_comparison.png)

### GUI Screenshots

#### Match Setup Dialog (Modes, AI Difficulty, First Turn, Custom Board & Walls)
![Match Setup Dialog](docs/screenshots/setup_dialog.png)

#### Human vs Human Gameplay & Interactive Wall Hover Preview
![Human vs Human Wall Preview](docs/screenshots/hvh_wall_preview.png)

#### Human vs Hard AI Midgame (Live Alpha-Beta + ID Search Telemetry)
![Human vs Hard AI Midgame](docs/screenshots/hvai_hard_midgame.png)

#### 4-Player Bonus Mode (4 Goal Edges & Multi-AI Lineup)
![4-Player Bonus Mode](docs/screenshots/four_player_mode.png)
