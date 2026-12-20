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
                // Dummy implementation – not relevant for this test
                return false;
            }
        };

        // Ensure the evaluator can be started
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Invoke stop() and verify the state changes accordingly
        evaluator.stop();
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());
    }
}
