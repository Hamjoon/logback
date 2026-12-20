package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EvaluatorFilter#start()}.
 */
public class EvaluatorFilter_start_1_SBTest {

    @Test
    public void testStart() {
        // ----------- case 1: evaluator is set -----------
        TestFilter filterWithEval = new TestFilter();
        filterWithEval.setEvaluator(new DummyEvaluator());
        filterWithEval.start();

        // the filter should be started and no error recorded
        assertTrue("Filter should be started when evaluator is present", filterWithEval.isStarted());
        assertNull("No error should be recorded when evaluator is present", filterWithEval.errorMessage);

        // ----------- case 2: evaluator is NOT set -----------
        TestFilter filterWithoutEval = new TestFilter();
        filterWithoutEval.start();

        // the filter must NOT be started and an appropriate error must be recorded
        assertFalse("Filter must not be started when evaluator is missing", filterWithoutEval.isStarted());
        assertNotNull("An error message must be recorded when evaluator is missing", filterWithoutEval.errorMessage);
        assertThat(filterWithoutEval.errorMessage,
                Matchers.containsString("No evaluator set for filter"));
    }

    /**
     * Concrete subclass that exposes {@code addError} so we can capture the error message.
     */
    private static class TestFilter extends EvaluatorFilter<Object> {
        String errorMessage;

        @Override
        public void addError(String msg) {
            // capture the error message instead of delegating to the real status manager
            this.errorMessage = msg;
        }
    }

    /**
     * Minimal {@link EventEvaluator} implementation used for the positive test case.
     */
    private static class DummyEvaluator implements EventEvaluator<Object> {
        @Override
        public boolean evaluate(Object event) throws EvaluationException {
            // simple stub – always returns true
            return true;
        }

        // EventEvaluator requires a name to be set; for the test we can ignore it.
        @Override
        public void setName(String name) {
            // no‑op
        }
    }
}
