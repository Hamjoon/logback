package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_isStarted_3_STest {

    /**
     * Minimal concrete implementation of {@link EventEvaluatorBase} so that we can
     * exercise the {@code start()}, {@code stop()} and {@code isStarted()} lifecycle
     * methods.
     */
    private static class TestEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            // The actual evaluation logic is irrelevant for this test.
            return false;
        }
    }

    @Test
    public void testIsStarted() {
        TestEvaluator evaluator = new TestEvaluator();

        // By default the evaluator has not been started.
        assertFalse("Evaluator should be not started initially", evaluator.isStarted());

        // After calling start() it must report as started.
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // After calling stop() it must report as not started again.
        evaluator.stop();
        assertFalse("Evaluator should be not started after stop()", evaluator.isStarted());
    }
}
