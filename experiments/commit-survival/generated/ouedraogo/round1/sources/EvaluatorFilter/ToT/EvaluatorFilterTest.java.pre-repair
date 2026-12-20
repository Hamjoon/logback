package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /**
     * Simple concrete implementation of {@link EventEvaluator} used only for
     * testing.  It allows us to control the return value of {@code evaluate},
     * whether it throws an {@link EvaluationException}, and its life‑cycle
     * state.
     */
    private static class SimpleEvaluator implements EventEvaluator<String> {

        private boolean started = false;
        private boolean result = false;
        private boolean throwException = false;
        private String name = "simpleEvaluator";
        private Context context;

        /** configure the boolean result returned by {@link #evaluate(Object)} */
        void setResult(boolean result) {
            this.result = result;
        }

        /** configure whether {@link #evaluate(Object)} should throw */
        void setThrowException(boolean throwException) {
            this.throwException = throwException;
        }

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

        /* LifeCycle implementation */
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

        /* ContextAware implementation – not needed for the tests */
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }
    }

    /** 1. start() without an evaluator – filter must stay stopped */
    @Test
    public void testStartWithoutEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.start();
        assertFalse("Filter should not be started when evaluator is missing", filter.isStarted());
    }

    /** 2. start() with a properly set evaluator – filter becomes started */
    @Test
    public void testStartWithEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator ev = new SimpleEvaluator();
        filter.setEvaluator(ev);
        filter.start();
        assertTrue("Filter should be started when evaluator is present", filter.isStarted());
    }

    /** 3. decide() returns NEUTRAL when filter is not started */
    @Test
    public void testDecideWhenFilterNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setResult(true);
        ev.start();               // evaluator is started
        filter.setEvaluator(ev); // evaluator attached, but filter not started
        FilterReply reply = filter.decide("any");
        assertEquals("When filter is not started, decide must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /** 4. decide() returns NEUTRAL when evaluator is not started */
    @Test
    public void testDecideWhenEvaluatorNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator ev = new SimpleEvaluator(); // not started
        ev.setResult(true);
        filter.setEvaluator(ev);
        filter.start(); // filter started, evaluator still not started
        FilterReply reply = filter.decide("any");
        assertEquals("When evaluator is not started, decide must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /** 5. decide() returns the value of onMatch when evaluation succeeds */
    @Test
    public void testDecideOnMatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setResult(true);
        ev.start();
        filter.setEvaluator(ev);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("any");
        assertEquals("When evaluator returns true, decide must return onMatch (ACCEPT)",
                FilterReply.ACCEPT, reply);
    }

    /** 6. decide() returns the value of onMismatch when evaluation fails */
    @Test
    public void testDecideOnMismatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setResult(false);
        ev.start();
        filter.setEvaluator(ev);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("any");
        assertEquals("When evaluator returns false, decide must return onMismatch (DENY)",
                FilterReply.DENY, reply);
    }

    /** 7. decide() swallows EvaluationException and returns NEUTRAL */
    @Test
    public void testDecideEvaluationException() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setThrowException(true);
        ev.start();
        filter.setEvaluator(ev);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("any");
        assertEquals("When evaluator throws EvaluationException, decide must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }
}
