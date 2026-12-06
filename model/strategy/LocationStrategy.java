package model.strategy;

import model.Category;
import model.Coefficients;
import model.GameState;

/**
 * Location & Interior strategies controlling operational cost multipliers,
 * LTV, and margin. Cross-category synergies with Target Audience are handled
 * separately by {@link model.SynergyRules}.
 *
 * // Pattern: Strategy
 */
public enum LocationStrategy implements CategoryStrategy {

    SUBURBAN("Suburban / Standard", "Balanced location with steady costs and no major penalties.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setMargin(c.getMargin() + 0.001 * level);
            c.setPositiveSatisfaction(c.getPositiveSatisfaction() + 0.5 * level);
        }
    },

    PREMIUM_DOWNTOWN("Premium Downtown", "High operational cost, but boosts LTV and margin. Synergizes with Corporate.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setOpCostMultiplier(c.getOpCostMultiplier() * (1.15 + 0.05 * level));
            c.setLtv(c.getLtv() + 0.04 * level);
            c.setMargin(c.getMargin() + 0.002 * level);
        }
    },

    ONLINE_DIGITAL("Online / Digital", "Low operational cost and strong margin scaling. Synergizes with Common Folk.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setOpCostMultiplier(c.getOpCostMultiplier() * (0.90 - 0.03 * level));
            c.setMargin(c.getMargin() + 0.0025 * level);
        }
    };

    private final String displayName;
    private final String description;

    LocationStrategy(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Category getCategory() {
        return Category.LOCATION;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDisplayName() {
        return displayName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescription() {
        return description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isUnlocked(GameState s) {
        return true;
    }
}
