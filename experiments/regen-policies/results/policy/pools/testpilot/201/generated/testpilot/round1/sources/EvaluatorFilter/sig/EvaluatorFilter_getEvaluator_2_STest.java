package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#getEvaluator()}.
 */
public class EvaluatorFilter_getEvaluator_2_STest {

    @Test
    public void testGetEvaluator() {
        // Create a filter instance (raw type to avoid dealing with generics in the test)
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();

        // Initially the evaluator should be null
        assertNull("Evaluator should be null before being set", filter.getEvaluator());

        // Create a mock EventEvaluator and set it on the filter
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        filter.setEvaluator(mockEvaluator);

        // The getter must return the same instance that was set
        assertSame("Getter should return the evaluator that was set", mockEvaluator, filter.getEvaluator());
    }
}
