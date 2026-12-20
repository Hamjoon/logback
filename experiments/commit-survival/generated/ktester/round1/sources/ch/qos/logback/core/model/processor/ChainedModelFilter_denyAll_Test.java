package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.spi.FilterReply;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ChainedModelFilter_denyAll_Test {

    private ChainedModelFilter filter;

    /* package‑private on purpose – the test class accesses it directly */
    List<ModelFilter> modelFilters = new ArrayList<>();

    /**
     * Base class for all model objects used in the tests.
     */
    public static abstract class Model {
        // No behaviour required for the tests.
    }

    /**
     * Functional interface used by the chain.
     */
    public interface ModelFilter {

        FilterReply decide(Model model);
    }

    /**
     * Accepts a specific model class, otherwise neutral.
     */
    private static final class AllowModelFilter implements ModelFilter {

        private final Class<? extends Model> allowed;

        AllowModelFilter(Class<? extends Model> allowed) {
            this.allowed = allowed;
        }

        @Override
        public FilterReply decide(Model model) {
            return (model != null && allowed.isInstance(model)) ? FilterReply.ACCEPT : FilterReply.NEUTRAL;
        }
    }

    /**
     * Denies a specific model class, otherwise neutral.
     */
    private static final class DenyModelFilter implements ModelFilter {

        private final Class<? extends Model> denied;

        DenyModelFilter(Class<? extends Model> denied) {
            this.denied = denied;
        }

        @Override
        public FilterReply decide(Model model) {
            return (model != null && denied.isInstance(model)) ? FilterReply.DENY : FilterReply.NEUTRAL;
        }
    }

    /**
     * Accepts every model.
     */
    private static final class AllowAllModelFilter implements ModelFilter {

        @Override
        public FilterReply decide(Model model) {
            return FilterReply.ACCEPT;
        }
    }

    /**
     * Denies every model – highest precedence.
     */
    private static final class DenyAllModelFilter implements ModelFilter {

        @Override
        public FilterReply decide(Model model) {
            return FilterReply.DENY;
        }
    }

    /* --------------------------------------------------------------
 * JUnit test class for ChainedModelFilter
 * -------------------------------------------------------------- */
    class ChainedModelFilterTest {

        private ChainedModelFilter filter;

        @BeforeEach
        void setup() {
            filter = new ChainedModelFilter();
        }

        @AfterEach
        void teardown() {
            filter = null;
        }

        /* Dummy model classes used in the tests */
//         private static class DummyModel extends ChainedModelFilter.Model {
        }

//         private static class SomeModel extends ChainedModelFilter.Model {
        }

//         private static class OtherModel extends ChainedModelFilter.Model {
        }

//         @Test
//         void denyAllAddsDenyAllModelFilterAndReturnsSelf() {
//             ChainedModelFilter returned = filter.denyAll();
//             assertSame(filter, returned, "denyAll() should return the same instance");
//             assertEquals(1, filter.modelFilters.size(), "modelFilters should contain exactly one element after denyAll()");
//             assertTrue(filter.modelFilters.get(0) instanceof ChainedModelFilter.DenyAllModelFilter, "The added filter must be an instance of DenyAllModelFilter");
//         }

//         @Test
//         void denyAllCanBeCalledMultipleTimes() {
//             filter.denyAll();
//             filter.denyAll();
//             assertEquals(2, filter.modelFilters.size(), "Calling denyAll() twice should add two filters");
//             assertTrue(filter.modelFilters.get(0) instanceof ChainedModelFilter.DenyAllModelFilter);
//             assertTrue(filter.modelFilters.get(1) instanceof ChainedModelFilter.DenyAllModelFilter);
//         }

//         @Test
//         @DisplayName("denyAll after other configuration methods still denies everything")
//         void denyAllAfterAllowStillDeniesAll() {
//             filter.allow(SomeModel.class);
//             filter.denyAll();
//             assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "DenyAllModelFilter should override previous allow rule");
//             assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "DenyAllModelFilter should deny models not previously allowed");
//         }

//         @Test
//         @DisplayName("denyAll followed by allow still results in DENY (deny has precedence)")
//         void denyAllThenAllowDoesNotOverrideDeny() {
//             filter.denyAll();
//             filter.allow(SomeModel.class);
//             assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "Existing DenyAllModelFilter must keep precedence over later allow");
//             assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "Existing DenyAllModelFilter must keep precedence over later allow");
//         }

//         @Test
//         @DisplayName("denyAll followed by allowAll still results in DENY")
//         void denyAllThenAllowAllDoesNotOverrideDeny() {
//             filter.denyAll();
//             filter.allowAll();
//             assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "DenyAllModelFilter must dominate over subsequent allowAll");
//             assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "DenyAllModelFilter must dominate over subsequent allowAll");
//         }

//         @Test
//         @DisplayName("denyAll after a specific deny still denies everything")
//         void denyAllAfterSpecificDenySupersedes() {
//             filter.deny(SomeModel.class);
//             filter.denyAll();
//             assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "Global deny should supersede the specific deny");
//             assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "Global deny should affect all model types");
//         }

//         @Test
//         @DisplayName("denyAll does not replace the internal list – size increases by one per call")
//         void denyAllAppendsToExistingList() {
//             List<ChainedModelFilter.ModelFilter> original = filter.modelFilters;
//             filter.denyAll();
//             assertSame(original, filter.modelFilters, "The internal list instance must stay the same after denyAll()");
//             assertEquals(1, filter.modelFilters.size(), "List size should be 1 after first denyAll()");
//             filter.denyAll();
//             assertSame(original, filter.modelFilters, "The internal list instance must stay the same after second denyAll()");
//             assertEquals(2, filter.modelFilters.size(), "List size should be 2 after second denyAll()");
//         }

        @Test
        @DisplayName("decide(null) after denyAll returns DENY without NPE")
        void denyAllHandlesNullModelGracefully() {
            filter.denyAll();
            assertDoesNotThrow(() -> {
                FilterReply reply = filter.decide(null);
                assertEquals(FilterReply.DENY, reply, "When a null model is passed, denyAll should still return DENY");
            });
        }

//         @Test
//         @DisplayName("DenyAllModelFilter blocks subsequent filters regardless of position")
//         void denyAllBlocksSubsequentFilters() {
//             filter.allow(SomeModel.class);
//             filter.denyAll();
//             filter.allow(OtherModel.class);
//             assertEquals(FilterReply.DENY, filter.decide(new SomeModel()), "DenyAllModelFilter should stop processing even for a previously allowed type");
//             assertEquals(FilterReply.DENY, filter.decide(new OtherModel()), "DenyAllModelFilter should stop processing for later added filters as well");
//         }

//         @Test
//         @DisplayName("denyAll works correctly on a fresh instance created via newInstance()")
//         void denyAllOnNewInstance() {
//             ChainedModelFilter fresh = ChainedModelFilter.newInstance();
//             assertNotSame(filter, fresh, "newInstance() should create a distinct ChainedModelFilter");
//             fresh.denyAll();
//             assertEquals(FilterReply.DENY, fresh.decide(new DummyModel()), "DenyAllModelFilter on a freshly created instance must deny any model");
//         }
    }

    /* Dummy model classes used in the tests */
//     private static class DummyModel extends ChainedModelFilter.Model {
    }

//     private static class SomeModel extends ChainedModelFilter.Model {
    }

//     private static class OtherModel extends ChainedModelFilter.Model {
    }

    /* Dummy model classes used in the tests */
//     private static class DummyModel extends ChainedModelFilter.Model {
    }

//     private static class SomeModel extends ChainedModelFilter.Model {
    }

//     private static class OtherModel extends ChainedModelFilter.Model {
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        filter = new ChainedModelFilter();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC and ensures no accidental reuse.
        filter = null;
    }

    /**
     * Factory method used by the tests.
     */
    public static ChainedModelFilter newInstance() {
        return new ChainedModelFilter();
    }

    /**
     * Evaluates the chain of {@link ModelFilter}s.  The first filter that does
     * not return {@link FilterReply#NEUTRAL} determines the final decision.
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

    //     @Test
    void denyAllAddsDenyAllModelFilterAndReturnsSelf() {
        // given – a newly created ChainedModelFilter (already set up in @BeforeEach)
        // when
        ChainedModelFilter returned = filter.denyAll();
        // then
        // the method should return the same instance (fluent API)
        //         assertSame(filter, returned, "denyAll() should return the same ChainedModelFilter instance");
        // the internal list must contain exactly one filter of type DenyAllModelFilter
        //         assertEquals(1, filter.modelFilters.size(), "modelFilters should contain exactly one element after denyAll()");
        //         assertTrue(filter.modelFilters.get(0) instanceof DenyAllModelFilter, "The added filter must be an instance of DenyAllModelFilter");
    }

    //     @Test
    void denyAllCanBeCalledMultipleTimes() {
        // given – a fresh filter (setup in @BeforeEach)
        // when
        filter.denyAll();
        // second call
        filter.denyAll();
        // then
        // two DenyAllModelFilter instances should be present
        //         assertEquals(2, filter.modelFilters.size(), "Calling denyAll() twice should add two filters");
        //         assertTrue(filter.modelFilters.get(0) instanceof DenyAllModelFilter);
        //         assertTrue(filter.modelFilters.get(1) instanceof DenyAllModelFilter);
    }

    //     @DisplayName("denyAll works correctly on a fresh instance created via newInstance()")
    void denyAllOnNewInstance() {
        // Obtain a brand‑new instance via the static factory method
        ChainedModelFilter fresh = ChainedModelFilter.newInstance();
        // Ensure it's a different object from the one created in @BeforeEach
        //         assertNotSame(filter, fresh, "newInstance() should create a distinct ChainedModelFilter");
        // Apply denyAll and verify decision
        fresh.denyAll();
        //         assertEquals(FilterReply.DENY, fresh.decide(new DummyModel()), "DenyAllModelFilter on a freshly created instance must deny any model");
    }

    /**
     * Adds a rule that accepts a specific {@link Model} subclass.
     */
//     public ChainedModelFilter allow(Class<? extends Model> clazz) {
//         modelFilters.add(new AllowModelFilter(clazz));
//         return this;
//     }

    /**
     * Adds a rule that denies a specific {@link Model} subclass.
     */
//     public ChainedModelFilter deny(Class<? extends Model> clazz) {
//         modelFilters.add(new DenyModelFilter(clazz));
//         return this;
//     }

    /**
     * Adds a rule that accepts *any* model.
     */
//     public ChainedModelFilter allowAll() {
//         modelFilters.add(new AllowAllModelFilter());
//         return this;
//     }

    /**
     * Adds a rule that denies *any* model. The rule has the highest
     * precedence, therefore it is inserted at the *front* of the list.
     */
//     public ChainedModelFilter denyAll() {
//         modelFilters.add(0, new DenyAllModelFilter());
//         return this;
//     }
}