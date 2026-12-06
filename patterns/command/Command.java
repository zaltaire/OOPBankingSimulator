package patterns.command;

import exceptions.MaxLevelReachedException;
import exceptions.NoMovesRemainingException;
import exceptions.StrategyLockedException;

/**
 * Command interface encapsulating a reversible player action (move) within
 * a quarter, supporting execution and undo.
 *
 * // Pattern: Command
 */
public interface Command {

    /**
     * Executes this command against the game model.
     *
     * @throws NoMovesRemainingException if no moves remain in the current quarter
     * @throws StrategyLockedException   if the target strategy is currently locked
     * @throws MaxLevelReachedException  if the target category is already at max level
     */
    void execute() throws NoMovesRemainingException, StrategyLockedException, MaxLevelReachedException;

    /**
     * Reverts the effects of this command and restores the spent move.
     */
    void undo();

    /**
     * Returns a short human-readable description of this command.
     *
     * @return command description
     */
    String describe();
}
