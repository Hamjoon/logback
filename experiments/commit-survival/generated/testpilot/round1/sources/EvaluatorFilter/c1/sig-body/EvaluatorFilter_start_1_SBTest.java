package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#start()}.
 */
public class EvaluatorFilter_start_1_SBTest {

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // 1. When an evaluator is supplied the filter must start normally.
        // ------------------------------------------------------------
        EvaluatorFilter filterWithEval = new EvaluatorFilter();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        filterWithEval.setEvaluator(mockEvaluator);

        filterWithEval.start();

        // the filter should be marked as started
        assertTrue("Filter should be started when evaluator is set", filterWithEval.isStarted());

        // ------------------------------------------------------------
        // 2. When no evaluator is set the filter must not start and must log an error.
        // ------------------------------------------------------------
        // Use a spy so we can verify the protected addError call.
        EvaluatorFilter filterWithoutEval = Mockito.spy(new EvaluatorFilter());

        // Ensure the evaluator field is null (it is by default)
        assertNull("Evaluator should be null before start()", filterWithoutEval.getEvaluator());

        filterWithoutEval.start();

        // The filter must remain not started
        assertFalse("Filter must not be started when evaluator is missing", filterWithoutEval.isStarted());

        // Verify that addError was invoked with the expected message.
        String expectedMessage = "No evaluator set for filter " + filterWithoutEval.getName();
        Mockito.verify(filterWithoutEval).addError(expectedMessage);
    }
}
