package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#decide(Object)}.
 */
public class EvaluatorFilter_decide_4_STest {

    @Test
    public void testDecide() throws Exception {
        // Create the filter and configure its replies
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // ---------- case 1: evaluator returns true ----------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> trueEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.when(trueEvaluator.evaluate(Mockito.any())).thenReturn(true);
        filter.setEvaluator(trueEvaluator);
        // No need to start the filter for decide() – it works without lifecycle calls
        Object event = new Object();
        FilterReply replyTrue = filter.decide(event);
        assertThat(replyTrue, is(FilterReply.ACCEPT));

        // ---------- case 2: evaluator returns false ----------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> falseEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.when(falseEvaluator.evaluate(Mockito.any())).thenReturn(false);
        filter.setEvaluator(falseEvaluator);
        FilterReply replyFalse = filter.decide(event);
        assertThat(replyFalse, is(FilterReply.DENY));

        // ---------- case 3: evaluator throws EvaluationException ----------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> exceptionEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.when(exceptionEvaluator.evaluate(Mockito.any()))
               .thenThrow(new EvaluationException("forced exception"));
        filter.setEvaluator(exceptionEvaluator);
        FilterReply replyException = filter.decide(event);
        // According to Logback's contract, an exception results in NEUTRAL
        assertThat(replyException, is(FilterReply.NEUTRAL));
    }
}
