package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation; not relevant for the isStarted test
                return false;
            }
        };

        // Initially the evaluator should not be started
        assertFalse("Evaluator should be not started before start()", evaluator.isStarted());

        // Start the evaluator and verify the state changes to started
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Stopping the evaluator should reset the started flag
        evaluator.stop();
        assertFalse("Evaluator should be not started after stop()", evaluator.isStarted());

        // Starting again should set the flag back to true
        evaluator.start();
        assertTrue("Evaluator should be started after a second start()", evaluator.isStarted());
    }
}
