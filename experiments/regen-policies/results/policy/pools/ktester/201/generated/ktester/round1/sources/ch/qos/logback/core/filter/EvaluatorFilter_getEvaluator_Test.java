package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class EvaluatorFilter_getEvaluator_Test {

    private EvaluatorFilter<String> filter;

    /**
     * Minimal {@link EventEvaluator} implementation used in the tests.
     *
     * @param <T> type of the event (String in our test suite)
     */
//     private static class DummyEvaluator<T> extends ContextAwareBase implements EventEvaluator<T> {

        private String name;

        DummyEvaluator() {
            this.name = "dummy";
        }

        DummyEvaluator(String name) {
            this.name = name;
        }

        @Override
        public boolean evaluate(T event) throws EvaluationException {
            // Simple deterministic behaviour – not relevant for the getter tests.
            return false;
        }

        /**
         * The {@link EventEvaluator} interface now requires a {@code setName}
         * method.  For the purposes of these tests the implementation merely
         * stores the supplied value.
         */
        @Override
        public void setName(String name) {
            this.name = name;
        }

        /**
         * The {@link EventEvaluator} interface also requires a {@code getName}
         * method.  This implementation simply returns the stored name.
         */
        @Override
        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return "DummyEvaluator{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh filter instance for every test case.
        filter = new EvaluatorFilter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC and makes the test intent clear.
        filter = null;
    }

    /**
     * Supplies the arguments for {@link #testGetEvaluator(String, EventEvaluator, EventEvaluator, boolean, EventEvaluator)}.
     */
    private static Stream<Arguments> provideGetEvaluatorScenarios() {
        // reusable dummy evaluators
        DummyEvaluator<String> dummy1 = new DummyEvaluator<>("first");
        DummyEvaluator<String> dummy2 = new DummyEvaluator<>("second");
        return Stream.of(// 1. newly created filter → null
        Arguments.of("A newly created EvaluatorFilter should have no evaluator set, so getEvaluator() returns null.", // evaluator
        null, // secondEval
        null, // callStart
        false, // expected
        null), // 2. set a non‑null evaluator → same instance
        Arguments.of("After calling setEvaluator with a non‑null EventEvaluator, getEvaluator() must return the same instance.", dummy1, null, false, dummy1), // 3. set evaluator then start() → evaluator unchanged
        Arguments.of("Calling start() after an evaluator has been set must not change the evaluator; getEvaluator() should still return the original object.", dummy1, null, true, dummy1), // 4. explicitly set null → null
        Arguments.of("Explicitly setting the evaluator to null via setEvaluator(null) should result in getEvaluator() returning null.", null, null, false, null), // 5. set evaluator twice → second instance wins
        Arguments.of("When setEvaluator is called twice, the second call overwrites the first; getEvaluator() must return the most recently set evaluator.", dummy1, dummy2, false, dummy2));
    }

    @Test
    void getEvaluator_returnsEvaluatorThatWasSet() {
        // given: a mock EventEvaluator and the filter with that evaluator set
        @SuppressWarnings("unchecked")
        EventEvaluator<String> mockEvaluator = mock(EventEvaluator.class);
        filter.setEvaluator(mockEvaluator);
        // when: the getter is invoked
        EventEvaluator<String> returnedEvaluator = filter.getEvaluator();
        // then: the same instance that was set is returned
        assertSame(mockEvaluator, returnedEvaluator, "getEvaluator() should return the exact evaluator instance that was set via setEvaluator()");
    }

    /**
     * Parameterized test that iterates over all scenarios defined in the
     * JSON test case list.
     *
     * @param description human‑readable description of the scenario
     * @param evaluator   evaluator to pass to {@code setEvaluator} (may be {@code null})
     * @param secondEval  optional second evaluator for the “set twice” case (may be {@code null})
     * @param callStart   whether {@code start()} should be invoked after setting
     * @param expected    the expected evaluator instance after the actions
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideGetEvaluatorScenarios")
    void testGetEvaluator(String description, EventEvaluator<String> evaluator, EventEvaluator<String> secondEval, boolean callStart, EventEvaluator<String> expected) {
        // ----- given ---------------------------------------------------------
        // first (or only) setEvaluator call, if any
        if (evaluator != null || (evaluator == null && expected == null)) {
            filter.setEvaluator(evaluator);
        }
        // second setEvaluator call for the “overwrite” scenario
        if (secondEval != null) {
            filter.setEvaluator(secondEval);
        }
        // optional start() invocation
        if (callStart) {
            filter.start();
        }
        // ----- when ----------------------------------------------------------
        EventEvaluator<String> actual = filter.getEvaluator();
        // ----- then ----------------------------------------------------------
        assertSame(expected, actual, () -> "Scenario '" + description + "' expected getEvaluator() to return " + (expected == null ? "null" : "the supplied evaluator instance"));
    }
}