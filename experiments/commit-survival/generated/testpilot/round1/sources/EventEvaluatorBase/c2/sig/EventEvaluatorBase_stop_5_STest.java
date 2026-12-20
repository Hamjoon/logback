package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EventEvaluatorBase#stop()}.
 */
public class EventEvaluatorBase_stop_5_STest {

    @Test
    public void testStop() {
        // Create a concrete evaluator (EventEvaluatorBase is abstract)
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // trivial implementation – not used in this test
                return false;
            }
        };

        // Provide a mock Context so that start() can succeed
        Context mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);

        // Start the evaluator – this should set the internal started flag to true
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Now stop the evaluator – this is the method under test
        evaluator.stop();

        // Verify that the started flag has been cleared
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());

        // Calling stop() again must be safe and leave the state unchanged
        evaluator.stop();
        assertFalse("Evaluator should remain not started after a second stop()", evaluator.isStarted());
    }
}
