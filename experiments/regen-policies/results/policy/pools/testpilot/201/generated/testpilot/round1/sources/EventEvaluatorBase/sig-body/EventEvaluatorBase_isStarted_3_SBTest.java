package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract EventEvaluatorBase via an anonymous class
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for the isStarted test
                return false;
            }
        };

        // Initially the evaluator must not be started
        assertFalse("Evaluator should not be started before start() is called", evaluator.isStarted());

        // Start the evaluator
        evaluator.start();

        // After start() the evaluator must report started = true
        assertTrue("Evaluator should be started after start() is called", evaluator.isStarted());

        // Calling start() again must leave the started flag true (idempotent)
        evaluator.start();
        assertTrue("Evaluator should remain started after a second start() call", evaluator.isStarted());
    }
}
