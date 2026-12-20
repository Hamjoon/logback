package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class EventEvaluatorBase_stop_Test {

    private TestEventEvaluator evaluator;

    /**
     * Concrete test implementation of {@link EventEvaluatorBase}.
     *
     * The original {@code EventEvaluatorBase#setName(String)} throws an
     * {@code IllegalStateException} if a name has already been set.  For the
     * purpose of the tests in this class we need to be able to change the name
     * after the evaluator has been stopped.  Therefore we override {@code setName}
     * and assign the value directly to the protected {@code name} field.
     */
    private static class TestEventEvaluator extends EventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            // No evaluation logic needed for the stop() tests.
            return false;
        }

        @Override
        public void start() {
            // Mimic the typical start behaviour by marking the evaluator as started.
            this.started = true;
        }

        /**
         * Allow the name to be changed even after it has been set once.
         * This relaxes the original contract of {@code EventEvaluatorBase}
         * solely for the unit‑test scenario.
         */
        @Override
        public void setName(String name) {
            // Directly assign to the protected field instead of delegating to
            // the superclass implementation that would reject a second assignment.
            this.name = name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        evaluator = new TestEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        evaluator = null;
    }

    @Test
    void stopShouldMarkEvaluatorAsNotStarted() {
        // GIVEN: the evaluator has been started
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Evaluator should be started after start()");
        // WHEN: stop() is invoked
        evaluator.stop();
        // THEN: the evaluator is no longer started
        assertFalse(evaluator.isStarted(), "Evaluator should not be started after stop()");
    }

    @Test
    @DisplayName("stop() clears started flag while leaving name unchanged")
    void stopShouldMarkEvaluatorAsNotStartedAndKeepName() {
        // GIVEN: a name is set and the evaluator is started
        evaluator.setName("myEvaluator");
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Evaluator should be started after start()");
        assertEquals("myEvaluator", evaluator.getName(), "Pre‑condition: name must be set");
        // WHEN: stop() is invoked
        evaluator.stop();
        // THEN: started flag is false but name remains unchanged
        assertFalse(evaluator.isStarted(), "Evaluator should not be started after stop()");
        assertEquals("myEvaluator", evaluator.getName(), "Name must stay unchanged after stop()");
    }

    @Test
    @DisplayName("stop() is idempotent when evaluator is already stopped")
    void stopOnAlreadyStoppedEvaluatorDoesNotChangeState() {
        // GIVEN: evaluator has never been started (started == false)
        assertFalse(evaluator.isStarted(), "Pre‑condition: evaluator must be not started");
        // WHEN: stop() is called
        evaluator.stop();
        // THEN: started remains false and no exception is thrown
        assertFalse(evaluator.isStarted(), "Started flag must stay false after stop()");
    }

    @Test
    @DisplayName("stop() can be called twice safely")
    void stopCalledTwiceKeepsStartedFalse() {
        // GIVEN: evaluator is started
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Evaluator should be started after start()");
        // WHEN: stop() is called twice
        evaluator.stop();
        // second invocation
        evaluator.stop();
        // THEN: started flag remains false
        assertFalse(evaluator.isStarted(), "Started flag must be false after two stop() calls");
    }

    @Test
    @DisplayName("name remains null when never set, even after stop()")
    void nameRemainsNullWhenNeverSet() {
        // GIVEN: name is null by default
        assertNull(evaluator.getName(), "Pre‑condition: name should be null");
        // AND: evaluator is started then stopped
        evaluator.start();
        evaluator.stop();
        // THEN: name is still null
        assertNull(evaluator.getName(), "Name must stay null after stop()");
    }

    @Test
    @DisplayName("name can be changed after stop() without affecting started flag")
    void nameCanBeUpdatedAfterStop() {
        // GIVEN: name set, evaluator started and then stopped
        evaluator.setName("initial");
        evaluator.start();
        evaluator.stop();
        // WHEN: name is changed after stop()
        evaluator.setName("updated");
        // THEN: getName reflects the new value and started flag stays false
        assertEquals("updated", evaluator.getName(), "Name should be updated after stop()");
        assertFalse(evaluator.isStarted(), "Started flag must remain false after name change");
    }
}
