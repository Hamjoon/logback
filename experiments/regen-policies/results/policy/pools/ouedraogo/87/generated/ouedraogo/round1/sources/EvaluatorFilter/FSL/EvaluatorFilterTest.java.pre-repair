package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /** Simple concrete EventEvaluator used for the tests. */
    private static class SimpleEvaluator extends ContextAwareBase implements EventEvaluator<String> {
        private boolean started = false;
        private boolean result = false;
        private boolean throwException = false;
        private EvaluationException exceptionToThrow = null;
        private String name = "simple";

        /** Configure the value that evaluate(...) should return. */
        void setResult(boolean result) {
            this.result = result;
        }

        /** Configure the evaluator to throw the supplied exception when evaluate is called. */
        void setException(EvaluationException e) {
            this.throwException = true;
            this.exceptionToThrow = e;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (throwException) {
                throw exceptionToThrow != null ? exceptionToThrow : new EvaluationException("forced");
            }
            return result;
        }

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

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }
    }

    /** Helper to create a filter that is already started with a given evaluator. */
    private EvaluatorFilter<String> createStartedFilter(SimpleEvaluator evaluator) {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        // use default NEUTRAL replies; tests can change them later
        filter.start();               // starts the filter (and indirectly starts the evaluator via start())
        return filter;
    }

    @Test
    public void startShouldFailWhenEvaluatorIsNull() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.start();
        assertFalse("Filter must not be started when evaluator is null", filter.isStarted());
    }

    @Test
    public void startShouldSucceedWhenEvaluatorIsPresent() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.start(); // evaluator must be started before filter.start() checks isStarted()
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.start();
        assertTrue("Filter should be started when evaluator is set", filter.isStarted());
    }

    @Test
    public void decideReturnsNeutralIfFilterNotStarted() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.start();
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        // filter.start() is NOT called -> not started
        FilterReply reply = filter.decide("any");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decideReturnsNeutralIfEvaluatorNotStarted() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        // evaluator.start() is NOT called -> not started
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.start(); // filter started, but evaluator not started
        FilterReply reply = filter.decide("any");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decideReturnsOnMatchWhenEvaluatorTrue() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(true);
        evaluator.start();

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator returns true, filter should return onMatch", FilterReply.ACCEPT, reply);
    }

    @Test
    public void decideReturnsOnMismatchWhenEvaluatorFalse() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(false);
        evaluator.start();

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator returns false, filter should return onMismatch", FilterReply.DENY, reply);
    }

    @Test
    public void decideReturnsNeutralWhenEvaluatorThrowsEvaluationException() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setException(new EvaluationException("forced"));
        evaluator.start();

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator throws EvaluationException, filter must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void defaultOnMatchAndOnMismatchAreNeutral() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        evaluator.setResult(true);
        evaluator.start();

        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        filter.start();

        // defaults are NEUTRAL (as defined in AbstractMatcherFilter)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // with defaults, even a true evaluation returns NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.decide("event"));
    }

    @Test
    public void setAndGetEvaluatorWorks() {
        SimpleEvaluator evaluator = new SimpleEvaluator();
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        assertSame("Getter must return the same evaluator that was set", evaluator, filter.getEvaluator());
    }
}
