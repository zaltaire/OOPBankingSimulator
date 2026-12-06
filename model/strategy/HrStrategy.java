package model.strategy;

import model.Category;
import model.Coefficients;
import model.GameConfig;
import model.GameState;

/**
 * Human Resources strategies controlling staff cost ({@code hrModifier},
 * {@code baseSalary}) and productivity ({@code margin}, customer satisfaction).
 *
 * // Pattern: Strategy
 */
public enum HrStrategy implements CategoryStrategy {

    CHEAP("Cheap Staffing", "Low salary costs, but lower productivity and customer satisfaction.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            double conFactor = 0.65 * Math.log(level + 1);
            c.setHrModifier(c.getHrModifier() * conFactor);
            double satPenalty = 1.5 * Math.pow(1.25, level);
            c.setNegativeSatisfaction(c.getNegativeSatisfaction() + satPenalty);
        }
    },

    EXPENSIVE("Executive Talent", "Requires Cash >= 20% of Total Assets. High cost, massive productivity & satisfaction boost.") {
        @Override
        public boolean isUnlocked(GameState s) {
            return s != null && s.getCash() >= GameConfig.EXPENSIVE_HR_CASH_RATIO * s.getTotalAssets();
        }

        @Override
        public void apply(Coefficients c, int level, GameState s) {
            double conFactor = 1.60 * Math.log(level + 1);
            c.setHrModifier(c.getHrModifier() * conFactor);
            double marginBoost = 0.004 * Math.pow(1.25, level);
            double satBoost = 3.0 * Math.pow(1.25, level);
            c.setMargin(c.getMargin() + marginBoost);
            c.setPositiveSatisfaction(c.getPositiveSatisfaction() + satBoost);
        }
    },

    HUNTER("Commission Hunters", "Lower fixed base salary; compensation tied to performance with higher margin.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            double conFactor = 0.90 * Math.log(level + 1);
            c.setBaseSalary(c.getBaseSalary() * 0.70);
            c.setHrModifier(c.getHrModifier() * conFactor);
            double marginBoost = 0.0025 * Math.pow(1.25, level);
            c.setMargin(c.getMargin() + marginBoost);
        }
    };

    private final String displayName;
    private final String description;

    HrStrategy(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Category getCategory() {
        return Category.HUMAN_RESOURCES;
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
