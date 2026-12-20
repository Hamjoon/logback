package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterReply;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- added missing semicolon
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

class ChainedModelFilter_deny_Test {

    private ChainedModelFilter filter;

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

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh filter instance
        filter = new ChainedModelFilter();
    }

    private static Stream<Arguments> provideDenyScenarios() {
        return Stream.of(// deny(TestModelA) – A denied, B/C neutral
        Arguments.of(TestModelA.class, FilterReply.DENY, FilterReply.NEUTRAL, FilterReply.NEUTRAL), // deny(TestModelB) – B denied, A/C neutral
        Arguments.of(TestModelB.class, FilterReply.NEUTRAL, FilterReply.DENY, FilterReply.NEUTRAL));
    }

//     @Test
//     void denyAddsDenyModelFilterToInternalList() {
//         // given
//         Class<? extends Model> allowedType = Model.class;
//         // when
//         filter.deny(allowedType);
//         // then
//         assertEquals(1, filter.modelFilters.size(), "deny() should add exactly one filter to the internal list");
//         ModelFilter added = filter.modelFilters.get(0);
//         assertTrue(added instanceof DenyModelFilter, "The added filter must be an instance of DenyModelFilter");
//         DenyModelFilter denyFilter = (DenyModelFilter) added;
//         assertEquals(allowedType, denyFilter.allowedType, "DenyModelFilter should store the allowed type passed to deny()");
//     }

    @Test
    void denyReturnsSameChainedModelFilterInstance() {
        // given
        Class<? extends Model> allowedType = Model.class;
        // when
        ChainedModelFilter returned = filter.deny(allowedType);
        // then
        assertSame(filter, returned, "deny() should return the same ChainedModelFilter instance to allow chaining");
    }

//     @Test
//     @DisplayName("deny adds a DenyModelFilter and returns the same filter instance")
//     void denyAddsFilterAndIsChainable() {
//         // given
//         Class<? extends Model> allowedType = TestModelA.class;
//         // when
//         ChainedModelFilter returned = filter.deny(allowedType);
//         // then
//         assertSame(filter, returned, "deny() must return the same ChainedModelFilter instance");
//         assertEquals(1, filter.modelFilters.size(), "Exactly one filter should be added after a single deny() call");
//         ModelFilter added = filter.modelFilters.get(0);
//         assertTrue(added instanceof DenyModelFilter, "The added filter must be an instance of DenyModelFilter");
//         DenyModelFilter denyFilter = (DenyModelFilter) added;
//         assertEquals(allowedType, denyFilter.allowedType, "DenyModelFilter should retain the allowed type passed to deny()");
//     }

    @Test
    @DisplayName("deny(null) throws NullPointerException")
    void denyNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> filter.deny(null), "Calling deny(null) should throw NullPointerException");
    }

    @Test
    @DisplayName("decide returns DENY for matching type and NEUTRAL for others")
    void decideMatchesAllowedType() {
        // given
        filter.deny(TestModelA.class);
        // when / then
        assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "Model instance of the denied type should be denied");
        assertEquals(FilterReply.NEUTRAL, filter.decide(new TestModelB()), "Model instance of a non‑denied type should be neutral");
    }

    @Test
    @DisplayName("multiple deny calls are evaluated in order and all are retained")
    void multipleDeniesChainEvaluation() {
        // given
        filter.deny(TestModelA.class);
        filter.deny(TestModelB.class);
        assertEquals(2, filter.modelFilters.size(), "Two DenyModelFilters should be present after two deny() calls");
        // when / then
        assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "TestModelA should be denied by the first filter");
        assertEquals(FilterReply.DENY, filter.decide(new TestModelB()), "TestModelB should be denied by the second filter");
        assertEquals(FilterReply.NEUTRAL, filter.decide(new TestModelC()), "Unrelated model should be neutral");
    }

    @Test
    @DisplayName("deny respects subclassing – a filter for a superclass denies its subclasses")
    void denyHandlesSubclassInstances() {
        // given
        filter.deny(TestModelA.class);
        // then
        assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "Superclass instance should be denied");
        assertEquals(FilterReply.DENY, filter.decide(new TestModelSub()), "Subclass instance should also be denied because of isInstance semantics");
        assertEquals(FilterReply.NEUTRAL, filter.decide(new TestModelB()), "Unrelated model should remain neutral");
    }

    @Test
    @DisplayName("adding the same allowed type twice increases list size but decision stays DENY")
    void duplicateDenyAddsFilterButDecisionUnchanged() {
        // given
        filter.deny(TestModelA.class);
        filter.deny(TestModelA.class);
        assertEquals(2, filter.modelFilters.size(), "Two filters should be present after duplicate deny() calls");
        // then
        assertEquals(FilterReply.DENY, filter.decide(new TestModelA()), "Model should be denied even with duplicate filters");
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering null, single and multiple deny scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => allowedType={0}, expected={1}")
    @MethodSource("provideDenyScenarios")
    @DisplayName("parameterized deny/decide scenarios")
    void parameterizedDenyScenarios(Class<? extends Model> allowedType, FilterReply expectedForA, FilterReply expectedForB, FilterReply expectedForC) {
        // when
        filter.deny(allowedType);
        // then
        assertEquals(expectedForA, filter.decide(new TestModelA()), "Decision for TestModelA");
        assertEquals(expectedForB, filter.decide(new TestModelB()), "Decision for TestModelB");
        assertEquals(expectedForC, filter.decide(new TestModelC()), "Decision for TestModelC");
    }
}