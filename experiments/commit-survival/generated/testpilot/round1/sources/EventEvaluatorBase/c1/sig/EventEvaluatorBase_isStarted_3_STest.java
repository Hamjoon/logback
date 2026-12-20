package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for the isStarted test
                return false;
            }
        };

        // Before start() the evaluator must report not started
        assertFalse("Evaluator should not be started initially", evaluator.isStarted());

        // After start() it should report started
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // After stop() it should report not started again
        evaluator.stop();
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());
    }
}
