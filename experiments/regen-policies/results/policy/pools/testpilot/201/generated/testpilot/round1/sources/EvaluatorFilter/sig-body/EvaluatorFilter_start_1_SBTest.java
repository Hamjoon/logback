package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.matches;

/**
 * Tests for {@link EvaluatorFilter#start()}.
 */
public class EvaluatorFilter_start_1_SBTest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) When an evaluator is set the filter must start
        // -------------------------------------------------
        EvaluatorFilter<Object> filterWithEval = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEval = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        filterWithEval.setEvaluator(mockEval);

        filterWithEval.start();

        assertTrue("Filter should be started when evaluator is present", filterWithEval.isStarted());

        // -------------------------------------------------
        // 2) When no evaluator is set the filter must NOT start
        //    and must log an error
        // -------------------------------------------------
        EvaluatorFilter<Object> rawFilter = new EvaluatorFilter<>();
        // Spy to be able to verify protected addError call
        EvaluatorFilter<Object> filterWithoutEval = Mockito.spy(rawFilter);

        filterWithoutEval.start();

        assertFalse("Filter must not be started when evaluator is missing", filterWithoutEval.isStarted());
        // Verify that addError was invoked with the expected message
        Mockito.verify(filterWithoutEval).addError(matches("No evaluator set for filter .*"));
    }
}
