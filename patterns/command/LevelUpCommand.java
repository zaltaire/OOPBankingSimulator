package patterns.command;

import exceptions.MaxLevelReachedException;
import exceptions.NoMovesRemainingException;
import model.Category;
import model.CategoryState;
import model.GameConfig;
import model.GameModel;
import model.GameState;

/**
 * Command that upgrades a management category's level by 1 (up to
 * {@link GameConfig#MAX_LEVEL}) and supports undo.
 *
 * // Pattern: Command
 */
public class LevelUpCommand implements Command {

    private final GameModel model;
    private final Category category;
    private boolean executed;

    /**
     * Constructs a {@code LevelUpCommand}.
     *
     * @param model    the game model
     * @param category the target management category
     */
    public LevelUpCommand(GameModel model, Category category) {
        this.model = model;
        this.category = category;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void execute() throws NoMovesRemainingException, MaxLevelReachedException {
        GameState state = model.getState();
        if (state.getMovesRemaining() <= 0) {
            throw new NoMovesRemainingException();
        }
        CategoryState cs = state.getCategoryState(category);
        if (cs.getLevel() >= GameConfig.MAX_LEVEL) {
            throw new MaxLevelReachedException(category);
        }

        cs.setLevel(cs.getLevel() + 1);
        state.setMovesRemaining(state.getMovesRemaining() - 1);
        this.executed = true;
        model.notifyListeners();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void undo() {
        if (!executed) {
            return;
        }
        GameState state = model.getState();
        CategoryState cs = state.getCategoryState(category);
        cs.setLevel(cs.getLevel() - 1);
        state.setMovesRemaining(state.getMovesRemaining() + 1);
        this.executed = false;
        model.notifyListeners();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String describe() {
        return "Level up " + category.getDisplayName();
    }
}
