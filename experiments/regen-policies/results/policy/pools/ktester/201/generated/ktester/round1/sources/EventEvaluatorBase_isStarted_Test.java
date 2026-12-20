package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;

class EventEvaluatorBase_isStarted_Test {

    private TestEvaluator evaluator;

    /**
     * A tiny concrete implementation used only for testing the base class behaviour.
     * The {@code evaluate} method is not relevant for the lifecycle tests, so a
     * simple stub implementation is provided.
     */
    private static class TestEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            // Stub implementation – the tests only care about start/stop behaviour.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        evaluator = new TestEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes sure
        // a failing test does not accidentally reuse a stale instance.
        evaluator = null;
    }

    /**
     * Provides a set of scenarios that manipulate the evaluator's lifecycle
     * and the expected {@code isStarted()} result afterwards.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a short description (used as the test name),</li>
     *   <li>a {@link Consumer} that performs actions on the evaluator,</li>
     *   <li>the expected boolean result of {@code isStarted()}.</li>
     * </ul>
     */
    private static Stream<Arguments> startStopScenarios() {
        return Stream.of(// 1. Fresh instance – never started.
        Arguments.of("newly created evaluator", (Consumer<TestEvaluator>) e -> {
        }, false), // 2. start() once → started.
        Arguments.of("after start()", (Consumer<TestEvaluator>) TestEvaluator::start, true), // 3. stop() without a prior start → still not started.
        Arguments.of("stop() without prior start", (Consumer<TestEvaluator>) TestEvaluator::stop, false), // 4. start() then stop() → not started.
        Arguments.of("start() then stop()", (Consumer<TestEvaluator>) e -> {
            e.start();
            e.stop();
        }, false), // 5. multiple start() calls (idempotent) → started.
        Arguments.of("multiple consecutive start() calls", (Consumer<TestEvaluator>) e -> {
            e.start();
            e.start();
        }, true), // 6. start(), stop(), start() again → started.
        Arguments.of("start(), stop(), then start() again", (Consumer<TestEvaluator>) e -> {
            e.start();
            e.stop();
            e.start();
        }, true));
    }

    @Test
    @DisplayName("isStarted() should return false for a newly created evaluator")
    void shouldReturnFalseWhenNotStarted() {
        // given – evaluator created in @BeforeEach, default state
        // when
        boolean result = evaluator.isStarted();
        // then
        assertFalse(result, "A freshly created evaluator must not be started");
    }

    @Test
    @DisplayName("isStarted() should reflect a manually set started flag")
    void shouldReturnTrueWhenStartedFlagIsSet() {
        // given – manually set the package‑private field (allowed because test is in the same package)
        evaluator.started = true;
        // when
        boolean result = evaluator.isStarted();
        // then
        assertTrue(result, "isStarted() should return true after the started flag is set to true");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("startStopScenarios")
    @DisplayName("isStarted() should reflect the evaluator's lifecycle state")
    void shouldReflectLifecycleState(String description, Consumer<TestEvaluator> actions, boolean expected) {
        // given – a fresh evaluator (created in @BeforeEach)
        // when – apply the scenario‑specific actions
        actions.accept(evaluator);
        // then – the isStarted() result must match the expectation
        assertEquals(expected, evaluator.isStarted(), () -> "Scenario '" + description + "' expected isStarted() = " + expected);
    }
}
