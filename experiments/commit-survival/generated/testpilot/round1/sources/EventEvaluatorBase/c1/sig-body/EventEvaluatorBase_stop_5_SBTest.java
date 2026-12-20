package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a minimal concrete implementation of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                return false;
            }
        };

        // Initially the evaluator must not be started
        assertFalse("Evaluator should be initially stopped", evaluator.isStarted());

        // Start the evaluator and verify the state
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Invoke stop() and verify that the started flag is cleared
        evaluator.stop();
        assertFalse("Evaluator should be stopped after stop()", evaluator.isStarted());

        // Calling stop() again must leave the evaluator in the stopped state without error
        evaluator.stop();
        assertFalse("Evaluator should remain stopped after a second stop()", evaluator.isStarted());
    }
}
