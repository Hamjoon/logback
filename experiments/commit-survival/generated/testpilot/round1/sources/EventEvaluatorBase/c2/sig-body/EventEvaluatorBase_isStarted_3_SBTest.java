package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Initially the evaluator must not be started
        assertFalse("Evaluator should be not started before start()", evaluator.isStarted());

        // Start the evaluator and verify the state changes to started
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());
    }
}
