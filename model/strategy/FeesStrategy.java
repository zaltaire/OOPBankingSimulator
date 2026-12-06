package model.strategy;

import model.Category;
import model.Coefficients;
import model.GameConfig;
import model.GameState;

/**
 * Fees & Policies strategies controlling {@code margin} and customer
 * satisfaction via linear and logarithmic/reverse-log scaling.
 *
 * // Pattern: Strategy
 */
public enum FeesStrategy implements CategoryStrategy {

    HIGH("High Fees", "Margin increases linearly per level; satisfaction drops logarithmically.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setMargin(Math.max(MIN_MARGIN_FLOOR, c.getMargin() + 0.0025 * level));
            double satPenalty = 2.5 * Math.log(level + 1);
            c.setNegativeSatisfaction(c.getNegativeSatisfaction() + satPenalty);
        }
    },

    LOW("Low Fees", "Margin decreases linearly per level; satisfaction grows logarithmically.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setMargin(Math.max(MIN_MARGIN_FLOOR, c.getMargin() - 0.0015 * level));
            double satBoost = 3.0 * Math.log(level + 1);
            c.setPositiveSatisfaction(c.getPositiveSatisfaction() + satBoost);
        }
    },

    DYNAMIC("Dynamic / Algorithmic", "Scales with Total Assets: larger assets lower fees, boosting satisfaction.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            double assets = (s != null) ? s.getTotalAssets() : GameConfig.INITIAL_TOTAL_ASSETS;
            double assetScale = Math.max(0.0, Math.log10(Math.max(1.0, assets / 1_000_000.0)));
            double proBoost = (1.5 + 0.4 * level) * (1.0 + assetScale);
            double marginDrag = Math.max(0.0005, (0.0025 - 0.0003 * level) * assetScale);

            c.setPositiveSatisfaction(c.getPositiveSatisfaction() + proBoost);
            c.setMargin(Math.max(MIN_MARGIN_FLOOR, c.getMargin() - marginDrag));
        }
    };

    private static final double MIN_MARGIN_FLOOR = 0.005;

    private final String displayName;
    private final String description;

    FeesStrategy(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Category getCategory() {
        return Category.FEES;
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
