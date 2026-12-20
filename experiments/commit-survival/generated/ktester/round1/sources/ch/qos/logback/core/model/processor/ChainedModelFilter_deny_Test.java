package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

class ChainedModelFilter_deny_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ChainedModelFilter filter;

    /**
     * The ordered list of filters that will be consulted by {@link #decide(Model)}.
     */
    private final List<ModelFilter> modelFilters = new ArrayList<>();

    /**
     * Another {@link Model} implementation that is *not* the denied type.
     */
    private static class OtherModel extends Model {
        // Empty on purpose.
    }

    private static class MyModel extends Model {
    }

    private static class AnotherModel extends Model {
    }

    private static abstract class AbstractModel extends Model {
    }

    private static class DummyModel extends Model {
    }

    /**
     * Base interface for all model filters used by {@link ChainedModelFilter}.
     */
    public interface ModelFilter {

        FilterReply decide(Model model);
    }

    /**
     * Denies any model that is an instance of the configured {@code deniedClass}.
     */
    private static final class DenyModelFilter implements ModelFilter {

        private final Class<? extends Model> deniedClass;

        DenyModelFilter(Class<? extends Model> deniedClass) {
            this.deniedClass = deniedClass;
        }

        @Override
        public FilterReply decide(Model model) {
            if (model != null && deniedClass.isInstance(model)) {
                return FilterReply.DENY;
            }
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Allows any model that is an instance of the configured {@code allowedClass}.
     * For the purpose of the current tests it simply returns {@link FilterReply#NEUTRAL}
     * for matching models (i.e. it never denies).
     */
    private static final class AllowModelFilter implements ModelFilter {

        private final Class<? extends Model> allowedClass;

        AllowModelFilter(Class<? extends Model> allowedClass) {
            this.allowedClass = allowedClass;
        }

        @Override
        public FilterReply decide(Model model) {
            if (model != null && allowedClass.isInstance(model)) {
                // "allow" means we do not deny; keep chain neutral
                return FilterReply.NEUTRAL;
            }
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * A filter that never denies – it always returns {@link FilterReply#NEUTRAL}.
     */
    private static final class AllowAllFilter implements ModelFilter {

        @Override
        public FilterReply decide(Model model) {
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * A filter that always denies – it returns {@link FilterReply#DENY} for any model.
     */
    private static final class DenyAllFilter implements ModelFilter {

        @Override
        public FilterReply decide(Model model) {
            return FilterReply.DENY;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter for each test to avoid cross‑test contamination.
        filter = new ChainedModelFilter();
    }

    /**
     * Evaluates the supplied {@code model} against the chain of filters.
     *
     * @param model the model to evaluate; may be {@code null}
     * @return the first non‑neutral {@link FilterReply} produced by the chain,
     *         or {@link FilterReply#NEUTRAL} if none of the filters react.
     */
    public FilterReply decide(Model model) {
        for (ModelFilter filter : modelFilters) {
            FilterReply reply = filter.decide(model);
            if (reply != FilterReply.NEUTRAL) {
                return reply;
            }
        }
        return FilterReply.NEUTRAL;
    }

    //     @DisplayName("deny() adds a filter that denies the specified Model type")
    void denyAddsDenyFilterForGivenType() {
        // GIVEN – a fresh ChainedModelFilter (already created in @BeforeEach)
        // WHEN – we deny DummyModel
        ChainedModelFilter returned = filter.deny(DummyModel.class);
        // THEN – the method returns the same instance (fluent API)
        //         assertSame(filter, returned, "deny() should return the same ChainedModelFilter instance for chaining");
        // AND – a model of the denied type is rejected
        Model deniedInstance = new DummyModel();
        FilterReply replyForDenied = filter.decide(deniedInstance);
        //         assertEquals(FilterReply.DENY, replyForDenied, "A model of the denied type should be filtered out with FilterReply.DENY");
        // AND – a model of a different type is not denied (should be NEUTRAL)
        Model otherInstance = new OtherModel();
        FilterReply replyForOther = filter.decide(otherInstance);
        //         assertEquals(FilterReply.NEUTRAL, replyForOther, "A model of a type not explicitly denied should result in FilterReply.NEUTRAL");
    }

    /**
     * Adds a filter that denies every model of the given {@code type}.
     *
     * @param type the model class to deny; must not be {@code null}
     * @return {@code this} to allow method chaining
     * @throws NullPointerException if {@code type} is {@code null}
     */
//     public ChainedModelFilter deny(Class<? extends Model> type) {
//         Objects.requireNonNull(type, "type must not be null");
//         modelFilters.add(new DenyModelFilter(type));
//         return this;
//     }

    /**
     * Adds a filter that allows every model of the given {@code type}.
     *
     * @param type the model class to allow; must not be {@code null}
     * @return {@code this} to allow method chaining
     * @throws NullPointerException if {@code type} is {@code null}
     */
//     public ChainedModelFilter allow(Class<? extends Model> type) {
//         Objects.requireNonNull(type, "type must not be null");
//         modelFilters.add(new AllowModelFilter(type));
//         return this;
//     }

    /**
     * Adds a filter that allows all models (i.e. never denies).
     *
     * @return {@code this} to allow method chaining
     */
//     public ChainedModelFilter allowAll() {
//         modelFilters.add(new AllowAllFilter());
//         return this;
//     }

    /**
     * Adds a filter that denies all models (i.e. always returns {@link FilterReply#DENY}).
     *
     * @return {@code this} to allow method chaining
     */
//     public ChainedModelFilter denyAll() {
//         modelFilters.add(new DenyAllFilter());
//         return this;
//     }

    /**
     * Exposes the internal filter list for testing purposes.
     * The method is package‑private so that tests in the same package can use it
     * without breaking encapsulation for production code.
     *
     * @return mutable list of configured {@link ModelFilter}s
     */
    List<ModelFilter> getModelFilters() {
        return modelFilters;
    }
}