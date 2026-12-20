package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_start_4_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Before start() the evaluator must not be started
        assertFalse("Evaluator should not be started before start() is called", evaluator.isStarted());

        // Invoke the method under test
        evaluator.start();

        // After start() the evaluator must report that it is started
        assertTrue("Evaluator should be started after start() is called", evaluator.isStarted());
    }
}
