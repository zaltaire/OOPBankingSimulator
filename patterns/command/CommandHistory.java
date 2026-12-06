package patterns.command;

import exceptions.MaxLevelReachedException;
import exceptions.NoMovesRemainingException;
import exceptions.StrategyLockedException;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Manages the undo stack of executed {@link Command} instances within a quarter.
 *
 * // Pattern: Command
 */
public class CommandHistory {

    // A Deque (ArrayDeque) fits undo history because undo requires LIFO (last-in, first-out)
    // ordering, and ArrayDeque provides O(1) push/pop without legacy Stack synchronization overhead.
    private final Deque<Command> history = new ArrayDeque<>();

    /**
     * Executes the given {@link Command} and pushes it onto the undo stack
     * only if execution succeeds without throwing an exception.
     *
     * @param c the command to execute
     * @throws NoMovesRemainingException if no moves remain this quarter
     * @throws StrategyLockedException   if the target strategy is locked
     * @throws MaxLevelReachedException  if the target category is at max level
     */
    public void execute(Command c)
            throws NoMovesRemainingException, StrategyLockedException, MaxLevelReachedException {
        c.execute();
        history.push(c);
    }

    /**
     * Pops and undoes the most recently executed command, if any.
     *
     * @return {@code true} if a command was undone, {@code false} if the stack was empty
     */
    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }
        Command last = history.pop();
        last.undo();
        return true;
    }

    /**
     * Returns whether there is at least one command available to undo.
     *
     * @return {@code true} if undo is available
     */
    public boolean canUndo() {
        return !history.isEmpty();
    }

    /**
     * Clears all recorded commands (e.g., at the end of a quarter or on new game).
     */
    public void clear() {
        history.clear();
    }
}
