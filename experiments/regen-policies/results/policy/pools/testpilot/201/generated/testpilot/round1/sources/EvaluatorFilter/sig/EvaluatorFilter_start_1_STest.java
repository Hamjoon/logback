package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class EvaluatorFilter_start_1_STest {

    @Test
    public void testStart() {
        // Arrange: create a filter and a mock evaluator that does not throw
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) mock(EventEvaluator.class);
        // the start() method on the evaluator is void; we just let it run normally
        filter.setEvaluator(mockEvaluator);

        // Act: start the filter
        filter.start();

        // Assert: the filter should be started and the evaluator's start() should have been invoked
        assertTrue("Filter should be started when evaluator is present and starts without error", filter.isStarted());
        verify(mockEvaluator, times(1)).start();
    }
}
