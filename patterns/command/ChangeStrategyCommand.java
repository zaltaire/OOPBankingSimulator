package patterns.command;

import exceptions.NoMovesRemainingException;
import exceptions.StrategyLockedException;
import model.Category;
import model.CategoryState;
import model.GameConfig;
import model.GameModel;
import model.GameState;
import model.strategy.CategoryStrategy;

/**
 * Command that switches a management category to a new {@link CategoryStrategy}
 * (resetting its level to 1) and supports full undo.
 *
 * // Pattern: Command
 */
public class ChangeStrategyCommand implements Command {

    private final GameModel model;
    private final Category category;
    private final CategoryStrategy newStrategy;

    private CategoryStrategy previousStrategy;
    private int previousLevel;

    /**
     * Constructs a {@code ChangeStrategyCommand}.
     *
     * @param model       the game model
     * @param category    the target management category
     * @param newStrategy the strategy to switch to
     */
    public ChangeStrategyCommand(GameModel model, Category category, CategoryStrategy newStrategy) {
        this.model = model;
        this.category = category;
        this.newStrategy = newStrategy;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void execute() throws NoMovesRemainingException, StrategyLockedException {
        GameState state = model.getState();
        if (state.getMovesRemaining() <= 0) {
            throw new NoMovesRemainingException();
        }
        if (!newStrategy.isUnlocked(state)) {
            throw new StrategyLockedException(newStrategy.getDisplayName());
        }

        CategoryState cs = state.getCategoryState(category);
        this.previousStrategy = cs.getStrategy();
        this.previousLevel = cs.getLevel();

        cs.setStrategy(newStrategy);
        cs.setLevel(GameConfig.MIN_LEVEL);
        state.setMovesRemaining(state.getMovesRemaining() - 1);
        model.notifyListeners();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        if (previousStrategy == null) {
            return;
        }
        GameState state = model.getState();
        CategoryState cs = state.getCategoryState(category);
        cs.setStrategy(previousStrategy);
        cs.setLevel(previousLevel);
        state.setMovesRemaining(state.getMovesRemaining() + 1);
        model.notifyListeners();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String describe() {
        return "Change " + category.getDisplayName() + " to " + newStrategy.getDisplayName();
    }
}
