package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link EventEvaluatorBase#start()}.
 */
public class EventEvaluatorBase_start_4_STest {

    /**
     * A concrete {@link EventEvaluatorBase} that records the error message passed to {@code addError}.
     */
    private static class RecordingEvaluator extends EventEvaluatorBase<Object> {
        private String recordedErrorMessage;

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        protected void addError(String msg) {
            recordedErrorMessage = msg;
            super.addError(msg);
        }

        String getRecordedErrorMessage() {
            return recordedErrorMessage;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) When a Context is supplied the evaluator should start.
        // -------------------------------------------------
        EventEvaluatorBase<Object> evaluatorWithContext = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                return false;
            }
        };
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        evaluatorWithContext.setContext(mockContext);
        evaluatorWithContext.start();

        assertThat("Evaluator should be started when a context is set",
                evaluatorWithContext.isStarted(), is(true));

        // -------------------------------------------------
        // 2) When no Context is supplied the evaluator must not start and must log an error.
        // -------------------------------------------------
        RecordingEvaluator evaluatorWithoutContext = new RecordingEvaluator();
        // Do NOT set a context
        evaluatorWithoutContext.start();

        // Verify that an error containing "No context" was recorded
        String errorMsg = evaluatorWithoutContext.getRecordedErrorMessage();
        assertNotNull("An error message should have been recorded", errorMsg);
        assertThat("Error message should mention missing context",
                errorMsg, containsString("No context"));

        // Verify that the evaluator was not started
        assertThat("Evaluator must NOT be started when no context is set",
                evaluatorWithoutContext.isStarted(), is(false));
    }
}
