package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link EvaluatorFilter#setEvaluator(EventEvaluator)}.
 */
public class EvaluatorFilter_setEvaluator_3_STest {

    @Test
    public void testSetEvaluator() throws Exception {
        // Create the filter instance (using Object as the generic event type)
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();

        // Mock an EventEvaluator that always returns true
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.when(mockEvaluator.evaluate(any())).thenReturn(true);

        // Install the mock evaluator
        filter.setEvaluator(mockEvaluator);
        // Configure the filter to return ACCEPT when the evaluator matches
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        // Start the filter so it becomes active
        filter.start();

        // Create a dummy event
        Object event = new Object();

        // Invoke the filter
        FilterReply reply = filter.decide(event);

        // Verify that the evaluator was consulted
        Mockito.verify(mockEvaluator).evaluate(event);

        // The reply should be the one configured for a match (ACCEPT)
        assertEquals(FilterReply.ACCEPT, reply);
    }
}
