package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link EventEvaluatorBase}.
 * The method should set the internal {@code started} flag to {@code true}
 * and leave the object in a started state.
 */
public class EventEvaluatorBase_start_4_SBTest {

    @Test
    public void testStart() {
        // Arrange: create a concrete subclass of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // simple stub implementation – not relevant for the start() test
                return false;
            }
        };

        // Provide a mock Context to satisfy ContextAwareBase requirements
        Context mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);

        // Pre‑condition: the evaluator must not be started yet
        assertFalse("Evaluator should be stopped before start() is called", evaluator.isStarted());

        // Act: invoke the method under test
        evaluator.start();

        // Assert: the evaluator reports it is started
        assertTrue("Evaluator should be started after start() is called", evaluator.isStarted());

        // Additional sanity check: calling start() again leaves the state unchanged
        evaluator.start();
        assertTrue("Evaluator should remain started after a second start() call", evaluator.isStarted());
    }
}
