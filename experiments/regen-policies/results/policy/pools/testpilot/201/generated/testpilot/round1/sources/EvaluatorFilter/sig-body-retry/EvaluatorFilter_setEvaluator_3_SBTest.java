package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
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
    public void testSetEvaluator() throws Exception {
        // Arrange: create a filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // The evaluator will return true for any event
        Mockito.when(mockEvaluator.evaluate(Mockito.any()))
               .thenReturn(true);

        // Set explicit onMatch / onMismatch values so the outcome is deterministic
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // Act: inject the mock evaluator and start the filter
        filter.setEvaluator(mockEvaluator);
        filter.start();   // important – without starting the filter it returns NEUTRAL

        // Trigger the filter logic
        Object dummyEvent = new Object();
        FilterReply reply = filter.decide(dummyEvent);

        // Assert: the filter should have used the evaluator we set
        assertThat(reply, is(FilterReply.ACCEPT));
        Mockito.verify(mockEvaluator, Mockito.times(1)).evaluate(dummyEvent);
    }
}
