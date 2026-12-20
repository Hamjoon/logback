package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#setEvaluator(EventEvaluator)}.
 */
public class EvaluatorFilter_setEvaluator_3_SBTest {

    @Test
    public void testSetEvaluator() throws EvaluationException {
        // Arrange: create a filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.when(mockEvaluator.evaluate(Mockito.any())).thenReturn(true);

        // Configure the filter's replies so we can observe the effect of the evaluator
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // Act: set the evaluator and invoke decide()
        filter.setEvaluator(mockEvaluator);
        Object dummyEvent = new Object();
        FilterReply result = filter.decide(dummyEvent);

        // Assert: the evaluator should have been used and the result should be the onMatch reply
        assertThat(result, is(FilterReply.ACCEPT));
        Mockito.verify(mockEvaluator, Mockito.times(1)).evaluate(dummyEvent);
    }
}
