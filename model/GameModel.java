package model;

import exceptions.MaxLevelReachedException;
import exceptions.NoMovesRemainingException;
import exceptions.StrategyLockedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import model.strategy.CategoryStrategy;
import patterns.command.ChangeStrategyCommand;
import patterns.command.CommandHistory;
import patterns.command.LevelUpCommand;
import patterns.factory.EventFactory;
import patterns.factory.StrategyFactory;
import patterns.observer.GameListener;

/**
 * Central game model acting as the Observable subject in the MVC architecture.
 * Coordinates {@link GameState}, {@link FinanceEngine}, {@link CommandHistory},
 * turn progression, bankruptcy/bailout rules, and observer notifications.
 *
 * // Pattern: Observer
 */
public class GameModel {

    private GameState state;
    private final FinanceEngine engine;
    private final CommandHistory history;
    private final Random random;
    private final List<GameListener> listeners;
    private boolean gameOver;
    private boolean bankrupt;

    /**
     * Constructs a new {@code GameModel} with a fresh {@link GameState}.
     */
    public GameModel() {
        this.state = new GameState();
        this.engine = new FinanceEngine();
        this.history = new CommandHistory();
        this.random = new Random();
        this.listeners = new ArrayList<>();
        this.gameOver = false;
        this.bankrupt = false;
    }

    /**
     * Returns the current {@link GameState}.
     *
     * @return the active game state
     */
    public GameState getState() {
        return state;
    }

    /**
     * Registers a {@link GameListener} to receive state-change notifications.
     *
     * @param l the listener to add
     */
    public void addListener(GameListener l) {
        if (l != null && !listeners.contains(l)) {
            listeners.add(l);
        }
    }

    /**
     * Unregisters a {@link GameListener}.
     *
     * @param l the listener to remove
     */
    public void removeListener(GameListener l) {
        listeners.remove(l);
    }

    /**
     * Notifies all registered listeners using a copy-safe iteration.
     */
    public void notifyListeners() {
        for (GameListener l : new ArrayList<>(listeners)) {
            l.onModelChanged(this);
        }
    }

    /**
     * Resets the game to initial GDD values and clears command history.
     */
    public void newGame() {
        this.state = new GameState();
        this.history.clear();
        this.gameOver = false;
        this.bankrupt = false;
        notifyListeners();
    }

    /**
     * Changes the strategy for {@code c} to {@code s} via {@link CommandHistory}.
     *
     * @param c the management category
     * @param s the new strategy
     * @throws NoMovesRemainingException if no moves remain this quarter
     * @throws StrategyLockedException   if {@code s} is currently locked
     */
    public void changeStrategy(Category c, CategoryStrategy s)
            throws NoMovesRemainingException, StrategyLockedException {
        try {
            history.execute(new ChangeStrategyCommand(this, c, s));
        } catch (MaxLevelReachedException e) {
            throw new IllegalStateException("Unexpected MaxLevelReachedException on strategy change", e);
        }
    }

    /**
     * Levels up the current strategy of category {@code c} via {@link CommandHistory}.
     *
     * @param c the management category
     * @throws NoMovesRemainingException if no moves remain this quarter
     * @throws MaxLevelReachedException  if {@code c} is already at max level
     */
    public void levelUp(Category c)
            throws NoMovesRemainingException, MaxLevelReachedException {
        try {
            history.execute(new LevelUpCommand(this, c));
        } catch (StrategyLockedException e) {
            throw new IllegalStateException("Unexpected StrategyLockedException on level up", e);
        }
    }

    /**
     * Returns whether an undoable move exists in the current quarter.
     *
     * @return {@code true} if undo is available
     */
    public boolean canUndo() {
        return history.canUndo();
    }

    /**
     * Undoes the most recent move in the current quarter.
     *
     * @return {@code true} if a move was undone
     */
    public boolean undoLastMove() {
        return history.undo();
    }

    /**
     * Ends the current quarter: triggers a random event, runs financial formulas,
     * checks bankruptcy/bailout, advances the calendar (with yearly bonus), resets
     * moves, clears undo history, and notifies observers.
     *
     * @return the completed {@link QuarterReport}
     */
    public QuarterReport endQuarter() {
        GameEvent event = EventFactory.createRandom(random);
        QuarterReport raw = engine.runQuarter(state, event);

        boolean bailoutTriggered = false;
        if (state.getCash() < 0.0) {
            if (!state.isBailoutUsed()) {
                state.setCash(state.getCash() + GameConfig.BAILOUT_FRACTION * state.getPeakCash());
                state.setBailoutUsed(true);
                bailoutTriggered = true;
            } else {
                bankrupt = true;
                gameOver = true;
            }
        }

        if (!gameOver) {
            if (state.getCurrentQuarter() == GameConfig.QUARTERS_PER_YEAR) {
                state.setYearlyBonusMultiplier(
                        state.getYearlyBonusMultiplier() + GameConfig.YEARLY_BONUS_STEP);
                state.setCurrentQuarter(1);
                state.setCurrentYear(state.getCurrentYear() + 1);
            } else {
                state.setCurrentQuarter(state.getCurrentQuarter() + 1);
            }

            if (state.getCurrentYear() > GameConfig.TOTAL_YEARS) {
                gameOver = true;
            }
        }

        state.setMovesRemaining(GameConfig.MOVES_PER_QUARTER);
        history.clear();

        QuarterReport finalReport = new QuarterReport(
                raw.getYear(),
                raw.getQuarter(),
                raw.getEvent(),
                raw.getRevenue(),
                raw.getOpCost(),
                raw.getRiskLoss(),
                raw.getNetProfit(),
                raw.getAssetGrowth(),
                raw.getCashBefore(),
                state.getCash(),
                raw.getAssetsBefore(),
                raw.getAssetsAfter(),
                raw.getSatisfactionBefore(),
                raw.getSatisfactionAfter(),
                bailoutTriggered,
                gameOver,
                bankrupt);

        notifyListeners();
        return finalReport;
    }

    /**
     * Returns whether the game has ended (either by Year 5 completion or bankruptcy).
     *
     * @return {@code true} if game over
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Returns whether the game ended due to bankruptcy.
     *
     * @return {@code true} if bankrupt
     */
    public boolean isBankrupt() {
        return bankrupt;
    }

    /**
     * Calculates and returns the final score via {@link FinanceEngine}.
     *
     * @return the final score
     */
    public double getFinalScore() {
        return engine.calculateFinalScore(state);
    }

    /**
     * Replaces the current {@link GameState} with a loaded state, clears undo
     * history, and notifies observers.
     *
     * @param s the loaded {@link GameState}
     */
    public void loadState(GameState s) {
        if (s == null) {
            return;
        }
        this.state = s;
        this.history.clear();
        this.bankrupt = s.getCash() < 0.0 && s.isBailoutUsed();
        this.gameOver = this.bankrupt || s.getCurrentYear() > GameConfig.TOTAL_YEARS;
        notifyListeners();
    }

    /**
     * Returns all available {@link CategoryStrategy} options for category {@code c}.
     *
     * @param c the management category
     * @return array of available strategies
     */
    public CategoryStrategy[] getAvailableStrategies(Category c) {
        return StrategyFactory.getOptions(c);
    }
}
