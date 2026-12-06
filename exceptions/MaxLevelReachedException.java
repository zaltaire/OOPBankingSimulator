package exceptions;

import model.Category;

/**
 * Checked exception thrown when a player attempts to level up a management
 * category that has already reached the maximum level (5).
 */
public class MaxLevelReachedException extends Exception {

    private static final long serialVersionUID = 1L;

    private final Category category;

    /**
     * Constructs a new {@code MaxLevelReachedException} for the given category.
     *
     * @param category the management category that is already at max level
     */
    public MaxLevelReachedException(Category category) {
        super((category != null ? category.getDisplayName() : "Category")
                + " has already reached the maximum level (5).");
        this.category = category;
    }

    /**
     * Returns the management category that triggered this exception.
     *
     * @return the {@link Category} at maximum level
     */
    public Category getCategory() {
        return category;
    }
}
