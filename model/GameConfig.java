package model;

/**
 * Central configuration class holding all immutable game constants, initial
 * state values, and starting balance coefficients for Executive Ledger: Bank Tycoon.
 */
public final class GameConfig {

    private GameConfig() {
        // Utility class; prevent instantiation.
    }

    // --- Initial GDD Game State Values ---
    public static final double INITIAL_TOTAL_ASSETS = 3_000_000.0;
    public static final double INITIAL_CASH = 200_000.0;
    public static final double INITIAL_SATISFACTION = 50.0;
    public static final double MIN_SATISFACTION = 0.0;
    public static final double MAX_SATISFACTION = 100.0;
    public static final int INITIAL_QUARTER = 1;
    public static final int INITIAL_YEAR = 1;
    public static final double INITIAL_PEAK_CASH = 200_000.0;
    public static final double INITIAL_YEARLY_BONUS_MULTIPLIER = 1.0;

    // --- Core Game Rules & Limits ---
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 5;
    public static final int MOVES_PER_QUARTER = 3;
    public static final int QUARTERS_PER_YEAR = 4;
    public static final int TOTAL_YEARS = 5;
    public static final double BAILOUT_FRACTION = 0.6;
    public static final double EXPENSIVE_HR_CASH_RATIO = 0.20;
    public static final double EVENT_MIN = 0.90;
    public static final double EVENT_MAX = 1.10;
    public static final double YEARLY_BONUS_STEP = 0.02;

    // --- Base Coefficients (Starting values; will be tuned during balancing) ---
    public static final double BASE_MARGIN = 0.02;
    public static final double BASE_SALARY = 25_000.0;
    public static final double RISK_COST_PER_LEVEL = 5_000.0;
    public static final double BASE_RISK_FAILURE = 0.006;
    public static final double BASE_RISK_EFFICIENCY = 1.0;
    public static final double BASE_LTV = 1.0;
    public static final double FINAL_SCORE_ASSET_WEIGHT = 0.05;
}
