package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_start_4_STest {

    // A minimal concrete implementation of EventEvaluatorBase for testing.
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for the start() test.
            return false;
        }
    }

    @Test
    public void testStart() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // Before start() the evaluator must not be marked as started.
        assertFalse("Evaluator should not be started before start() is called", evaluator.isStarted());

        // Invoke the method under test.
        evaluator.start();

        // After start() the evaluator must be marked as started.
        assertTrue("Evaluator should be started after start() is called", evaluator.isStarted());

        // Calling start() again must leave the started flag true (idempotent).
        evaluator.start();
        assertTrue("Evaluator should remain started after a second start() call", evaluator.isStarted());
    }
}
