package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class EventEvaluatorBase_stop_Test {

    private TestEventEvaluator evaluator;

    /**
     * Simple concrete subclass used only for testing the base class behaviour.
     */
    private static class TestEventEvaluator extends EventEvaluatorBase<String> {

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void start() {
            // The real implementation would contain more logic; for the test we
            // simply mark the evaluator as started.
            this.started = true;
        }

        // The EventEvaluator interface requires an evaluate method.  The concrete
        // logic is irrelevant for the stop() tests, so we provide a dummy
        // implementation.
        @Override
        public boolean evaluate(String event) {
            return false;
        }
    }

    /**
     * Subclass that adds an extra field to verify that stop() does not touch subclass state.
     */
    private static class CustomFieldEvaluator extends EventEvaluatorBase<String> {

        private int customField;

        void setCustomField(int value) {
            this.customField = value;
        }

        int getCustomField() {
            return this.customField;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public boolean evaluate(String event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new TestEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test resources to clean up.
        evaluator = null;
    }

    @Test
    @DisplayName("stop() sets started flag to false")
    void stopSetsStartedFalse() {
        // given
        evaluator.setName("myEvaluator");
        evaluator.start();
        assertTrue(evaluator.isStarted(), "Evaluator should be started before stop()");
        // when
        evaluator.stop();
        // then
        assertFalse(evaluator.isStarted(), "Evaluator should be stopped after stop()");
    }

    @Test
    @DisplayName("stop() is idempotent")
    void stopIsIdempotent() {
        // given
        evaluator.start();
        assertTrue(evaluator.isStarted());
        // when: first stop
        evaluator.stop();
        assertFalse(evaluator.isStarted());
        // when: second stop (should have no adverse effect)
        evaluator.stop();
        // then
        assertFalse(evaluator.isStarted(), "Evaluator should remain stopped after repeated stop() calls");
    }

    @Test
    @DisplayName("stop() does not alter the evaluator name")
    void stopDoesNotChangeName() {
        // given
        String expectedName = "unchangedName";
        evaluator.setName(expectedName);
        evaluator.start();
        // when
        evaluator.stop();
        // then
        assertEquals(expectedName, evaluator.getName(), "Calling stop() must not modify the evaluator's name");
    }

    @Test
    @DisplayName("stop() on an evaluator that was never started leaves started == false")
    void stopWhenAlreadyStopped() {
        // given: evaluator has never been started, so started == false
        assertFalse(evaluator.isStarted(), "Precondition: evaluator should not be started");
        // when
        evaluator.stop();
        // then
        assertFalse(evaluator.isStarted(), "Calling stop() on an already‑stopped evaluator must keep started == false");
    }

    @Test
    @DisplayName("stop() after start then setName keeps the name unchanged")
    void stopAfterStartThenSetName() {
        // given
        evaluator.start();
        evaluator.setName("testName");
        assertEquals("testName", evaluator.getName());
        // when
        evaluator.stop();
        // then
        assertEquals("testName", evaluator.getName(), "Name set before stop() must remain unchanged after stop()");
    }

    @Test
    @DisplayName("stop() followed by start() re‑enables the evaluator")
    void stopThenStartAgain() {
        // given
        evaluator.start();
        assertTrue(evaluator.isStarted());
        // when
        evaluator.stop();
        assertFalse(evaluator.isStarted(), "Evaluator should be stopped after first stop()");
        evaluator.start();
        // then
        assertTrue(evaluator.isStarted(), "Evaluator should be started again after invoking start() post‑stop");
    }

    @Test
    @DisplayName("stop() does not affect a null name")
    void stopWhenNameIsNull() {
        // given: name defaults to null
        assertNull(evaluator.getName(), "Precondition: name should be null");
        // when
        evaluator.stop();
        // then
        assertNull(evaluator.getName(), "Calling stop() must leave a null name unchanged");
    }

    @Test
    @DisplayName("multiple start/stop cycles always end with started == false")
    void multipleStartStopCycles() {
        // given
        for (int i = 0; i < 3; i++) {
            evaluator.start();
            assertTrue(evaluator.isStarted(), "Iteration " + i + ": should be started after start()");
            evaluator.stop();
            assertFalse(evaluator.isStarted(), "Iteration " + i + ": should be stopped after stop()");
        }
        // then final state
        assertFalse(evaluator.isStarted(), "After the final stop() the evaluator must be stopped");
    }

    @Test
    @DisplayName("stop() does not affect subclass‑specific state")
    void stopDoesNotAffectSubclassState() {
        // use the subclass that holds an extra field
        CustomFieldEvaluator customEval = new CustomFieldEvaluator();
        customEval.setCustomField(42);
        customEval.start();
        // sanity check before stop
        assertEquals(42, customEval.getCustomField(), "Custom field should be 42 before stop()");
        assertTrue(customEval.isStarted(), "Evaluator should be started before stop()");
        // when
        customEval.stop();
        // then
        assertFalse(customEval.isStarted(), "Evaluator should be stopped after stop()");
        assertEquals(42, customEval.getCustomField(), "Custom field must retain its value after stop()");
    }
}
