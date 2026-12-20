package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#start()}.
 */
public class EvaluatorFilter_start_1_SBTest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) When an evaluator is set the filter should start
        // -------------------------------------------------
        EvaluatorFilter<Object> filterWithEval = new EvaluatorFilter<>();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);
        filterWithEval.setEvaluator(mockEvaluator);

        filterWithEval.start();

        // the filter must be marked as started
        assertTrue("Filter should be started when evaluator is present", filterWithEval.isStarted());

        // -------------------------------------------------
        // 2) When no evaluator is set the filter must not start
        //    and must log an error via addError(...)
        // -------------------------------------------------
        EvaluatorFilter<Object> filterWithoutEval = Mockito.spy(new EvaluatorFilter<>());

        // ensure evaluator is null (default state)
        filterWithoutEval.start();

        // the filter must remain not started
        assertFalse("Filter must not be started when evaluator is missing", filterWithoutEval.isStarted());

        // verify that addError was called with the expected message
        String expectedMessage = "No evaluator set for filter " + filterWithoutEval.getName();
        Mockito.verify(filterWithoutEval).addError(expectedMessage);
    }
}
