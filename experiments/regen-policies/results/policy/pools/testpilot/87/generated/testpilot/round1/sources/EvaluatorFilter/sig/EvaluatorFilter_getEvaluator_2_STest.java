package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class EvaluatorFilter_getEvaluator_2_STest {

    @Test
    public void testGetEvaluator() {
        // Create a filter instance
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();

        // Initially the evaluator should be null
        assertNull("Evaluator should be null before being set", filter.getEvaluator());

        // Create a mock evaluator
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Set the mock evaluator on the filter
        filter.setEvaluator(mockEvaluator);

        // Verify that getEvaluator returns the same instance that was set
        assertSame("getEvaluator should return the evaluator that was set", mockEvaluator, filter.getEvaluator());
    }
}
