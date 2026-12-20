package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class EvaluatorFilter_setEvaluator_3_SBTest {

    @Test
    public void testSetEvaluator() throws Exception {
        // Arrange: create a filter instance and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator on the filter
        filter.setEvaluator(mockEvaluator);

        // Assert: the private field 'evaluator' now references the mock we supplied
        Field evaluatorField = EvaluatorFilter.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);
        Object actualEvaluator = evaluatorField.get(filter);
        assertSame("The evaluator field should be set to the supplied mock", mockEvaluator, actualEvaluator);
    }
}
