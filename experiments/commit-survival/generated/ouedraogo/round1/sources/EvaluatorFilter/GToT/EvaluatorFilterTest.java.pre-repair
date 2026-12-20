package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    private EvaluatorFilter<String> filter;
    private SimpleEventEvaluator<String> evaluator;

    /** Helper evaluator that can be programmed to succeed, fail or throw. */
    private static class SimpleEventEvaluator<E> extends ContextAwareBase
            implements EventEvaluator<E>, LifeCycle {

        private boolean started = false;
        private boolean result = false;
        private EvaluationException exceptionToThrow = null;
        private String name = "simpleEvaluator";

        void setResult(boolean result) { this.result = result; }
        void setException(EvaluationException e) { this.exceptionToThrow = e; }

        @Override
        public boolean evaluate(E event) throws EvaluationException {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return result;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        // LifeCycle
        @Override public void start() { started = true; }
        @Override public void stop()  { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Before
    public void setUp() {
        filter = new EvaluatorFilter<>();
        evaluator = new SimpleEventEvaluator<>();
        filter.setEvaluator(evaluator);
    }

    /** 1. start() succeeds when an evaluator is present. */
    @Test
    public void testStartWithEvaluator() {
        evaluator.start();               // the evaluator must be started
        filter.start();                  // now start the filter
        assertTrue("Filter should be started", filter.isStarted());
        assertTrue("Evaluator should still be started", evaluator.isStarted());
    }

    /** 2. start() does NOT start the filter when evaluator is missing. */
    @Test
    public void testStartWithoutEvaluator() {
        filter.setEvaluator(null);       // remove evaluator
        filter.start();
        assertFalse("Filter must stay stopped when evaluator is null", filter.isStarted());
        // The error is logged via ContextAwareBase; we only verify the state here.
    }

    /** 3. Getter / Setter for the evaluator work as expected. */
    @Test
    public void testGetSetEvaluator() {
        SimpleEventEvaluator<String> another = new SimpleEventEvaluator<>();
        filter.setEvaluator(another);
        assertSame("Getter must return the evaluator that was set", another, filter.getEvaluator());
    }

    /** 4. decide() returns NEUTRAL when the filter itself is not started. */
    @Test
    public void testDecideWhenFilterNotStarted() {
        // evaluator is started, filter is deliberately left stopped
        evaluator.start();
        FilterReply reply = filter.decide("any event");
        assertEquals("When filter is not started, reply must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /** 5. decide() returns NEUTRAL when the evaluator is not started. */
    @Test
    public void testDecideWhenEvaluatorNotStarted() {
        // start filter but keep evaluator stopped
        filter.start();                  // filter.start() will call super.start()
        // evaluator.isStarted() == false
        FilterReply reply = filter.decide("any event");
        assertEquals("When evaluator is not started, reply must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /** 6. decide() returns the value configured via onMatch when evaluation is true. */
    @Test
    public void testDecideOnMatch() {
        evaluator.setResult(true);
        evaluator.start();
        filter.start();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY); // irrelevant for this test

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator returns true, reply must be onMatch",
                FilterReply.ACCEPT, reply);
    }

    /** 7. decide() returns the value configured via onMismatch when evaluation is false. */
    @Test
    public void testDecideOnMismatch() {
        evaluator.setResult(false);
        evaluator.start();
        filter.start();

        filter.setOnMatch(FilterReply.ACCEPT); // irrelevant for this test
        filter.setOnMismatch(FilterReply.DENY);

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator returns false, reply must be onMismatch",
                FilterReply.DENY, reply);
    }

    /** 8. decide() catches EvaluationException and returns NEUTRAL. */
    @Test
    public void testDecideEvaluationException() {
        evaluator.setException(new EvaluationException("forced"));
        evaluator.start();
        filter.start();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator throws EvaluationException, reply must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }
}
