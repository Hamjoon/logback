package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#decide(Object)}.
 */
public class EvaluatorFilter_decide_4_STest {

    @Test
    public void testDecide() {
        // Prepare a dummy event
        Object event = new Object();

        // -----------------------------------------------------------------
        // 1) Evaluator returns true → should return the configured onMatch
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> trueEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        // use doReturn to avoid invoking the method (which throws a checked exception)
        Mockito.doReturn(true).when(trueEvaluator).evaluate(Mockito.any());

        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        filter.setEvaluator(trueEvaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("When evaluator returns true, filter should reply with onMatch",
                FilterReply.ACCEPT, filter.decide(event));

        // -----------------------------------------------------------------
        // 2) Evaluator returns false → should return the configured onMismatch
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> falseEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.doReturn(false).when(falseEvaluator).evaluate(Mockito.any());
        filter.setEvaluator(falseEvaluator);

        assertEquals("When evaluator returns false, filter should reply with onMismatch",
                FilterReply.DENY, filter.decide(event));

        // -----------------------------------------------------------------
        // 3) Evaluator throws EvaluationException → should return NEUTRAL
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> exceptionEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.doThrow(new EvaluationException("forced exception"))
               .when(exceptionEvaluator).evaluate(Mockito.any());
        filter.setEvaluator(exceptionEvaluator);

        assertEquals("When evaluator throws, filter should reply with NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(event));
    }
}
