package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_start_4_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete subclass of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation; the actual logic is irrelevant for this test
                return false;
            }
        };

        // Pre‑condition: the evaluator should not be started yet
        assertFalse("Evaluator should be not started before start()", evaluator.isStarted());

        // Invoke the method under test
        evaluator.start();

        // Post‑condition: the started flag must be true
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());
    }
}
