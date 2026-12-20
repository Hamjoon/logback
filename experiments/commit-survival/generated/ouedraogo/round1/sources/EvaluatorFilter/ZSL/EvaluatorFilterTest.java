package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /**
     * A very small concrete implementation of {@link EventEvaluator} that can be
     * configured to return a fixed boolean value, to be not started, or to throw
     * an {@link EvaluationException}.  All {@link ContextAware} methods are
     * implemented as no‑ops because they are not needed for the logic under
     * test.
     */
    private static class SimpleStringEvaluator implements EventEvaluator<String> {
        private boolean started = false;
        private boolean result = false;
        private boolean throwException = false;
        private String name = "simpleEvaluator";

        // configuration helpers
        SimpleStringEvaluator returnResult(boolean result) {
            this.result = result;
            return this;
        }

        SimpleStringEvaluator willThrowException(boolean flag) {
            this.throwException = flag;
            return this;
        }

        // LifeCycle -----------------------------------------------------------
        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        // EventEvaluator ------------------------------------------------------
        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (throwException) {
                throw new EvaluationException("forced exception");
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

        // ContextAware (no‑op implementations) --------------------------------
        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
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
    public void testStartFailsWhenEvaluatorIsMissing() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        // No evaluator is set
        filter.start();
        assertFalse("Filter should not be started when evaluator is missing", filter.isStarted());
    }

    @Test
    public void testStartSucceedsWhenEvaluatorIsPresent() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator().returnResult(true);
        evaluator.start();               // evaluator must be started before filter.start()
        filter.setEvaluator(evaluator);
        filter.start();
        assertTrue("Filter should be started when a valid evaluator is present", filter.isStarted());
    }

    @Test
    public void testDecideReturnsNeutralWhenFilterNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator().returnResult(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        // filter.start() is NOT called -> filter not started
        FilterReply reply = filter.decide("any event");
        assertEquals("When filter is not started, decide must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideReturnsNeutralWhenEvaluatorNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator().returnResult(true);
        // evaluator.start() is NOT called -> evaluator not started
        filter.setEvaluator(evaluator);
        filter.start(); // filter started
        FilterReply reply = filter.decide("any event");
        assertEquals("When evaluator is not started, decide must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideReturnsOnMatchWhenEvaluatorEvaluatesTrue() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator()
                .returnResult(true);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event that evaluates true");
        assertEquals("When evaluator returns true, decide must return the onMatch reply",
                FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideReturnsOnMismatchWhenEvaluatorEvaluatesFalse() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator()
                .returnResult(false);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event that evaluates false");
        assertEquals("When evaluator returns false, decide must return the onMismatch reply",
                FilterReply.DENY, reply);
    }

    @Test
    public void testDecideHandlesEvaluationExceptionGracefully() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator()
                .willThrowException(true);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event that causes exception");
        assertEquals("When evaluator throws EvaluationException, decide must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }
}
