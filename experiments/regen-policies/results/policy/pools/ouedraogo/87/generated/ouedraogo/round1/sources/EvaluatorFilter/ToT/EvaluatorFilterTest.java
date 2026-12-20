package ch.qos.logback.core.filter;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EvaluatorFilter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>filter start‑up behaviour (with/without an evaluator)</li>
 *   <li>decision logic when the filter or the evaluator is not started</li>
 *   <li>decision logic for true / false evaluator results</li>
 *   <li>handling of {@link EvaluationException}</li>
 *   <li>correct usage of {@code onMatch} / {@code onMismatch}</li>
 * </ul>
 *
 * <p>Only concrete classes that can be instantiated with the public API are used.
 * No mocking or subclassing of library abstract classes/interfaces is performed.
 */
public class EvaluatorFilterTest {

    /**
     * Simple concrete {@link EventEvaluator} implementation used in the tests.
     *
     * <p>It can be configured to:
     * <ul>
     *   <li>return a predefined boolean result</li>
     *   <li>throw an {@link EvaluationException}</li>
     *   <li>be started / stopped independently</li>
     * </ul>
     */
    private static class SimpleStringEvaluator extends ContextAwareBase implements EventEvaluator<String> {
        private boolean started = false;
        private boolean result = false;
        private boolean throwException = false;
        private String name = "simpleEvaluator";

        /** configure the boolean result returned by {@link #evaluate(Object)} */
        void setResult(boolean result) {
            this.result = result;
        }

        /** configure whether {@link #evaluate(Object)} throws an {@link EvaluationException} */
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

        // LifeCycle methods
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
    }

    /**
     * Helper method that creates a fully‑configured filter ready for a decision test.
     *
     * @param evaluator the evaluator to be attached
     * @param onMatch   reply used when evaluator returns {@code true}
     * @param onMis     reply used when evaluator returns {@code false}
     * @return a started {@link EvaluatorFilter}
     */
    private EvaluatorFilter<String> createStartedFilter(EventEvaluator<String> evaluator,
                                                        FilterReply onMatch,
                                                        FilterReply onMis) {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(onMatch);
        filter.setOnMismatch(onMis);
        // start both evaluator and filter
        if (evaluator instanceof LifeCycle) {
            ((LifeCycle) evaluator).start();
        }
        filter.start();
        return filter;
    }

    @Test
    public void startWithoutEvaluatorDoesNotStartFilter() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setName("filterWithoutEvaluator");
        filter.start();

        // because no evaluator is set, the filter must stay stopped
        assertFalse("Filter should not be started when evaluator is null", filter.isStarted());
    }

    @Test
    public void startWithEvaluatorStartsFilter() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.start();

        assertTrue("Filter should be started when evaluator is present", filter.isStarted());
        // the filter does not start the evaluator automatically
        assertFalse("Evaluator should still be stopped (not started by the filter)", evaluator.isStarted());
    }

    @Test
    public void decideReturnsNeutralWhenFilterNotStarted() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.start();                     // evaluator is ready
        evaluator.setResult(true);             // would normally cause ACCEPT

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        // deliberately NOT calling filter.start()
        FilterReply reply = filter.decide("any event");

        assertEquals("When filter is not started, decision must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decideReturnsNeutralWhenEvaluatorNotStarted() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator(); // not started
        evaluator.setResult(true);

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.start(); // filter is started, evaluator is not

        FilterReply reply = filter.decide("any event");

        assertEquals("When evaluator is not started, decision must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decideReturnsOnMatchWhenEvaluatorEvaluatesTrue() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(true);

        EvaluatorFilter<String> filter = createStartedFilter(evaluator,
                FilterReply.ACCEPT, FilterReply.DENY);

        FilterReply reply = filter.decide("event that matches");

        assertEquals("Evaluator returned true → should return onMatch (ACCEPT)",
                FilterReply.ACCEPT, reply);
    }

    @Test
    public void decideReturnsOnMismatchWhenEvaluatorEvaluatesFalse() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(false);

        EvaluatorFilter<String> filter = createStartedFilter(evaluator,
                FilterReply.ACCEPT, FilterReply.DENY);

        FilterReply reply = filter.decide("event that does not match");

        assertEquals("Evaluator returned false → should return onMismatch (DENY)",
                FilterReply.DENY, reply);
    }

    @Test
    public void decideHandlesEvaluationExceptionAndReturnsNeutral() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setThrowException(true); // force EvaluationException

        EvaluatorFilter<String> filter = createStartedFilter(evaluator,
                FilterReply.ACCEPT, FilterReply.DENY);

        FilterReply reply = filter.decide("event causing exception");

        assertEquals("When evaluator throws EvaluationException, decision must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
        // The filter internally calls addError(...), but we do not verify the status manager
        // because its concrete implementation is outside the scope of this test suite.
    }
}
