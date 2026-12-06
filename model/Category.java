package model;

/**
 * Represents the five strategic management categories in Executive Ledger: Bank Tycoon.
 */
public enum Category {
    HUMAN_RESOURCES("Human Resources"),
    LOCATION("Location & Interior"),
    FEES("Fees & Policies"),
    AUDIENCE("Target Audience"),
    RISK("Risk Management");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable display name for this management category.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }
}
