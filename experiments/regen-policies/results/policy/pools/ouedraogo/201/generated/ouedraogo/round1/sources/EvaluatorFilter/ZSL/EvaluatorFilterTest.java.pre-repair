package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EvaluatorFilter}.
 *
 * The tests use a small concrete implementation of {@link EventEvaluator}
 * that can be configured to return a fixed boolean value, to be not started,
 * or to throw an {@link EvaluationException}. This avoids the need for any
 * external mocking framework while still exercising all branches of the
 * {@code decide} method.
 */
public class EvaluatorFilterTest {

    /**
     * Minimal {@link EventEvaluator} implementation used only for testing.
     *
     * @param <E> the type of the event
     */
    private static class SimpleEvaluator<E> implements EventEvaluator<E>, ContextAware, LifeCycle {

        private boolean started = false;
        private final boolean resultToReturn;
        private final boolean throwException;
        private final String name;
        private Context context;

        /**
         * Creates an evaluator that returns {@code resultToReturn} when {@link #evaluate(Object)} is called.
         *
         * @param resultToReturn the boolean value to return
         */
        SimpleEvaluator(boolean resultToReturn) {
            this(resultToReturn, false, "simple-evaluator");
        }

        /**
         * Creates an evaluator that either returns a value or throws an {@link EvaluationException}.
         *
         * @param resultToReturn the boolean value to return (ignored if {@code throwException} is {@code true})
         * @param throwException whether {@link #evaluate(Object)} should throw an {@link EvaluationException}
         * @param name           the evaluator name (used only for error messages)
         */
        SimpleEvaluator(boolean resultToReturn, boolean throwException, String name) {
            this.resultToReturn = resultToReturn;
            this.throwException = throwException;
            this.name = name;
        }

        @Override
        public boolean evaluate(E event) throws EvaluationException {
            if (throwException) {
                throw new EvaluationException("forced exception");
            }
            return resultToReturn;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            // no‑op – name is immutable for this simple implementation
        }

        // --------------------------------------------------------------------
        // LifeCycle implementation
        // --------------------------------------------------------------------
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

        // --------------------------------------------------------------------
        // ContextAware implementation – minimal, no‑op versions are sufficient
        // --------------------------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op for tests
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for tests
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for tests
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for tests
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for tests
        }

        @Override
        public void addError(String msg) {
            // no‑op for tests
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for tests
        }
    }

    // ------------------------------------------------------------------------
    // 1. start() behaviour when no evaluator is supplied
    // ------------------------------------------------------------------------
    @Test
    public void startWithoutEvaluatorShouldNotStartFilter() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setName("filterWithoutEvaluator");
        filter.start();

        // The filter must stay stopped because there is no evaluator.
        assertFalse("Filter should not be started when evaluator is missing", filter.isStarted());
    }

    // ------------------------------------------------------------------------
    // 2. start() behaviour when an evaluator is supplied
    // ------------------------------------------------------------------------
    @Test
    public void startWithEvaluatorShouldStartFilter() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator<String> evaluator = new SimpleEvaluator<>(true);
        evaluator.start();                     // evaluator must be started before the filter starts
        filter.setEvaluator(evaluator);
        filter.setName("filterWithEvaluator");
        filter.start();

        assertTrue("Filter should be started when evaluator is present", filter.isStarted());
    }

    // ------------------------------------------------------------------------
    // 3. decide() returns NEUTRAL when filter is not started
    // ------------------------------------------------------------------------
    @Test
    public void decideWhenFilterNotStartedReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator<String> evaluator = new SimpleEvaluator<>(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        // Note: we intentionally DO NOT call filter.start()
        FilterReply reply = filter.decide("any-event");
        assertEquals("When the filter is not started, decide() must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    // ------------------------------------------------------------------------
    // 4. decide() returns NEUTRAL when evaluator is not started
    // ------------------------------------------------------------------------
    @Test
    public void decideWhenEvaluatorNotStartedReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator<String> evaluator = new SimpleEvaluator<>(true);
        // evaluator.start() is deliberately omitted
        filter.setEvaluator(evaluator);
        filter.start(); // filter itself is started
        FilterReply reply = filter.decide("any-event");
        assertEquals("When the evaluator is not started, decide() must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    // ------------------------------------------------------------------------
    // 5. decide() returns onMatch when evaluator evaluates to true
    // ------------------------------------------------------------------------
    @Test
    public void decideTrueEvaluationReturnsOnMatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator<String> evaluator = new SimpleEvaluator<>(true);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event-true");
        assertEquals("When evaluator returns true, filter should return the onMatch reply",
                FilterReply.ACCEPT, reply);
    }

    // ------------------------------------------------------------------------
    // 6. decide() returns onMismatch when evaluator evaluates to false
    // ------------------------------------------------------------------------
    @Test
    public void decideFalseEvaluationReturnsOnMismatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator<String> evaluator = new SimpleEvaluator<>(false);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event-false");
        assertEquals("When evaluator returns false, filter should return the onMismatch reply",
                FilterReply.DENY, reply);
    }

    // ------------------------------------------------------------------------
    // 7. decide() returns NEUTRAL when evaluator throws EvaluationException
    // ------------------------------------------------------------------------
    @Test
    public void decideWhenEvaluatorThrowsExceptionReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        // Configure the evaluator to throw an EvaluationException
        SimpleEvaluator<String> evaluator = new SimpleEvaluator<>(true, true, "throwing-evaluator");
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event-exception");
        assertEquals("When evaluator throws EvaluationException, decide() must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    // ------------------------------------------------------------------------
    // 8. getEvaluator() returns the evaluator that was set
    // ------------------------------------------------------------------------
    @Test
    public void getEvaluatorReturnsConfiguredInstance() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator<String> evaluator = new SimpleEvaluator<>(true);
        filter.setEvaluator(evaluator);
        assertSame("getEvaluator() should return the exact instance that was set", evaluator, filter.getEvaluator());
    }
}
