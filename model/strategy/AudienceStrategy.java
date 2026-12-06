package model.strategy;

import model.Category;
import model.Coefficients;
import model.GameState;

/**
 * Target Audience strategies providing strong base bonuses with no downsides
 * and slow per-level scaling.
 *
 * // Pattern: Strategy
 */
public enum AudienceStrategy implements CategoryStrategy {

    COMMON_FOLK("Common Folk", "Large base bonus to profit margin; grows slowly with level.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setMargin(c.getMargin() + 0.008 + 0.0005 * (level - 1));
        }
    },

    VIP("VIP Clients", "Large base bonus to Asset Growth multiplier; grows slowly with level.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setAssetGrowthMultiplier(c.getAssetGrowthMultiplier() + 0.25 + 0.02 * (level - 1));
        }
    },

    CORPORATE("Corporate", "Large base bonus to LTV coefficient; grows slowly with level.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setLtv(c.getLtv() + 0.30 + 0.03 * (level - 1));
        }
    };

    private final String displayName;
    private final String description;

    AudienceStrategy(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Category getCategory() {
        return Category.AUDIENCE;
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
