package model;

/**
 * Mutable container holding all effective financial and satisfaction
 * coefficients for a single quarter, assembled by applying active strategies
 * and synergy rules to neutral base values.
 */
public class Coefficients {

    private double margin;
    private double baseSalary;
    private double hrModifier;
    private double riskCost;
    private double riskFailure;
    private double riskEfficiency;
    private double ltv;
    private double assetGrowthMultiplier;
    private double cashMultiplier;
    private double opCostMultiplier;
    private double positiveSatisfaction;
    private double negativeSatisfaction;

    /**
     * Constructs a {@code Coefficients} instance initialized to neutral base
     * values from {@link GameConfig}.
     */
    public Coefficients() {
        this.margin = GameConfig.BASE_MARGIN;
        this.baseSalary = GameConfig.BASE_SALARY;
        this.hrModifier = 1.0;
        this.riskCost = 0.0;
        this.riskFailure = GameConfig.BASE_RISK_FAILURE;
        this.riskEfficiency = GameConfig.BASE_RISK_EFFICIENCY;
        this.ltv = GameConfig.BASE_LTV;
        this.assetGrowthMultiplier = 1.0;
        this.cashMultiplier = 1.0;
        this.opCostMultiplier = 1.0;
        this.positiveSatisfaction = 0.0;
        this.negativeSatisfaction = 0.0;
    }

    /**
     * Returns the effective profit margin coefficient.
     *
     * @return the margin coefficient
     */
    public double getMargin() {
        return margin;
    }

    /**
     * Sets the effective profit margin coefficient.
     *
     * @param margin the margin coefficient
     */
    public void setMargin(double margin) {
        this.margin = margin;
    }

    /**
     * Returns the base salary cost.
     *
     * @return the base salary
     */
    public double getBaseSalary() {
        return baseSalary;
    }

    /**
     * Sets the base salary cost.
     *
     * @param baseSalary the base salary
     */
    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    /**
     * Returns the HR operational cost modifier.
     *
     * @return the HR modifier
     */
    public double getHrModifier() {
        return hrModifier;
    }

    /**
     * Sets the HR operational cost modifier.
     *
     * @param hrModifier the HR modifier
     */
    public void setHrModifier(double hrModifier) {
        this.hrModifier = hrModifier;
    }

    /**
     * Returns the risk management department cost.
     *
     * @return the risk cost
     */
    public double getRiskCost() {
        return riskCost;
    }

    /**
     * Sets the risk management department cost.
     *
     * @param riskCost the risk cost
     */
    public void setRiskCost(double riskCost) {
        this.riskCost = riskCost;
    }

    /**
     * Returns the risk failure coefficient (fraction of assets lost to risk).
     *
     * @return the risk failure coefficient
     */
    public double getRiskFailure() {
        return riskFailure;
    }

    /**
     * Sets the risk failure coefficient.
     *
     * @param riskFailure the risk failure coefficient
     */
    public void setRiskFailure(double riskFailure) {
        this.riskFailure = riskFailure;
    }

    /**
     * Returns the risk management efficiency multiplier for asset growth.
     *
     * @return the risk efficiency
     */
    public double getRiskEfficiency() {
        return riskEfficiency;
    }

    /**
     * Sets the risk management efficiency multiplier for asset growth.
     *
     * @param riskEfficiency the risk efficiency
     */
    public void setRiskEfficiency(double riskEfficiency) {
        this.riskEfficiency = riskEfficiency;
    }

    /**
     * Returns the Loan-to-Value (LTV) coefficient.
     *
     * @return the LTV coefficient
     */
    public double getLtv() {
        return ltv;
    }

    /**
     * Sets the Loan-to-Value (LTV) coefficient.
     *
     * @param ltv the LTV coefficient
     */
    public void setLtv(double ltv) {
        this.ltv = ltv;
    }

    /**
     * Returns the asset growth multiplier.
     *
     * @return the asset growth multiplier
     */
    public double getAssetGrowthMultiplier() {
        return assetGrowthMultiplier;
    }

    /**
     * Sets the asset growth multiplier.
     *
     * @param assetGrowthMultiplier the asset growth multiplier
     */
    public void setAssetGrowthMultiplier(double assetGrowthMultiplier) {
        this.assetGrowthMultiplier = assetGrowthMultiplier;
    }

    /**
     * Returns the cash generation multiplier.
     *
     * @return the cash multiplier
     */
    public double getCashMultiplier() {
        return cashMultiplier;
    }

    /**
     * Sets the cash generation multiplier.
     *
     * @param cashMultiplier the cash multiplier
     */
    public void setCashMultiplier(double cashMultiplier) {
        this.cashMultiplier = cashMultiplier;
    }

    /**
     * Returns the operational cost multiplier.
     *
     * @return the operational cost multiplier
     */
    public double getOpCostMultiplier() {
        return opCostMultiplier;
    }

    /**
     * Sets the operational cost multiplier.
     *
     * @param opCostMultiplier the operational cost multiplier
     */
    public void setOpCostMultiplier(double opCostMultiplier) {
        this.opCostMultiplier = opCostMultiplier;
    }

    /**
     * Returns the accumulated positive customer satisfaction factor.
     *
     * @return the positive satisfaction factor
     */
    public double getPositiveSatisfaction() {
        return positiveSatisfaction;
    }

    /**
     * Sets the accumulated positive customer satisfaction factor.
     *
     * @param positiveSatisfaction the positive satisfaction factor
     */
    public void setPositiveSatisfaction(double positiveSatisfaction) {
        this.positiveSatisfaction = positiveSatisfaction;
    }

    /**
     * Returns the accumulated negative customer satisfaction factor.
     *
     * @return the negative satisfaction factor
     */
    public double getNegativeSatisfaction() {
        return negativeSatisfaction;
    }

    /**
     * Sets the accumulated negative customer satisfaction factor.
     *
     * @param negativeSatisfaction the negative satisfaction factor
     */
    public void setNegativeSatisfaction(double negativeSatisfaction) {
        this.negativeSatisfaction = negativeSatisfaction;
    }

    /**
     * Returns a string representation of all coefficients for debugging.
     *
     * @return a formatted string of coefficient values
     */
    @Override
    public String toString() {
        return "Coefficients{"
                + "margin=" + margin
                + ", baseSalary=" + baseSalary
                + ", hrModifier=" + hrModifier
                + ", riskCost=" + riskCost
                + ", riskFailure=" + riskFailure
                + ", riskEfficiency=" + riskEfficiency
                + ", ltv=" + ltv
                + ", assetGrowthMultiplier=" + assetGrowthMultiplier
                + ", cashMultiplier=" + cashMultiplier
                + ", opCostMultiplier=" + opCostMultiplier
                + ", positiveSatisfaction=" + positiveSatisfaction
                + ", negativeSatisfaction=" + negativeSatisfaction
                + '}';
    }
}
