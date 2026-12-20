package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_isStarted_3_SBTest {

    /**
     * Verify the lifecycle of {@link EventEvaluatorBase#isStarted()}:
     * <ul>
     *   <li>Initially the evaluator is not started.</li>
     *   <li>After {@code start()} it reports {@code true}.</li>
     *   <li>After {@code stop()} it reports {@code false} again.</li>
     * </ul>
     */
    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract EventEvaluatorBase.
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            // No additional behaviour required for this test.
        };

        // 1. By default the evaluator should not be started.
        assertFalse("Evaluator should be not started initially", evaluator.isStarted());

        // 2. After invoking start(), isStarted() must return true.
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // 3. After invoking stop(), isStarted() must return false again.
        evaluator.stop();
        assertFalse("Evaluator should be not started after stop()", evaluator.isStarted());
    }
}
