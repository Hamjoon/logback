package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#start()}.
 */
public class EvaluatorFilter_start_1_STest {

    @Test
    public void testStart() {
        // Arrange: create a filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        filter.setEvaluator(mockEvaluator);

        // Act: start the filter
        filter.start();

        // Assert: the evaluator's start() method should have been invoked
        Mockito.verify(mockEvaluator).start();

        // The filter itself must be marked as started
        assertTrue("Filter should be started after start()", filter.isStarted());
    }
}
