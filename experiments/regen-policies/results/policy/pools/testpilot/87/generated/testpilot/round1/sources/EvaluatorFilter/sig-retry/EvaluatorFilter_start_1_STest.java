package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EvaluatorFilter_start_1_STest {

    @Test
    public void testStart() {
        // ----- normal successful start -----
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> goodEvaluator = mock(EventEvaluator.class);

        // make the mock behave like a real evaluator: start() sets a flag,
        // isStarted() returns the flag value
        AtomicBoolean goodStarted = new AtomicBoolean(false);
        doAnswer(invocation -> {
            goodStarted.set(true);
            return null;
        }).when(goodEvaluator).start();
        when(goodEvaluator.isStarted()).thenAnswer(invocation -> goodStarted.get());

        EvaluatorFilter<Object> goodFilter = new EvaluatorFilter<>();
        goodFilter.setEvaluator(goodEvaluator);
        goodFilter.start();

        // the filter should be started and the evaluator's start() method must have been invoked once
        assertTrue("Filter should be started when evaluator starts without error", goodFilter.isStarted());
        verify(goodEvaluator, times(1)).start();

        // ----- start when evaluator throws EvaluationException -----
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> badEvaluator = mock(EventEvaluator.class);

        // make start() throw the expected exception
        doThrow(new EvaluationException("forced failure", new RuntimeException()))
                .when(badEvaluator).start();

        // ensure isStarted() returns false (default) – no need to stub explicitly
        EvaluatorFilter<Object> badFilter = new EvaluatorFilter<>();
        badFilter.setEvaluator(badEvaluator);
        badFilter.start();

        // the filter must not be started because the evaluator failed
        assertFalse("Filter must not be started when evaluator throws EvaluationException", badFilter.isStarted());
        // evaluator.start() should still have been called exactly once
        verify(badEvaluator, times(1)).start();
    }
}
