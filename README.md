# Executive Ledger: Bank Tycoon

A turn-based macro-management tycoon game built with **Java 17** and **Java Swing** (zero external libraries). Over 5 years (20 quarters), the player manages a bank across five strategic categories—Human Resources, Location & Interior, Fees & Policies, Target Audience, and Risk Management—to maximize their Final Score while avoiding bankruptcy.

## Requirements
- **Java:** JDK 17+
- **Dependencies:** Standard library only (`java.desktop`, `java.logging`, `java.nio.file`)

## How to Compile and Run

### Bash / Linux / macOS
```bash
javac -d out $(find src -name "*.java")
java -cp out main.Main
```

### Windows PowerShell (from project root)
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out main.Main
```

## Package Overview
- `exceptions` — Checked domain and persistence exceptions (`NoMovesRemainingException`, `StrategyLockedException`, `MaxLevelReachedException`, `InvalidSaveDataException`).
- `model` — Core state, configuration, financial engine, synergies, events, reports, and leaderboard entries (`GameConfig`, `GameState`, `Category`, `CategoryState`, `Coefficients`, `SynergyRules`, `FinanceEngine`, `GameEvent`, `QuarterReport`, `HighScore`, `GameModel`).
- `model.strategy` — `CategoryStrategy` interface and the 5 strategy enums (`HrStrategy`, `LocationStrategy`, `FeesStrategy`, `AudienceStrategy`, `RiskStrategy`).
- `patterns.command` — `Command`, `ChangeStrategyCommand`, `LevelUpCommand`, `CommandHistory`.
- `patterns.factory` — `StrategyFactory`, `EventFactory`.
- `patterns.observer` — `GameListener`.
- `util` — `FileManager` (binary save/load, auto-save, CSV high-score persistence).
- `controller` — `GameController` (MVC coordination, `SwingWorker` file I/O, input validation).
- `view` — Swing UI (`MainFrame`, `StatusPanel`, `LineGraphPanel`, `ActionPanel`, `GameMenuBar`, `CategoryDialog`, `QuarterReportDialog`, `GameOverDialog`, `HighScoreDialog`).
- `main` — `Main` entry point.

## Where Each Exam Requirement Lives
- **Initial GDD State & Constants:** `model.GameConfig`, `model.GameState()`
- **Financial Formulas (A–H):** `model.FinanceEngine.buildCoefficients(GameState)`, `runQuarter(GameState, GameEvent)`, `calculateFinalScore(GameState)`
- **Location × Audience Synergies:** `model.SynergyRules.apply(Coefficients, GameState)`
- **3 Moves / Quarter, Strategy Reset & Level Cap (1–5):** `patterns.command.ChangeStrategyCommand.execute()`, `LevelUpCommand.execute()`, `model.CategoryState.setLevel(int)`
- **Random Macroeconomic Events:** `patterns.factory.EventFactory.createRandom(Random)`, `model.GameEvent.getEffectText()`
- **Bailout & Bankruptcy / Year-End Bonus:** `model.GameModel.endQuarter()`
- **Custom 2D Graphs:** `view.LineGraphPanel.paintComponent(Graphics)`
- **Off-EDT Save/Load:** `controller.GameController.onSaveGame()`, `onLoadGame()` using `SwingWorker`
- **Leaderboard & Persistence:** `util.FileManager.saveGame`, `loadGame`, `autoSave`, `loadAutoSave`, `loadHighScores`, `addHighScore`; `model.HighScore.toCsv()`, `fromCsv(String)`

## Design Patterns
- **Strategy:** `model.strategy.CategoryStrategy` implemented by `HrStrategy`, `LocationStrategy`, `FeesStrategy`, `AudienceStrategy`, and `RiskStrategy` (constant-specific enum bodies).
- **Factory:** `patterns.factory.StrategyFactory` (`getOptions`, `getDefault`) and `patterns.factory.EventFactory` (`createRandom`).
- **Command:** `patterns.command.Command`, `ChangeStrategyCommand`, `LevelUpCommand`, and `CommandHistory` (`ArrayDeque` LIFO undo stack).
- **Observer:** `patterns.observer.GameListener` implemented by `view.MainFrame` and notified by `model.GameModel` (copy-safe iteration, EDT updates via `SwingUtilities.invokeLater`).
- **Singleton:** `util.FileManager.getInstance()` coordinating all `data/` disk I/O.

## Data File Notes
- All runtime data is stored in the relative `data/` directory (created automatically on demand):
  - `data/autosave.dat` — Written on window exit (`GameController.onExit()`) and offered on startup (`Main.main`).
  - `data/highscores.csv` — Top 10 scores in `name,score,quarters,date` CSV format; corrupted lines are skipped and logged.
  - Manual saves via `Game -> Save...` / `Game -> Load...` default to `data/`.

## Known Limitations
- Undo history (`CommandHistory`) is scoped to the current quarter and is cleared when `END TURN` is clicked.
- `StrategyLockedException` currently guards `HrStrategy.EXPENSIVE` (`cash >= 20% of totalAssets`); other strategies are unlocked by default.
- No automated unit-test suite is bundled (pure Java 17 standard library only).
