package patterns.factory;

import java.util.List;
import java.util.Random;
import model.GameConfig;
import model.GameEvent;

/**
 * Factory for generating random macroeconomic {@link GameEvent} instances
 * each quarter, clamped within {@link GameConfig#EVENT_MIN} and
 * {@link GameConfig#EVENT_MAX}.
 *
 * // Pattern: Factory
 */
public final class EventFactory {

    private static final List<GameEvent> TEMPLATES = List.of(
            new GameEvent("Recession", "Economic contraction dampens loan demand and yields.", 0.92),
            new GameEvent("Tech Boom", "Rapid innovation fuels high-margin corporate lending.", 1.08),
            new GameEvent("Regulatory Fine", "Compliance audit results in unexpected fee pressure.", 0.94),
            new GameEvent("Housing Bubble", "Surging real-estate activity boosts quarterly revenue.", 1.06),
            new GameEvent("Stable Quarter", "Steady macroeconomic conditions keep markets balanced.", 1.00),
            new GameEvent("Credit Crunch", "Tighter liquidity slows down asset-to-cash conversion.", 0.93)
    );

    private EventFactory() {
        // Utility class; prevent instantiation.
    }

    /**
     * Selects a random event template using streams and returns a new
     * {@link GameEvent} with a randomized multiplier clamped to
     * {@code [GameConfig.EVENT_MIN, GameConfig.EVENT_MAX]}.
     *
     * @param r the {@link Random} generator to use
     * @return a newly created {@link GameEvent}
     */
    public static GameEvent createRandom(Random r) {
        Random rng = (r != null) ? r : new Random();
        int index = rng.nextInt(TEMPLATES.size());
        GameEvent template = TEMPLATES.stream()
                .skip(index)
                .findFirst()
                .orElse(TEMPLATES.get(0));

        double jitter = (rng.nextDouble() * 0.04) - 0.02;
        double multiplier = Math.max(
                GameConfig.EVENT_MIN,
                Math.min(GameConfig.EVENT_MAX, template.getMultiplier() + jitter));

        return new GameEvent(template.getName(), template.getDescription(), multiplier);
    }
}
