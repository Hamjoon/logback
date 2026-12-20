package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#decide(Object)}.
 */
public class EvaluatorFilter_decide_4_STest {

    @Test
    public void testDecide() throws Exception {
        // Arrange – create a filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEval = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // The evaluator must report that it is started, otherwise the filter stays in the
        // NOT_STARTED state and always returns NEUTRAL.
        Mockito.when(mockEval.isStarted()).thenReturn(true);

        // First call returns true, second call returns false
        Mockito.when(mockEval.evaluate(Mockito.any()))
               .thenReturn(true)   // for the first event
               .thenReturn(false); // for the second event

        filter.setEvaluator(mockEval);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start(); // marks the filter as started (now that the evaluator is started)

        // Act & Assert – first event should be accepted
        Object firstEvent = new Object();
        FilterReply firstReply = filter.decide(firstEvent);
        assertThat(firstReply, is(FilterReply.ACCEPT));

        // Act & Assert – second event should be denied
        Object secondEvent = new Object();
        FilterReply secondReply = filter.decide(secondEvent);
        assertThat(secondReply, is(FilterReply.DENY));

        // Verify that the evaluator was invoked exactly twice
        Mockito.verify(mockEval, Mockito.times(2)).evaluate(Mockito.any());
    }
}
