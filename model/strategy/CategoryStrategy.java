package model.strategy;

import java.io.Serializable;
import model.Category;
import model.Coefficients;
import model.GameState;

/**
 * Strategy interface for all management category options.
 * Each implementation encapsulates a distinct strategy and modifies a
 * {@link Coefficients} object based on its current level and {@link GameState}.
 *
 * // Pattern: Strategy
 */
public interface CategoryStrategy extends Serializable {

    /**
     * Returns the management {@link Category} this strategy belongs to.
     *
     * @return the owning category
     */
    Category getCategory();

    /**
     * Returns the human-readable display name of this strategy.
     *
     * @return the display name
     */
    String getDisplayName();

    /**
     * Returns a concise description of this strategy's trade-offs and effects.
     *
     * @return the strategy description
     */
    String getDescription();

    /**
     * Checks whether this strategy is currently unlocked for selection given
     * the current {@link GameState}.
     *
     * @param s the current game state
     * @return {@code true} if unlocked, {@code false} if locked
     */
    boolean isUnlocked(GameState s);

    /**
     * Applies this strategy's effects at the given level to the shared
     * {@link Coefficients} object.
     *
     * @param c     the coefficients accumulator to modify
     * @param level the current upgrade level (1 to 5)
     * @param s     the current game state
     */
    void apply(Coefficients c, int level, GameState s);
}
