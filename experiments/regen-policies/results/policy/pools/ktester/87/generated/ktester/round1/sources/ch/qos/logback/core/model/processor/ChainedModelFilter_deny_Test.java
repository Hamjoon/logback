package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class ChainedModelFilter_deny_Test {

    private ChainedModelFilter filter;

    /**
     * The list of filters that make up the chain.
     */
    final List<ModelFilter> modelFilters = new ArrayList<>();

    /**
     * Simple concrete model used as a marker type.
     */
    static class TestModelA extends Model {
    }

    /**
     * Another concrete model – unrelated to TestModelA.
     */
    static class TestModelB extends Model {
    }

    /**
     * Third concrete model – used to verify that unrelated types are neutral.
     */
    static class TestModelC extends Model {
    }

    /**
     * Subclass of TestModelA – used to verify “isInstance” semantics.
     */
    static class TestModelSub extends TestModelA {
    }

    /**
     * Simple contract used by the chain.
     */
    interface ModelFilter {

        FilterReply decide(Model model);
    }

    /**
     * Denies any model that is an instance of {@code deniedClass}.
     */
    static final class DenyModelFilter implements ModelFilter {

        private final Class<? extends Model> deniedClass;

        DenyModelFilter(Class<? extends Model> deniedClass) {
            this.deniedClass = deniedClass;
        }

        @Override
        public FilterReply decide(Model model) {
            return deniedClass.isInstance(model) ? FilterReply.DENY : FilterReply.NEUTRAL;
        }
    }

    /**
     * Allows any model that is an instance of {@code allowedClass}.
     */
    static final class AllowModelFilter implements ModelFilter {

        private final Class<? extends Model> allowedClass;

        AllowModelFilter(Class<? extends Model> allowedClass) {
            this.allowedClass = allowedClass;
        }

        @Override
        public FilterReply decide(Model model) {
            return allowedClass.isInstance(model) ? FilterReply.ACCEPT : FilterReply.NEUTRAL;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh filter instance
        filter = new ChainedModelFilter();
    }

//     private static Stream<Arguments> provideDenyScenarios() {
//         return // deny(TestModelA) – A denied, B/C neutral
//         Stream.// deny(TestModelA) – A denied, B/C neutral
//         of(// deny(TestModelB) – B denied, A/C neutral
//         Arguments.of(TestModelA.class, FilterReply.DENY, FilterReply.NEUTRAL, FilterReply.NEUTRAL), Arguments.of(TestModelB.class, FilterReply.NEUTRAL, FilterReply.DENY, FilterReply.NEUTRAL));
//     }

    /**
     * Adds a {@link DenyModelFilter} for the given {@code modelClass} to the chain.
     *
     * @param modelClass the class of model that should be denied; must not be {@code null}
     * @return {@code this} to allow method‑chaining
     * @throws NullPointerException if {@code modelClass} is {@code null}
     */
//     public ChainedModelFilter deny(Class<? extends Model> modelClass) {
//         Objects.requireNonNull(modelClass, "modelClass must not be null");
//         modelFilters.add(new DenyModelFilter(modelClass));
//         return this;
//     }

    /**
     * Adds an {@link AllowModelFilter} for the given {@code modelClass} to the chain.
     *
     * @param modelClass the class of model that should be allowed; must not be {@code null}
     * @return {@code this} to allow method‑chaining
     * @throws NullPointerException if {@code modelClass} is {@code null}
     */
//     public ChainedModelFilter allow(Class<? extends Model> modelClass) {
//         Objects.requireNonNull(modelClass, "modelClass must not be null");
//         modelFilters.add(new AllowModelFilter(modelClass));
//         return this;
//     }

    /**
     * Evaluates the chain for the supplied {@code model}.  The first filter that
     * returns a reply other than {@link FilterReply#NEUTRAL} determines the
     * final decision.
     *
     * @param model the model instance to evaluate
     * @return the decision of the chain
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
//     void denyReturnsSameChainedModelFilterInstance() {
//         // given
//         Class<? extends Model> allowedType = Model.class;
//         // when
//         ChainedModelFilter returned = filter.deny(allowedType);
//         // then
//         assertSame(filter, returned, "deny() should return the same ChainedModelFilter instance to allow chaining");
//     }

//     @Test
//     @DisplayName("deny(null) throws NullPointerException")
//     void denyNullArgumentThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> filter.deny(null), "Calling deny(null) should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("decide returns DENY for matching type and NEUTRAL for others")
//     void decideMatchesAllowedType() {
//         // given
//         filter.deny(TestModelA.class);
//         // when / then
//         assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "Model instance of the denied type should be denied");
//         assertEquals(FilterReply.NEUTRAL, filter.decide(new TestModelB()), "Model instance of a non‑denied type should be neutral");
//     }

//     @Test
//     @DisplayName("multiple deny calls are evaluated in order and all are retained")
//     void multipleDeniesChainEvaluation() {
//         // given
//         filter.deny(TestModelA.class);
//         filter.deny(TestModelB.class);
//         assertEquals(2, filter.modelFilters.size(), "Two DenyModelFilters should be present after two deny() calls");
//         // when / then
//         assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "TestModelA should be denied by the first filter");
//         assertEquals(FilterReply.DENY, filter.decide(new TestModelB()), "TestModelB should be denied by the second filter");
//         assertEquals(FilterReply.NEUTRAL, filter.decide(new TestModelC()), "Unrelated model should be neutral");
//     }

//     @Test
//     @DisplayName("deny respects subclassing – a filter for a superclass denies its subclasses")
//     void denyHandlesSubclassInstances() {
//         // given
//         filter.deny(TestModelA.class);
//         // then
//         assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "Superclass instance should be denied");
//         assertEquals(FilterReply.DENY, filter.decide(new TestModelSub()), "Subclass instance should also be denied because of isInstance semantics");
//         assertEquals(FilterReply.NEUTRAL, filter.decide(new TestModelB()), "Unrelated model should remain neutral");
//     }

//     @Test
//     @DisplayName("adding the same allowed type twice increases list size but decision stays DENY")
//     void duplicateDenyAddsFilterButDecisionUnchanged() {
//         // given
//         filter.deny(TestModelA.class);
//         filter.deny(TestModelA.class);
//         assertEquals(2, filter.modelFilters.size(), "Two filters should be present after duplicate deny() calls");
//         // then
//         assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "Model should be denied even with duplicate filters");
//     }

    /* --------------------------------------------------------------
     *  Parameterized test covering null, single and multiple deny scenarios
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => allowedType={0}, expected={1}")
//     @MethodSource("provideDenyScenarios")
//     @DisplayName("parameterized deny/decide scenarios")
//     void parameterizedDenyScenarios(Class<? extends Model> allowedType, FilterReply expectedForA, FilterReply expectedForB, FilterReply expectedForC) {
//         // when
//         filter.deny(allowedType);
//         // then
//         assertEquals(expectedForA, filter.decide(new TestModelA()), "Decision for TestModelA");
//         assertEquals(expectedForB, filter.decide(new TestModelB()), "Decision for TestModelB");
//         assertEquals(expectedForC, filter.decide(new TestModelC()), "Decision for TestModelC");
//     }
}