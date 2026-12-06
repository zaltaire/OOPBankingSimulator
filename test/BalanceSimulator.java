package test;

import exceptions.MaxLevelReachedException;
import exceptions.NoMovesRemainingException;
import exceptions.StrategyLockedException;
import java.util.Locale;
import java.util.Random;
import model.Category;
import model.GameConfig;
import model.GameModel;
import model.QuarterReport;
import model.strategy.CategoryStrategy;

/**
 * Headless balance simulator that runs 1,000 games per scripted policy
 * directly against {@link GameModel} to evaluate {@link GameConfig} tuning.
 */
public class BalanceSimulator {

    private static final int GAMES_PER_POLICY = 1000;

    private interface Policy {
        void playTurn(GameModel model, Random rng);
    }

    /**
     * Runs the simulation for all scripted policies and prints summary statistics.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        runPolicy("Do Nothing", (model, rng) -> {
            // Spend no moves.
        });

        runPolicy("Always Level Risk", (model, rng) -> {
            while (model.getState().getMovesRemaining() > 0
                    && model.getState().getCategoryState(Category.RISK).getLevel() < GameConfig.MAX_LEVEL) {
                try {
                    model.levelUp(Category.RISK);
                } catch (NoMovesRemainingException | MaxLevelReachedException e) {
                    break;
                }
            }
        });

        runPolicy("Random Legal Moves", (model, rng) -> {
            Category[] categories = Category.values();
            for (int m = 0; m < GameConfig.MOVES_PER_QUARTER; m++) {
                if (model.getState().getMovesRemaining() <= 0) {
                    break;
                }
                Category cat = categories[rng.nextInt(categories.length)];
                if (rng.nextBoolean()
                        && model.getState().getCategoryState(cat).getLevel() < GameConfig.MAX_LEVEL) {
                    try {
                        model.levelUp(cat);
                    } catch (NoMovesRemainingException | MaxLevelReachedException e) {
                        // Move skipped if constraints changed.
                    }
                } else {
                    CategoryStrategy[] options = model.getAvailableStrategies(cat);
                    CategoryStrategy chosen = options[rng.nextInt(options.length)];
                    if (chosen.isUnlocked(model.getState())) {
                        try {
                            model.changeStrategy(cat, chosen);
                        } catch (NoMovesRemainingException | StrategyLockedException e) {
                            // Move skipped if locked or out of moves.
                        }
                    }
                }
            }
        });
    }

    private static void runPolicy(String name, Policy policy) {
        Random rng = new Random(42L);
        double sum = 0.0;
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        int bankruptcies = 0;
        int bailouts = 0;

        for (int g = 0; g < GAMES_PER_POLICY; g++) {
            GameModel model = new GameModel();
            while (!model.isGameOver()) {
                policy.playTurn(model, rng);
                QuarterReport report = model.endQuarter();
                if (report.isBailoutTriggered()) {
                    bailouts++;
                }
            }
            if (model.isBankrupt()) {
                bankruptcies++;
            }
            double score = model.getFinalScore();
            sum += score;
            min = Math.min(min, score);
            max = Math.max(max, score);
        }

        double avg = sum / GAMES_PER_POLICY;
        double bankruptcyRate = (bankruptcies * 100.0) / GAMES_PER_POLICY;
        System.out.printf(
                Locale.US,
                "%-20s | Avg: %12.0f | Min: %12.0f | Max: %12.0f | Bankrupt: %5.1f%% | Bailouts: %d%n",
                name, avg, min, max, bankruptcyRate, bailouts);
    }
}
