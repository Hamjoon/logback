package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_isStarted_3_STest {

    // Minimal concrete implementation of the abstract EventEvaluatorBase
    private static class TestEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // No real evaluation needed for this test
            return false;
        }
    }

    @Test
    public void testIsStarted() {
        TestEvaluator evaluator = new TestEvaluator();

        // Initially the evaluator must not be started
        assertFalse("Evaluator should be not started before start()", evaluator.isStarted());

        // After start() it must report started
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // After stop() it must report not started again
        evaluator.stop();
        assertFalse("Evaluator should be not started after stop()", evaluator.isStarted());
    }
}
