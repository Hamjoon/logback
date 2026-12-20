package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link EventEvaluatorBase#isStarted()}.
 *
 * <p>The abstract {@code EventEvaluatorBase} cannot be instantiated directly,
 * therefore a minimal concrete subclass EventEvaluatorBase_isStarted_Test* The subclass implements {@code start()} and {@code stop()} so that they
 * simply toggle the {@code started} flag. This allows us to verify the
 * behaviour of {@code isStarted()} without relying on any external
 * dependencies.</p>
 */
class EventEvaluatorBase_isStarted_Test {

    /** Simple concrete implementation used only for testing the base class. */
    private static class TestEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public void start() {
            // The base class defines the {@code started} field with package visibility,
            // so we can set it directly here.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        // The evaluate method is not needed for the isStarted tests,
        // but we must provide an implementation to satisfy the abstract contract.
        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    private TestEvaluator evaluator;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        evaluator = new TestEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the test tidy.
        evaluator = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    @DisplayName("isStarted() should return false for a newly created evaluator")
    void shouldReturnFalseWhenNotStarted() {
        // given – evaluator created in @BeforeEach
        // when
        boolean result = evaluator.isStarted();
        // then
        assertFalse(result, "Evaluator should not be started immediately after construction");
    }

    @Test
    @DisplayName("isStarted() should return true after start() is called")
    void shouldReturnTrueAfterStart() {
        // given
        evaluator.start(); // toggles the started flag to true
        // when
        boolean result = evaluator.isStarted();
        // then
        assertTrue(result, "Evaluator should report started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() should return false after stop() is called following start()")
    void shouldReturnFalseAfterStop() {
        // given
        evaluator.start(); // set to true
        evaluator.stop();  // set back to false
        // when
        boolean result = evaluator.isStarted();
        // then
        assertFalse(result, "Evaluator should report not started after stop() is invoked");
    }
}