package exceptions;

/**
 * Checked exception thrown when a player tries to select a strategy whose
 * unlock condition has not been met (for example, the Expensive HR strategy
 * is only available while {@code cash >= 0.20 * totalAssets}).
 *
 * <p>Keeping this as a checked exception forces the controller layer to
 * handle the "locked" case explicitly (typically by showing a dialog)
 * rather than silently ignoring an invalid move.</p>
 */
public class StrategyLockedException extends Exception {

    /** Serial version UID for deterministic serialization. */
    private static final long serialVersionUID = 1L;

    /** Display name of the strategy that is locked. */
    private final String strategyName;

    /**
     * Constructs a {@code StrategyLockedException} for the given strategy.
     *
     * @param strategyName the display name of the locked strategy
     *                     (e.g. {@code "Expensive"}); must not be {@code null}.
     */
    public StrategyLockedException(String strategyName) {
        super("Strategy \"" + strategyName
                + "\" is locked: its unlock condition is not met yet "
                + "(e.g. Expensive HR requires cash >= 20% of total assets).");
        this.strategyName = strategyName;
    }

    /**
     * Returns the display name of the strategy that could not be selected.
     *
     * @return the locked strategy's name, never {@code null}.
     */
    public String getStrategyName() {
        return strategyName;
    }
}
