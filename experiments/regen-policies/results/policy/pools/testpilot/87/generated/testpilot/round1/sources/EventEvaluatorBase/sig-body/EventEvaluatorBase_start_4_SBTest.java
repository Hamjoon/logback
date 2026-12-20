package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_start_4_SBTest {

    /**
     * Simple concrete implementation of {@link EventEvaluatorBase} used only for testing the
     * {@code start()} method. The {@code evaluate} method is never called in this test, so it
     * can return a constant value.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a fresh evaluator instance.
        DummyEvaluator evaluator = new DummyEvaluator();

        // Pre‑condition: the evaluator must not be started yet.
        assertFalse("Evaluator should be not started before start() is invoked", evaluator.isStarted());

        // Act: invoke the method under test.
        evaluator.start();

        // Assert: after start() the internal flag must be true.
        assertTrue("Evaluator should be started after start() is invoked", evaluator.isStarted());
    }
}
