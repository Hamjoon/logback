package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class EventEvaluatorBase_stop_Test {

    private TestEventEvaluator evaluator;

    /**
     * A concrete implementation of the abstract {@link EventEvaluatorBase} used for testing.
     */
    private static class TestEventEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public void start() {
            // The base class does not provide an implementation, so we set the flag ourselves.
            this.started = true;
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        @Override
        public boolean evaluate(Object event) throws EvaluationException {
            // Not needed for the stop() tests.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new TestEventEvaluator();
        evaluator.setName("test-evaluator");
        // ensure the evaluator is in the started state before each test
        evaluator.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the evaluator to leave it in a clean state for the next test.
        evaluator.stop();
        evaluator = null;
    }

    @Test
    void stopShouldSetStartedFlagToFalse() {
        // GIVEN the evaluator is started (handled in @BeforeEach)
        // WHEN stop() is invoked
        evaluator.stop();
        // THEN the evaluator reports it is not started
        assertFalse(evaluator.isStarted(), "Evaluator should not be started after stop()");
    }

    @Test
    void stopIsIdempotent() {
        // GIVEN the evaluator is started (handled in @BeforeEach)
        // WHEN stop() is invoked twice
        evaluator.stop();
        // second call should have no adverse effect
        evaluator.stop();
        // THEN the evaluator remains not started
        assertFalse(evaluator.isStarted(), "Evaluator should remain not started after multiple stop() calls");
    }

    @Test
    void stopShouldNotAlterEvaluatorName() {
        // GIVEN a known evaluator name
        String originalName = evaluator.getName();
        // WHEN stop() is invoked
        evaluator.stop();
        // THEN the name stays unchanged
        assertEquals(originalName, evaluator.getName(), "Evaluator name must remain unchanged after stop()");
    }

    @Test
    void stopWhenNeverStartedShouldLeaveStartedFlagFalse() {
        // GIVEN a freshly created evaluator that has never been started
        TestEventEvaluator freshEvaluator = new TestEventEvaluator();
        freshEvaluator.setName("fresh-evaluator");
        assertFalse(freshEvaluator.isStarted(), "Fresh evaluator should not be started before stop()");
        // WHEN stop() is invoked
        freshEvaluator.stop();
        // THEN the started flag remains false and no exception is thrown
        assertFalse(freshEvaluator.isStarted(), "Evaluator should remain not started after stop() when it was never started");
    }
}
