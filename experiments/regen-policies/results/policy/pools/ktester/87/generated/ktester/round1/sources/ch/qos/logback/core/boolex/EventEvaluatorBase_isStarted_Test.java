package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class EventEvaluatorBase_isStarted_Test {

    private TestEvaluator evaluator;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            // Not needed for these tests
            return false;
        }

        @Override
        public void start() {
            // The base class does not provide an implementation, so we set the flag ourselves.
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }
        // The abstract class already provides getName()/setName() – we do not need them here.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        evaluator = new TestEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger test suites.
        evaluator = null;
    }

    @Test
    @DisplayName("isStarted() returns false for a newly created evaluator")
    void newlyCreatedEvaluatorIsNotStarted() {
        // given – evaluator is created in @BeforeEach
        // when
        boolean result = evaluator.isStarted();
        // then
        assertFalse(result, "A freshly instantiated evaluator should not be started");
    }

    @Test
    @DisplayName("isStarted() returns true after start() is called")
    void evaluatorIsStartedAfterStart() {
        // given
        // toggles the started flag to true
        evaluator.start();
        // when
        boolean result = evaluator.isStarted();
        // then
        assertTrue(result, "Evaluator should report started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns false after stop() is called following start()")
    void evaluatorIsNotStartedAfterStop() {
        // given
        // set to true
        evaluator.start();
        // set back to false
        evaluator.stop();
        // when
        boolean result = evaluator.isStarted();
        // then
        assertFalse(result, "Evaluator should report not started after stop() is invoked");
    }
}
