package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /**
     * Simple concrete implementation of {@link EventEvaluator} used in the tests.
     * It allows us to control the return value of {@code evaluate},
     * whether it throws an {@link EvaluationException},
     * and its life‑cycle state.
     */
    private static class SimpleEvaluator implements EventEvaluator<String> {
        private boolean started = false;
        private boolean result = false;
        private boolean throwException = false;
        private EvaluationException exceptionToThrow = null;
        private String name = "simple";

        // ---------- configuration ----------
        void setResult(boolean result) {
            this.result = result;
        }

        void setThrowException(boolean throwException, EvaluationException ex) {
            this.throwException = throwException;
            this.exceptionToThrow = ex;
        }

        // ---------- LifeCycle ----------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // ---------- EventEvaluator ----------
        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (throwException) {
                if (exceptionToThrow != null) {
                    throw exceptionToThrow;
                } else {
                    throw new EvaluationException("forced");
                }
            }
            return result;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        // ---------- ContextAware (no‑op implementations) ----------
        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    @Test
    public void testDecideReturnsNeutralWhenFilterNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(true);
        evaluator.start();               // evaluator is started
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        // NOTE: we deliberately do NOT start the filter itself
        assertFalse(filter.isStarted());

        FilterReply reply = filter.decide("anyEvent");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideReturnsNeutralWhenEvaluatorNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(true);
        // evaluator is NOT started
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();                  // starts the filter (evaluator still stopped)

        assertTrue(filter.isStarted());
        assertFalse(evaluator.isStarted());

        FilterReply reply = filter.decide("anyEvent");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideReturnsOnMatchWhenEvaluatorTrue() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(true);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideReturnsOnMismatchWhenEvaluatorFalse() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(false);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.DENY, reply);
    }

    @Test
    public void testDecideReturnsNeutralWhenEvaluatorThrowsException() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setThrowException(true, new EvaluationException("forced"));
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.NEUTRAL, reply);
        // We do not verify the logged error because Context/StatusManager are not set up in this unit test.
    }

    @Test
    public void testStartFailsWhenEvaluatorIsMissing() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        // No evaluator is set
        filter.start();

        assertFalse("Filter should not be started when evaluator is missing", filter.isStarted());
    }

    @Test
    public void testStartSucceedsWhenEvaluatorIsPresent() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        filter.setEvaluator(evaluator);
        filter.start();

        assertTrue("Filter should be started when evaluator is present", filter.isStarted());
    }

    @Test
    public void testOnMatchAndOnMismatchConfiguration() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(true);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.DENY);
        filter.setOnMismatch(FilterReply.ACCEPT);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.DENY, reply); // because evaluator returned true => onMatch

        // flip evaluator result
        evaluator.setResult(false);
        reply = filter.decide("event");
        assertEquals(FilterReply.ACCEPT, reply); // now onMismatch is used
    }
}
