package patterns.factory;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import model.Category;
import model.strategy.AudienceStrategy;
import model.strategy.CategoryStrategy;
import model.strategy.FeesStrategy;
import model.strategy.HrStrategy;
import model.strategy.LocationStrategy;
import model.strategy.RiskStrategy;

/**
 * Factory providing available {@link CategoryStrategy} options and default
 * strategies for each {@link Category}.
 *
 * // Pattern: Factory
 */
public final class StrategyFactory {

    private static final EnumMap<Category, List<CategoryStrategy>> REGISTRY =
            new EnumMap<>(Category.class);

    static {
        REGISTRY.put(Category.HUMAN_RESOURCES, Arrays.asList(HrStrategy.values()));
        REGISTRY.put(Category.LOCATION, Arrays.asList(LocationStrategy.values()));
        REGISTRY.put(Category.FEES, Arrays.asList(FeesStrategy.values()));
        REGISTRY.put(Category.AUDIENCE, Arrays.asList(AudienceStrategy.values()));
        REGISTRY.put(Category.RISK, Arrays.asList(RiskStrategy.values()));
    }

    private StrategyFactory() {
        // Utility class; prevent instantiation.
    }

    /**
     * Returns a fresh array copy of all {@link CategoryStrategy} options
     * available for the given {@link Category}.
     *
     * @param c the management category
     * @return array of strategies for {@code c}
     */
    public static CategoryStrategy[] getOptions(Category c) {
        List<CategoryStrategy> list = REGISTRY.get(c);
        if (list == null) {
            return new CategoryStrategy[0];
        }
        return list.toArray(new CategoryStrategy[0]);
    }

    /**
     * Returns the default (first) {@link CategoryStrategy} for the given
     * {@link Category}.
     *
     * @param c the management category
     * @return the default strategy for {@code c}
     */
    public static CategoryStrategy getDefault(Category c) {
        List<CategoryStrategy> list = REGISTRY.get(c);
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("No strategies registered for category: " + c);
        }
        return list.get(0);
    }
}
