package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import patterns.factory.StrategyFactory;

/**
 * Serializable snapshot of the entire game state for Executive Ledger: Bank Tycoon,
 * including financial metrics, calendar progress, category strategies/levels,
 * and historical data for graphing.
 */
public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private double totalAssets;
    private double cash;
    private double customerSatisfaction;
    private int currentQuarter;
    private int currentYear;
    private int movesRemaining;
    private double peakCash;
    private boolean bailoutUsed;
    private double yearlyBonusMultiplier;

    private final Map<Category, CategoryState> categories;
    private final List<Double> assetsHistory;
    private final List<Double> cashHistory;

    /**
     * Constructs a new {@code GameState} initialized with all GDD starting
     * values from {@link GameConfig}, default level-1 strategies for every
     * category, and initial history points.
     */
    public GameState() {
        this.totalAssets = GameConfig.INITIAL_TOTAL_ASSETS;
        this.cash = GameConfig.INITIAL_CASH;
        this.customerSatisfaction = GameConfig.INITIAL_SATISFACTION;
        this.currentQuarter = GameConfig.INITIAL_QUARTER;
        this.currentYear = GameConfig.INITIAL_YEAR;
        this.movesRemaining = GameConfig.MOVES_PER_QUARTER;
        this.peakCash = GameConfig.INITIAL_PEAK_CASH;
        this.bailoutUsed = false;
        this.yearlyBonusMultiplier = GameConfig.INITIAL_YEARLY_BONUS_MULTIPLIER;

        this.categories = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            this.categories.put(category, new CategoryState(StrategyFactory.getDefault(category)));
        }

        this.assetsHistory = new ArrayList<>();
        this.cashHistory = new ArrayList<>();
        recordHistory();
    }

    /**
     * Appends the current {@code totalAssets} and {@code cash} values to their
     * respective history lists for graph rendering.
     */
    public void recordHistory() {
        assetsHistory.add(totalAssets);
        cashHistory.add(cash);
    }

    /**
     * Returns the {@link CategoryState} for the specified management category.
     *
     * @param category the management category
     * @return the corresponding {@link CategoryState}
     */
    public CategoryState getCategoryState(Category category) {
        return categories.get(category);
    }

    /**
     * Returns the historical list of total assets recorded at each turn.
     *
     * @return list of historical asset values
     */
    public List<Double> getAssetsHistory() {
        return assetsHistory;
    }

    /**
     * Returns the historical list of cash balances recorded at each turn.
     *
     * @return list of historical cash values
     */
    public List<Double> getCashHistory() {
        return cashHistory;
    }

    /**
     * Returns the bank's current total assets.
     *
     * @return total assets
     */
    public double getTotalAssets() {
        return totalAssets;
    }

    /**
     * Sets the bank's total assets.
     *
     * @param totalAssets new total assets value
     */
    public void setTotalAssets(double totalAssets) {
        this.totalAssets = totalAssets;
    }

    /**
     * Returns the bank's current cash balance.
     *
     * @return current cash
     */
    public double getCash() {
        return cash;
    }

    /**
     * Sets the bank's cash balance.
     *
     * @param cash new cash value
     */
    public void setCash(double cash) {
        this.cash = cash;
    }

    /**
     * Returns the current customer satisfaction percentage (0 to 100).
     *
     * @return customer satisfaction
     */
    public double getCustomerSatisfaction() {
        return customerSatisfaction;
    }

    /**
     * Sets the customer satisfaction percentage, clamped to {@code 0..100}.
     *
     * @param customerSatisfaction new satisfaction value
     */
    public void setCustomerSatisfaction(double customerSatisfaction) {
        this.customerSatisfaction = Math.max(
                GameConfig.MIN_SATISFACTION,
                Math.min(GameConfig.MAX_SATISFACTION, customerSatisfaction));
    }

    /**
     * Returns the current quarter within the year (1 to 4).
     *
     * @return current quarter
     */
    public int getCurrentQuarter() {
        return currentQuarter;
    }

    /**
     * Sets the current quarter within the year.
     *
     * @param currentQuarter new quarter number
     */
    public void setCurrentQuarter(int currentQuarter) {
        this.currentQuarter = currentQuarter;
    }

    /**
     * Returns the current game year (1 to 5).
     *
     * @return current year
     */
    public int getCurrentYear() {
        return currentYear;
    }

    /**
     * Sets the current game year.
     *
     * @param currentYear new year number
     */
    public void setCurrentYear(int currentYear) {
        this.currentYear = currentYear;
    }

    /**
     * Returns the number of moves remaining in the current quarter.
     *
     * @return moves remaining
     */
    public int getMovesRemaining() {
        return movesRemaining;
    }

    /**
     * Sets the number of moves remaining in the current quarter.
     *
     * @param movesRemaining new moves remaining count
     */
    public void setMovesRemaining(int movesRemaining) {
        this.movesRemaining = movesRemaining;
    }

    /**
     * Returns the highest cash balance achieved so far (used for bailout).
     *
     * @return peak cash
     */
    public double getPeakCash() {
        return peakCash;
    }

    /**
     * Sets the peak cash balance achieved so far.
     *
     * @param peakCash new peak cash value
     */
    public void setPeakCash(double peakCash) {
        this.peakCash = peakCash;
    }

    /**
     * Returns whether the one-time emergency bailout has already been used.
     *
     * @return {@code true} if bailout was used, {@code false} otherwise
     */
    public boolean isBailoutUsed() {
        return bailoutUsed;
    }

    /**
     * Sets whether the one-time emergency bailout has been used.
     *
     * @param bailoutUsed bailout flag
     */
    public void setBailoutUsed(boolean bailoutUsed) {
        this.bailoutUsed = bailoutUsed;
    }

    /**
     * Returns the permanent yearly bonus multiplier applied to LTV.
     *
     * @return yearly bonus multiplier
     */
    public double getYearlyBonusMultiplier() {
        return yearlyBonusMultiplier;
    }

    /**
     * Sets the permanent yearly bonus multiplier.
     *
     * @param yearlyBonusMultiplier new yearly bonus multiplier
     */
    public void setYearlyBonusMultiplier(double yearlyBonusMultiplier) {
        this.yearlyBonusMultiplier = yearlyBonusMultiplier;
    }
}
