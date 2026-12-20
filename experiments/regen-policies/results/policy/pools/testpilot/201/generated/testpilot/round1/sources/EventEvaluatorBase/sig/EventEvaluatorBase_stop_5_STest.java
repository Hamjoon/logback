package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_stop_5_STest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for stop()
                return false;
            }
        };

        // Initially the evaluator must not be started
        assertFalse("Evaluator should not be started initially", evaluator.isStarted());

        // Start it and verify the state changes
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Stop it and verify the state changes back
        evaluator.stop();
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());

        // Stopping again must leave the state unchanged and must not throw
        evaluator.stop();
        assertFalse("Evaluator should remain not started after a second stop()", evaluator.isStarted());
    }
}
