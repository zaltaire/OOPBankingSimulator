package model;

/**
 * Immutable summary of a completed quarter's financial results, state changes,
 * macroeconomic event, and end-of-turn status flags.
 */
public class QuarterReport {

    private final int year;
    private final int quarter;
    private final GameEvent event;
    private final double revenue;
    private final double opCost;
    private final double riskLoss;
    private final double netProfit;
    private final double assetGrowth;
    private final double cashBefore;
    private final double cashAfter;
    private final double assetsBefore;
    private final double assetsAfter;
    private final double satisfactionBefore;
    private final double satisfactionAfter;
    private final boolean bailoutTriggered;
    private final boolean gameOver;
    private final boolean bankrupt;

    /**
     * Constructs an immutable {@code QuarterReport} with all quarterly metrics
     * and status flags.
     *
     * @param year               the year of the completed quarter
     * @param quarter            the quarter number (1 to 4)
     * @param event              the macroeconomic event that occurred
     * @param revenue            gross revenue for the quarter
     * @param opCost             total operational costs for the quarter
     * @param riskLoss           losses due to risk/fraud
     * @param netProfit          net profit ({@code revenue - opCost - riskLoss})
     * @param assetGrowth        change in total assets from net profit
     * @param cashBefore         cash balance before the quarter
     * @param cashAfter          cash balance after the quarter (and any bailout)
     * @param assetsBefore       total assets before the quarter
     * @param assetsAfter        total assets after the quarter
     * @param satisfactionBefore customer satisfaction before the quarter
     * @param satisfactionAfter  customer satisfaction after the quarter
     * @param bailoutTriggered   {@code true} if the emergency bailout fired
     * @param gameOver           {@code true} if the game ended this quarter
     * @param bankrupt           {@code true} if the game ended due to bankruptcy
     */
    public QuarterReport(
            int year,
            int quarter,
            GameEvent event,
            double revenue,
            double opCost,
            double riskLoss,
            double netProfit,
            double assetGrowth,
            double cashBefore,
            double cashAfter,
            double assetsBefore,
            double assetsAfter,
            double satisfactionBefore,
            double satisfactionAfter,
            boolean bailoutTriggered,
            boolean gameOver,
            boolean bankrupt) {
        this.year = year;
        this.quarter = quarter;
        this.event = event;
        this.revenue = revenue;
        this.opCost = opCost;
        this.riskLoss = riskLoss;
        this.netProfit = netProfit;
        this.assetGrowth = assetGrowth;
        this.cashBefore = cashBefore;
        this.cashAfter = cashAfter;
        this.assetsBefore = assetsBefore;
        this.assetsAfter = assetsAfter;
        this.satisfactionBefore = satisfactionBefore;
        this.satisfactionAfter = satisfactionAfter;
        this.bailoutTriggered = bailoutTriggered;
        this.gameOver = gameOver;
        this.bankrupt = bankrupt;
    }

    /** @return the year of the completed quarter */
    public int getYear() {
        return year;
    }

    /** @return the quarter number (1 to 4) */
    public int getQuarter() {
        return quarter;
    }

    /** @return the macroeconomic {@link GameEvent} for this quarter */
    public GameEvent getEvent() {
        return event;
    }

    /** @return gross revenue */
    public double getRevenue() {
        return revenue;
    }

    /** @return total operational costs */
    public double getOpCost() {
        return opCost;
    }

    /** @return risk losses */
    public double getRiskLoss() {
        return riskLoss;
    }

    /** @return net profit */
    public double getNetProfit() {
        return netProfit;
    }

    /** @return asset growth */
    public double getAssetGrowth() {
        return assetGrowth;
    }

    /** @return cash before the quarter */
    public double getCashBefore() {
        return cashBefore;
    }

    /** @return cash after the quarter */
    public double getCashAfter() {
        return cashAfter;
    }

    /** @return total assets before the quarter */
    public double getAssetsBefore() {
        return assetsBefore;
    }

    /** @return total assets after the quarter */
    public double getAssetsAfter() {
        return assetsAfter;
    }

    /** @return customer satisfaction before the quarter */
    public double getSatisfactionBefore() {
        return satisfactionBefore;
    }

    /** @return customer satisfaction after the quarter */
    public double getSatisfactionAfter() {
        return satisfactionAfter;
    }

    /** @return {@code true} if the one-time bailout was triggered */
    public boolean isBailoutTriggered() {
        return bailoutTriggered;
    }

    /** @return {@code true} if the game ended this quarter */
    public boolean isGameOver() {
        return gameOver;
    }

    /** @return {@code true} if the bank went bankrupt */
    public boolean isBankrupt() {
        return bankrupt;
    }

    /**
     * Returns the net change in cash ({@code cashAfter - cashBefore}).
     *
     * @return cash change
     */
    public double getCashChange() {
        return cashAfter - cashBefore;
    }

    /**
     * Returns the net change in total assets ({@code assetsAfter - assetsBefore}).
     *
     * @return asset change
     */
    public double getAssetChange() {
        return assetsAfter - assetsBefore;
    }

    /**
     * Returns the net change in customer satisfaction
     * ({@code satisfactionAfter - satisfactionBefore}).
     *
     * @return satisfaction change
     */
    public double getSatisfactionChange() {
        return satisfactionAfter - satisfactionBefore;
    }
}
