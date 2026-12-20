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
        // Arrange: create a filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Act: set the mock evaluator and retrieve it
        filter.setEvaluator(mockEvaluator);
        EventEvaluator<Object> retrieved = filter.getEvaluator();

        // Assert: the retrieved evaluator is the same instance that was set
        assertSame("The evaluator returned by getEvaluator() should be the one that was set", 
                   mockEvaluator, retrieved);
    }
}
