package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class EvaluatorFilter_decide_4_SBTest {

    @Test
    public void testDecide() throws EvaluationException {
        // a dummy event – the concrete type is irrelevant for the test
        Object event = new Object();

        // -----------------------------------------------------------------
        // Scenario 1: filter not started → NEUTRAL
        // -----------------------------------------------------------------
        EvaluatorFilter<Object> filter = Mockito.spy(new EvaluatorFilter<>());
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluatorA = (EventEvaluator<Object>) mock(EventEvaluator.class);
        when(evaluatorA.isStarted()).thenReturn(true);
        filter.setEvaluator(evaluatorA);

        // filter is NOT started
        assertEquals(FilterReply.NEUTRAL, filter.decide(event));

        // -----------------------------------------------------------------
        // Scenario 2: filter started but evaluator not started → NEUTRAL
        // -----------------------------------------------------------------
        filter.start(); // now the filter is started
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluatorB = (EventEvaluator<Object>) mock(EventEvaluator.class);
        when(evaluatorB.isStarted()).thenReturn(false);
        filter.setEvaluator(evaluatorB);

        assertEquals(FilterReply.NEUTRAL, filter.decide(event));

        // -----------------------------------------------------------------
        // Scenario 3: evaluator returns true → onMatch (ACCEPT)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluatorC = (EventEvaluator<Object>) mock(EventEvaluator.class);
        when(evaluatorC.isStarted()).thenReturn(true);
        when(evaluatorC.evaluate(event)).thenReturn(true);
        filter.setEvaluator(evaluatorC);

        assertEquals(FilterReply.ACCEPT, filter.decide(event));

        // -----------------------------------------------------------------
        // Scenario 4: evaluator returns false → onMismatch (DENY)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluatorD = (EventEvaluator<Object>) mock(EventEvaluator.class);
        when(evaluatorD.isStarted()).thenReturn(true);
        when(evaluatorD.evaluate(event)).thenReturn(false);
        filter.setEvaluator(evaluatorD);

        assertEquals(FilterReply.DENY, filter.decide(event));

        // -----------------------------------------------------------------
        // Scenario 5: evaluator throws EvaluationException → NEUTRAL and error logged
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluatorE = (EventEvaluator<Object>) mock(EventEvaluator.class);
        when(evaluatorE.isStarted()).thenReturn(true);
        when(evaluatorE.getName()).thenReturn("mockEval");
        EvaluationException evalEx = new EvaluationException("simulated failure");
        when(evaluatorE.evaluate(event)).thenThrow(evalEx);
        filter.setEvaluator(evaluatorE);

        assertEquals(FilterReply.NEUTRAL, filter.decide(event));
        // verify that the filter recorded the error
        verify(filter).addError("Evaluator mockEval threw an exception", evalEx);
    }
}
