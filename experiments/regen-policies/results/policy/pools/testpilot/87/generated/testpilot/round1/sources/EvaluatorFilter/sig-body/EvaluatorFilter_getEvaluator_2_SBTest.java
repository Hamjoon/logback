package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#getEvaluator()}.
 */
public class EvaluatorFilter_getEvaluator_2_SBTest {

    @Test
    public void testGetEvaluator() {
        // Create a filter instance (type parameter can be any Object)
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();

        // Initially the evaluator should be null
        assertNull("Evaluator should be null before being set", filter.getEvaluator());

        // Create a mock EventEvaluator
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Set the mock evaluator on the filter
        filter.setEvaluator(mockEvaluator);

        // Verify that getEvaluator returns the same instance that was set
        assertThat("getEvaluator should return the evaluator that was set",
                filter.getEvaluator(), sameInstance(mockEvaluator));
    }
}
