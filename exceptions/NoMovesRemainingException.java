package exceptions;

/**
 * Checked exception thrown when a player attempts to perform a move
 * (such as changing a strategy or leveling up a category) with zero
 * moves remaining in the current quarter.
 */
public class NoMovesRemainingException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new {@code NoMovesRemainingException} with the default
     * detail message.
     */
    public NoMovesRemainingException() {
        super("No moves remaining this quarter.");
    }
}
