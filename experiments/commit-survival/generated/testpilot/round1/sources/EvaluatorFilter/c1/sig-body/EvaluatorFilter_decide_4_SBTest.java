package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link EvaluatorFilter#decide(Object)} method covering
 * the main decision branches:
 * <ul>
 *   <li>filter not started</li>
 *   <li>evaluator not started</li>
 *   <li>evaluator returns {@code true}</li>
 *   <li>evaluator returns {@code false}</li>
 *   <li>evaluator throws {@link EvaluationException}</li>
 * </ul>
 */
public class EvaluatorFilter_decide_4_SBTest {

    @Test
    public void testDecide() {
        Object event = new Object();

        // 1. Filter not started → NEUTRAL
        EvaluatorFilter<Object> filterNotStarted = new EvaluatorFilter<>();
        filterNotStarted.setEvaluator(Mockito.mock(EventEvaluator.class));
        assertEquals(FilterReply.NEUTRAL, filterNotStarted.decide(event));

        // 2. Filter started but evaluator not started → NEUTRAL
        EventEvaluator<Object> evalNotStarted = Mockito.mock(EventEvaluator.class);
        Mockito.when(evalNotStarted.isStarted()).thenReturn(false);
        EvaluatorFilter<Object> filterEvalNotStarted = new EvaluatorFilter<>();
        filterEvalNotStarted.setEvaluator(evalNotStarted);
        filterEvalNotStarted.start(); // starts the filter but evaluator stays not started
        assertEquals(FilterReply.NEUTRAL, filterEvalNotStarted.decide(event));

        // 3. Evaluator returns true → onMatch (ACCEPT)
        EventEvaluator<Object> evalTrue = Mockito.mock(EventEvaluator.class);
        Mockito.when(evalTrue.isStarted()).thenReturn(true);
        Mockito.when(evalTrue.evaluate(event)).thenReturn(true);
        EvaluatorFilter<Object> filterTrue = new EvaluatorFilter<>();
        filterTrue.setEvaluator(evalTrue);
        filterTrue.setOnMatch(FilterReply.ACCEPT);
        filterTrue.setOnMismatch(FilterReply.DENY);
        filterTrue.start();
        assertEquals(FilterReply.ACCEPT, filterTrue.decide(event));

        // 4. Evaluator returns false → onMismatch (DENY)
        EventEvaluator<Object> evalFalse = Mockito.mock(EventEvaluator.class);
        Mockito.when(evalFalse.isStarted()).thenReturn(true);
        Mockito.when(evalFalse.evaluate(event)).thenReturn(false);
        EvaluatorFilter<Object> filterFalse = new EvaluatorFilter<>();
        filterFalse.setEvaluator(evalFalse);
        filterFalse.setOnMatch(FilterReply.ACCEPT);
        filterFalse.setOnMismatch(FilterReply.DENY);
        filterFalse.start();
        assertEquals(FilterReply.DENY, filterFalse.decide(event));

        // 5. Evaluator throws EvaluationException → NEUTRAL
        EventEvaluator<Object> evalException = Mockito.mock(EventEvaluator.class);
        Mockito.when(evalException.isStarted()).thenReturn(true);
        Mockito.when(evalException.evaluate(event)).thenThrow(new EvaluationException("boom"));
        EvaluatorFilter<Object> filterException = new EvaluatorFilter<>();
        filterException.setEvaluator(evalException);
        filterException.setOnMatch(FilterReply.ACCEPT);
        filterException.setOnMismatch(FilterReply.DENY);
        filterException.start();
        assertEquals(FilterReply.NEUTRAL, filterException.decide(event));
    }
}
