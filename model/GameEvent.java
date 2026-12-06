package model;

import java.util.Locale;

/**
 * Immutable representation of a random macroeconomic event occurring at the
 * end of a quarter, applying a temporary multiplier to revenue conversion.
 */
public class GameEvent {

    private final String name;
    private final String description;
    private final double multiplier;

    /**
     * Constructs a {@code GameEvent} with the specified name, description,
     * and revenue multiplier.
     *
     * @param name        the event title (e.g., "Recession")
     * @param description a short description of the event
     * @param multiplier  the revenue conversion multiplier (e.g., 0.93)
     */
    public GameEvent(String name, String description, double multiplier) {
        this.name = name;
        this.description = description;
        this.multiplier = multiplier;
    }

    /**
     * Returns the event name.
     *
     * @return the event name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the event description.
     *
     * @return the event description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the revenue conversion multiplier for this quarter.
     *
     * @return the multiplier
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Returns a formatted summary of the event's effect, e.g.
     * {@code "Recession: revenue conversion x0.93 (-7%)"}.
     *
     * @return formatted effect text
     */
    public String getEffectText() {
        long pct = Math.round((multiplier - 1.0) * 100.0);
        String sign = pct >= 0 ? "+" : "";
        return String.format(Locale.US, "%s: revenue conversion x%.2f (%s%d%%)",
                name, multiplier, sign, pct);
    }
}
