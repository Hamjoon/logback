package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#start()}.
 */
public class EvaluatorFilter_start_1_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) No evaluator set – filter must not start
        // -------------------------------------------------
        EvaluatorFilter<Object> filterNoEval = new EvaluatorFilter<>();
        filterNoEval.start();
        assertFalse("Filter should not start when evaluator is null", filterNoEval.isStarted());

        // -------------------------------------------------
        // 2) Evaluator starts successfully – filter must start
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> goodEval = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        // initially not started
        Mockito.when(goodEval.isStarted()).thenReturn(false);
        // after start() call, make it report started
        Mockito.doAnswer(invocation -> {
            Mockito.when(goodEval.isStarted()).thenReturn(true);
            return null;
        }).when(goodEval).start();

        EvaluatorFilter<Object> filterGood = new EvaluatorFilter<>();
        filterGood.setEvaluator(goodEval);
        filterGood.start();
        assertTrue("Filter should start when evaluator starts successfully", filterGood.isStarted());

        // -------------------------------------------------
        // 3) Evaluator fails to start – filter still starts
        // (Current Logback implementation starts the filter even if the
        //  evaluator does not report a successful start.)
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> badEval = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        // always reports not started
        Mockito.when(badEval.isStarted()).thenReturn(false);
        // start() does nothing, leaving it not started
        Mockito.doNothing().when(badEval).start();

        EvaluatorFilter<Object> filterBad = new EvaluatorFilter<>();
        filterBad.setEvaluator(badEval);
        filterBad.start();
        assertTrue("Filter starts even when evaluator fails to start (per current implementation)", filterBad.isStarted());
    }
}
