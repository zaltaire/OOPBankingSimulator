package model;

import java.io.Serializable;
import model.strategy.CategoryStrategy;

/**
 * Serializable state for a single management category, tracking the currently
 * selected {@link CategoryStrategy} and its upgrade level (1 to 5).
 */
public class CategoryState implements Serializable {

    private static final long serialVersionUID = 1L;

    private CategoryStrategy strategy;
    private int level;

    /**
     * Constructs a {@code CategoryState} with the given strategy at level 1.
     *
     * @param strategy the initial strategy for this category
     */
    public CategoryState(CategoryStrategy strategy) {
        this(strategy, GameConfig.MIN_LEVEL);
    }

    /**
     * Constructs a {@code CategoryState} with the given strategy and level
     * (clamped to {@code 1..GameConfig.MAX_LEVEL}).
     *
     * @param strategy the strategy for this category
     * @param level    the initial level
     */
    public CategoryState(CategoryStrategy strategy, int level) {
        this.strategy = strategy;
        setLevel(level);
    }

    /**
     * Returns the currently active strategy for this category.
     *
     * @return the active {@link CategoryStrategy}
     */
    public CategoryStrategy getStrategy() {
        return strategy;
    }

    /**
     * Sets the active strategy for this category.
     *
     * @param strategy the new {@link CategoryStrategy}
     */
    public void setStrategy(CategoryStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Returns the current upgrade level of this category.
     *
     * @return the level (between 1 and {@link GameConfig#MAX_LEVEL})
     */
    public int getLevel() {
        return level;
    }

    /**
     * Sets the upgrade level of this category, clamping it to the valid range
     * {@code 1..GameConfig.MAX_LEVEL}.
     *
     * @param level the desired level
     */
    public void setLevel(int level) {
        this.level = Math.max(GameConfig.MIN_LEVEL, Math.min(GameConfig.MAX_LEVEL, level));
    }
}
