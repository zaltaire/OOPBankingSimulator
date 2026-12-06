package model;

/**
 * Stateless financial calculation engine implementing all GDD Section 2
 * formulas (revenue, operational costs, risk losses, net profit, asset growth,
 * satisfaction, and final score).
 */
public class FinanceEngine {

    /**
     * Assembles the effective {@link Coefficients} for the given {@link GameState}
     * by applying every category's active strategy, cross-category
     * {@link SynergyRules}, and the permanent yearly bonus multiplier.
     *
     * @param s the current game state
     * @return the computed {@link Coefficients}
     */
    public Coefficients buildCoefficients(GameState s) {
        Coefficients c = new Coefficients();
        for (Category cat : Category.values()) {
            CategoryState cs = s.getCategoryState(cat);
            if (cs != null && cs.getStrategy() != null) {
                cs.getStrategy().apply(c, cs.getLevel(), s);
            }
        }
        SynergyRules.apply(c, s);
        c.setLtv(c.getLtv() * s.getYearlyBonusMultiplier());
        return c;
    }

    /**
     * Executes one quarter's financial simulation on {@code s} using {@code e},
     * updating assets, cash, peak cash, customer satisfaction, and history.
     * Bankruptcy and year-end transitions are handled separately by {@link GameModel}.
     *
     * @param s the mutable game state
     * @param e the macroeconomic event for this quarter
     * @return an immutable {@link QuarterReport} summarizing the quarter
     */
    public QuarterReport runQuarter(GameState s, GameEvent e) {
        Coefficients c = buildCoefficients(s);

        double assetsBefore = s.getTotalAssets();
        double cashBefore = s.getCash();
        double satBefore = s.getCustomerSatisfaction();

        double revenue = assetsBefore * c.getMargin() * c.getCashMultiplier() * e.getMultiplier();
        double opCost = (c.getBaseSalary() * c.getHrModifier() + c.getRiskCost() * c.getHrModifier())
                * c.getOpCostMultiplier();
        double riskLoss = assetsBefore * c.getRiskFailure();
        double netProfit = revenue - opCost - riskLoss;
        double assetGrowth = netProfit * c.getRiskEfficiency() * c.getLtv() * c.getAssetGrowthMultiplier();

        s.setTotalAssets(assetsBefore + assetGrowth);
        s.setCash(cashBefore + netProfit);
        if (s.getCash() > s.getPeakCash()) {
            s.setPeakCash(s.getCash());
        }

        double sat = 50.0
                + (Math.log(1.0 + c.getPositiveSatisfaction()) * 10.0)
                - (Math.log(1.0 + c.getNegativeSatisfaction()) * 5.0);
        s.setCustomerSatisfaction(sat);

        s.recordHistory();

        return new QuarterReport(
                s.getCurrentYear(),
                s.getCurrentQuarter(),
                e,
                revenue,
                opCost,
                riskLoss,
                netProfit,
                assetGrowth,
                cashBefore,
                s.getCash(),
                assetsBefore,
                s.getTotalAssets(),
                satBefore,
                s.getCustomerSatisfaction(),
                false,
                false,
                false);
    }

    /**
     * Calculates the end-of-game Final Score using GDD Formula H:
     * {@code cash + (totalAssets * ltv * margin * 0.05)}.
     *
     * @param s the final game state
     * @return the calculated final score
     */
    public double calculateFinalScore(GameState s) {
        Coefficients c = buildCoefficients(s);
        return s.getCash()
                + (s.getTotalAssets() * c.getLtv() * c.getMargin() * GameConfig.FINAL_SCORE_ASSET_WEIGHT);
    }
}
