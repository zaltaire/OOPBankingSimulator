package model;

import model.strategy.AudienceStrategy;
import model.strategy.CategoryStrategy;
import model.strategy.LocationStrategy;

/**
 * Evaluates cross-category synergies between Location &amp; Interior and Target
 * Audience, applying level-based percentage bonuses to {@link Coefficients}.
 */
public final class SynergyRules {

    private static final double[] DOWNTOWN_CORPORATE_LTV = {0.05, 0.10, 0.15, 0.20, 0.25};
    private static final double[] ONLINE_COMMON_OPCOST = {0.01, 0.02, 0.03, 0.04, 0.05};
    private static final double[] SUBURBAN_VIP_CASH = {0.02, 0.04, 0.06, 0.08, 0.10};

    private SynergyRules() {
        // Utility class; prevent instantiation.
    }

    /**
     * Applies any active Location &times; Audience synergy bonus to the given
     * {@link Coefficients} based on the Location category's current level (1 to 5).
     *
     * @param c the coefficients to modify
     * @param s the current game state
     */
    public static void apply(Coefficients c, GameState s) {
        if (c == null || s == null) {
            return;
        }

        CategoryState locState = s.getCategoryState(Category.LOCATION);
        CategoryState audState = s.getCategoryState(Category.AUDIENCE);
        if (locState == null || audState == null) {
            return;
        }

        CategoryStrategy loc = locState.getStrategy();
        CategoryStrategy aud = audState.getStrategy();
        int idx = Math.max(0, Math.min(GameConfig.MAX_LEVEL - 1, locState.getLevel() - 1));

        if (loc == LocationStrategy.PREMIUM_DOWNTOWN && aud == AudienceStrategy.CORPORATE) {
            c.setLtv(c.getLtv() * (1.0 + DOWNTOWN_CORPORATE_LTV[idx]));
        } else if (loc == LocationStrategy.ONLINE_DIGITAL && aud == AudienceStrategy.COMMON_FOLK) {
            c.setOpCostMultiplier(c.getOpCostMultiplier() * (1.0 - ONLINE_COMMON_OPCOST[idx]));
        } else if (loc == LocationStrategy.SUBURBAN && aud == AudienceStrategy.VIP) {
            c.setCashMultiplier(c.getCashMultiplier() * (1.0 + SUBURBAN_VIP_CASH[idx]));
        }
    }
}
