package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EventEvaluatorBase#start()}.
 */
public class EventEvaluatorBase_start_4_STest {

    /**
     * A minimal concrete implementation of {@link EventEvaluatorBase} used for testing.
     */
    private static class TestEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create evaluator and a mock Context, then inject the context.
        TestEvaluator evaluator = new TestEvaluator();
        Context mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);

        // Act: start the evaluator.
        evaluator.start();

        // Assert: the evaluator should report that it has been started.
        assertTrue("Evaluator should be started after start() is called with a valid context", evaluator.isStarted());

        // Act again: call start a second time to verify idempotence.
        evaluator.start();

        // Assert: state should remain started and no exception should be thrown.
        assertTrue("Evaluator should remain started after a second start() call", evaluator.isStarted());
    }
}
