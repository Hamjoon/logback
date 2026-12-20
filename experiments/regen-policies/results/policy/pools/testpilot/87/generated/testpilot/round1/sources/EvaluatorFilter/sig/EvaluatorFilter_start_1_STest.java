package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EvaluatorFilter_start_1_STest {

    @Test
    public void testStart() {
        // ----- normal successful start -----
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> goodEvaluator = mock(EventEvaluator.class);
        // the default behaviour of a mock is to do nothing, i.e. no exception
        EvaluatorFilter<Object> goodFilter = new EvaluatorFilter<>();
        goodFilter.setEvaluator(goodEvaluator);

        goodFilter.start();

        // the filter should be started and the evaluator's start() method must have been invoked once
        assertTrue("Filter should be started when evaluator starts without error", goodFilter.isStarted());
        verify(goodEvaluator, times(1)).start();

        // ----- start when evaluator throws EvaluationException -----
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> badEvaluator = mock(EventEvaluator.class);
        doThrow(new EvaluationException("forced failure", new RuntimeException()))
                .when(badEvaluator).start();

        EvaluatorFilter<Object> badFilter = new EvaluatorFilter<>();
        badFilter.setEvaluator(badEvaluator);

        badFilter.start();

        // the filter must not be started because the evaluator failed
        assertFalse("Filter must not be started when evaluator throws EvaluationException", badFilter.isStarted());
        // evaluator.start() should still have been called exactly once
        verify(badEvaluator, times(1)).start();
    }
}
