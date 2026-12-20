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
    public void testDecide() throws EvaluationException {
        // Arrange: create filter and a mock evaluator
        EvaluatorFilter<Object> filter = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        Object event = new Object();

        // 1️⃣ Evaluator returns true → should get the onMatch reply (ACCEPT)
        Mockito.when(evaluator.evaluate(event)).thenReturn(true);
        assertEquals("When evaluator returns true, decide() must return onMatch",
                FilterReply.ACCEPT, filter.decide(event));

        // 2️⃣ Evaluator returns false → should get the onMismatch reply (DENY)
        Mockito.when(evaluator.evaluate(event)).thenReturn(false);
        assertEquals("When evaluator returns false, decide() must return onMismatch",
                FilterReply.DENY, filter.decide(event));

        // 3️⃣ Evaluator throws EvaluationException → filter must fall back to NEUTRAL
        Mockito.when(evaluator.evaluate(event)).thenThrow(new EvaluationException("boom"));
        assertEquals("When evaluator throws, decide() must return NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(event));
    }
}
