package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link EventEvaluatorBase}.
 */
public class EventEvaluatorBase_start_4_STest {

    @Test
    public void testStart() {
        // Create a concrete (anonymous) subclass of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // trivial implementation – not relevant for the start() test
                return false;
            }
        };

        // Initially the evaluator must not be started
        assertFalse("Evaluator should be not started before start() is called", evaluator.isStarted());

        // Provide a mock Context – EventEvaluatorBase requires a context to start correctly
        Context mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);

        // Invoke start()
        evaluator.start();

        // After start() the evaluator must report that it is started
        assertTrue("Evaluator should be started after start() is called", evaluator.isStarted());

        // Calling start() a second time must leave the evaluator in the started state
        evaluator.start();
        assertTrue("Evaluator should remain started after a second start() call", evaluator.isStarted());
    }
}
