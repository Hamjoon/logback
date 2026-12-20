package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Ensure the evaluator is started first so that stop() has an effect
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Invoke the method under test
        evaluator.stop();

        // Verify that the internal 'started' flag has been cleared
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());
    }
}
