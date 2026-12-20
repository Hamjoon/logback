package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#getEvaluator()}.
 */
public class EvaluatorFilter_getEvaluator_2_SBTest {

    @Test
    public void testGetEvaluator() {
        // Create a filter instance with a generic type (Object is sufficient for the test)
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();

        // Initially the evaluator should be null
        assertNull("Evaluator should be null before it is set", filter.getEvaluator());

        // Create a mock EventEvaluator and assign it to the filter
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        filter.setEvaluator(mockEvaluator);

        // After setting, getEvaluator() must return the same instance that was set
        assertSame("getEvaluator() should return the evaluator that was set", mockEvaluator, filter.getEvaluator());
    }
}
