package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EvaluatorFilterTest {

    /** --------------------------------------------------------------------
     *  Helper concrete implementation of EventEvaluator<String>
     *  --------------------------------------------------------------------
     */
    private static class SimpleEvaluator extends ContextAwareBase implements EventEvaluator<String> {

        private boolean started = false;
        private boolean returnValue = true;
        private boolean throwEvaluationException = false;
        private boolean throwRuntimeException = false;
        private String name = "simple";

        public SimpleEvaluator() {}

        public SimpleEvaluator(boolean returnValue) {
            this.returnValue = returnValue;
        }

        public void setReturnValue(boolean returnValue) {
            this.returnValue = returnValue;
        }

        public void setThrowEvaluationException(boolean flag) {
            this.throwEvaluationException = flag;
        }

        public void setThrowRuntimeException(boolean flag) {
            this.throwRuntimeException = flag;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (throwEvaluationException) {
                throw new EvaluationException("forced EvaluationException");
            }
            if (throwRuntimeException) {
                throw new NullPointerException("forced NPE");
            }
            return returnValue;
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

    /** --------------------------------------------------------------------
     *  1. List of public methods in EvaluatorFilter<E>
     *  --------------------------------------------------------------------
     *
     *  - void start()
     *  - EventEvaluator<E> getEvaluator()
     *  - void setEvaluator(EventEvaluator<E> evaluator)
     *  - FilterReply decide(E event)
     *
     *  (Inherited public methods from AbstractMatcherFilter and Filter are not
     *   listed here because the task focuses on methods declared in
     *   EvaluatorFilter itself.)
     */

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testStartWithoutEvaluatorShouldNotStartFilter() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        // No evaluator set
        filter.start();
        assertFalse("Filter should not be started when evaluator is null", filter.isStarted());
    }

    @Test
    public void testStartWithEvaluatorShouldStartFilter() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.start();                     // evaluator must be started
        filter.setEvaluator(evaluator);
        filter.start();
        assertTrue("Filter should be started when evaluator is present and started", filter.isStarted());
    }

    @Test
    public void testDecideWhenFilterNotStartedReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        // filter.start() is NOT called -> not started
        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideWhenEvaluatorNotStartedReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        // evaluator.start() NOT called -> not started
        filter.setEvaluator(evaluator);
        filter.start(); // filter itself is started
        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideEvaluatorReturnsTrueUsesOnMatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideEvaluatorReturnsFalseUsesOnMismatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(false);
        evaluator.start();
        filter.setEvaluator(evaluator);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.DENY, reply);
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testDecideWhenEvaluatorThrowsEvaluationExceptionReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        evaluator.setThrowEvaluationException(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals("When EvaluationException occurs, filter must return NEUTRAL",
                     FilterReply.NEUTRAL, reply);
    }

    @Test(expected = NullPointerException.class)
    public void testDecideWhenEvaluatorThrowsRuntimeExceptionPropagates() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        evaluator.setThrowRuntimeException(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        filter.start();

        // The NullPointerException should bubble out of decide()
        filter.decide("event");
    }

    @Test
    public void testGetAndSetEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator();
        filter.setEvaluator(evaluator);
        assertSame("getEvaluator should return the instance set via setEvaluator",
                   evaluator, filter.getEvaluator());
    }

    /** --------------------------------------------------------------------
     *  4. Combined scenario: changing onMatch/onMismatch after start
     *  --------------------------------------------------------------------
     */

    @Test
    public void testChangingOnMatchAfterStartAffectsFutureDecisions() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.DENY); // initial setting
        filter.start();

        // First decision should be DENY because onMatch is DENY
        assertEquals(FilterReply.DENY, filter.decide("event"));

        // Change onMatch to ACCEPT and ensure next decision respects the change
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.decide("event"));
    }

    /** --------------------------------------------------------------------
     *  5. Verify that the filter returns NEUTRAL when both onMatch and
     *     onMismatch are left at their default values.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testDefaultRepliesAreNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleEvaluator evaluator = new SimpleEvaluator(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        filter.start();

        // Both onMatch and onMismatch are NEUTRAL by default
        assertEquals(FilterReply.NEUTRAL, filter.decide("event"));
    }
}
