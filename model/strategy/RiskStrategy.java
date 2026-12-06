package model.strategy;

import model.Category;
import model.Coefficients;
import model.GameConfig;
import model.GameState;

/**
 * Risk Management / Quant Dept strategies controlling {@code riskFailure},
 * {@code riskEfficiency}, and {@code riskCost}.
 *
 * // Pattern: Strategy
 */
public enum RiskStrategy implements CategoryStrategy {

    BASIC("Basic Compliance", "Low department cost, but high risk failure and low asset-growth efficiency.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setRiskFailure(Math.max(0.003, 0.010 - 0.0005 * (level - 1)));
            c.setRiskEfficiency(0.85 + 0.03 * (level - 1));
            c.setRiskCost(level * GameConfig.RISK_COST_PER_LEVEL * 1.0);
        }
    },

    ADVANCED("Advanced Risk", "Moderate department cost with balanced risk failure and efficiency.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setRiskFailure(Math.max(0.0015, 0.006 - 0.0006 * (level - 1)));
            c.setRiskEfficiency(1.00 + 0.05 * (level - 1));
            c.setRiskCost(level * GameConfig.RISK_COST_PER_LEVEL * 1.5);
        }
    },

    QUANT("Quantitative / Elite", "High department cost, but minimal risk failure and superior efficiency.") {
        @Override
        public void apply(Coefficients c, int level, GameState s) {
            c.setRiskFailure(Math.max(0.0004, 0.0025 - 0.0004 * (level - 1)));
            c.setRiskEfficiency(1.15 + 0.08 * (level - 1));
            c.setRiskCost(level * GameConfig.RISK_COST_PER_LEVEL * 2.5);
        }
    };

    private final String displayName;
    private final String description;

    RiskStrategy(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Category getCategory() {
        return Category.RISK;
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
