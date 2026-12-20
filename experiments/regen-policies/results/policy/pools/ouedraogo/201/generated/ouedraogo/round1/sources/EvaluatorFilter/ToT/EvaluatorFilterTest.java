package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /**
     * A tiny concrete {@link EventEvaluator} implementation used only for the
     * purpose of these unit tests. It allows us to control the return value,
     * the life‑cycle state and whether an {@link EvaluationException} should be
     * thrown.
     */
    private static class SimpleEvaluator implements EventEvaluator<String> {

        private boolean started = false;
        private boolean result = false;
        private boolean throwException = false;
        private EvaluationException exceptionToThrow = null;
        private String name = "simpleEvaluator";

        SimpleEvaluator() {
        }

        SimpleEvaluator(boolean result) {
            this.result = result;
        }

        SimpleEvaluator(boolean result, EvaluationException ex) {
            this.result = result;
            this.throwException = true;
            this.exceptionToThrow = ex;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (throwException) {
                throw exceptionToThrow;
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

        // ----- LifeCycle ----------------------------------------------------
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

        // ----- ContextAware -------------------------------------------------
        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op for the test
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op for the test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for the test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for the test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for the test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for the test
        }

        @Override
        public void addError(String msg) {
            // no‑op for the test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for the test
        }
    }

    /** 
     * Verify that a filter without an {@link EventEvaluator} does not start
     * and stays in the {@link FilterReply#NEUTRAL} state.
     */
    @Test
    public void testStartWithoutEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.start(); // no evaluator set
        assertFalse("Filter must not be started when evaluator is missing", filter.isStarted());
        // decide should return NEUTRAL because the filter is not started
        assertEquals(FilterReply.NEUTRAL, filter.decide("any event"));
    }

    /**
     * When the evaluator evaluates to {@code true} the filter must return the
     * value configured via {@code setOnMatch}.
     */
    @Test
    public void testDecideMatchReturnsOnMatch() {
        // evaluator that always returns true
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        evaluator.start();

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        assertTrue("Filter must be started", filter.isStarted());
        assertEquals("When evaluator matches, filter should return onMatch",
                FilterReply.ACCEPT, filter.decide("irrelevant"));
    }

    /**
     * When the evaluator evaluates to {@code false} the filter must return the
     * value configured via {@code setOnMismatch}.
     */
    @Test
    public void testDecideMismatchReturnsOnMismatch() {
        // evaluator that always returns false
        SimpleEvaluator evaluator = new SimpleEvaluator(false);
        evaluator.start();

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        assertEquals("When evaluator does not match, filter should return onMismatch",
                FilterReply.DENY, filter.decide("some event"));
    }

    /**
     * If the evaluator throws an {@link EvaluationException} the filter must
     * swallow the exception, log an error and return {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideWhenEvaluatorThrowsException() {
        EvaluationException evalEx = new EvaluationException("boom");
        SimpleEvaluator evaluator = new SimpleEvaluator(false, evalEx);
        evaluator.start();

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        // Even though onMatch/onMismatch are set, the exception forces NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.decide("event causing exception"));
    }

    /**
     * The filter must return {@link FilterReply#NEUTRAL} when either the filter
     * itself or the evaluator is not started.
     */
    @Test
    public void testDecideWhenNotStartedReturnsNeutral() {
        // case 1 – filter not started
        SimpleEvaluator evaluator1 = new SimpleEvaluator(true);
        evaluator1.start(); // evaluator is ready
        EvaluatorFilter<String> filter1 = new EvaluatorFilter<>();
        filter1.setEvaluator(evaluator1);
        filter1.setOnMatch(FilterReply.ACCEPT);
        filter1.setOnMismatch(FilterReply.DENY);
        // deliberately NOT calling filter1.start()
        assertFalse("Filter must be not started", filter1.isStarted());
        assertEquals("Decide must be NEUTRAL when filter is not started",
                FilterReply.NEUTRAL, filter1.decide("any"));

        // case 2 – evaluator not started
        SimpleEvaluator evaluator2 = new SimpleEvaluator(true);
        // evaluator2.start() is NOT called
        EvaluatorFilter<String> filter2 = new EvaluatorFilter<>();
        filter2.setEvaluator(evaluator2);
        filter2.setOnMatch(FilterReply.ACCEPT);
        filter2.setOnMismatch(FilterReply.DENY);
        filter2.start(); // filter started, but evaluator stays stopped
        assertTrue("Filter must be started", filter2.isStarted());
        assertFalse("Evaluator must be not started", evaluator2.isStarted());
        assertEquals("Decide must be NEUTRAL when evaluator is not started",
                FilterReply.NEUTRAL, filter2.decide("any"));
    }

    /**
     * By default both {@code onMatch} and {@code onMismatch} are {@link FilterReply#NEUTRAL}.
     * Verify that the default behaviour is indeed neutral when the evaluator
     * yields true or false.
     */
    @Test
    public void testDefaultRepliesAreNeutral() {
        // evaluator returns true
        SimpleEvaluator evalTrue = new SimpleEvaluator(true);
        evalTrue.start();

        EvaluatorFilter<String> filterTrue = new EvaluatorFilter<>();
        filterTrue.setEvaluator(evalTrue);
        filterTrue.start(); // use defaults (no explicit setOnMatch / setOnMismatch)

        assertEquals(FilterReply.NEUTRAL, filterTrue.decide("event"));

        // evaluator returns false
        SimpleEvaluator evalFalse = new SimpleEvaluator(false);
        evalFalse.start();

        EvaluatorFilter<String> filterFalse = new EvaluatorFilter<>();
        filterFalse.setEvaluator(evalFalse);
        filterFalse.start();

        assertEquals(FilterReply.NEUTRAL, filterFalse.decide("event"));
    }
}
