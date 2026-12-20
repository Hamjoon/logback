package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /**
     * Simple concrete {@link EventEvaluator} used in the tests.
     * It can be configured to return a fixed boolean result,
     * to throw an {@link EvaluationException}, and its lifecycle
     * can be started/stopped independently.
     */
    private static class DummyEvaluator extends ContextAwareBase implements EventEvaluator<String> {

        private boolean started = false;
        private boolean result;
        private boolean shouldThrow = false;
        private String name;

        DummyEvaluator(boolean result) {
            this.result = result;
        }

        void setThrow(boolean shouldThrow) {
            this.shouldThrow = shouldThrow;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (shouldThrow) {
                throw new EvaluationException("forced exception");
            }
            return result;
        }

        // ----- LifeCycle ----------------------------------------------------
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

        // ----- EventEvaluator contract ---------------------------------------
        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testSetAndGetEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator eval = new DummyEvaluator(true);
        filter.setEvaluator(eval);
        assertSame("Getter should return the evaluator that was set", eval, filter.getEvaluator());
    }

    @Test
    public void testStartWithoutEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.start();
        assertFalse("Filter must not be started when evaluator is null", filter.isStarted());
    }

    @Test
    public void testStartWithEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator eval = new DummyEvaluator(true);
        filter.setEvaluator(eval);
        filter.start();
        assertTrue("Filter should be started when a non‑null evaluator is supplied", filter.isStarted());
    }

    @Test
    public void decideReturnsNeutralWhenFilterNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator eval = new DummyEvaluator(true);
        eval.start();                 // evaluator is started
        filter.setEvaluator(eval);     // but filter itself is NOT started
        assertEquals("When the filter is not started, decide must return NEUTRAL",
                FilterReply.NEUTRAL, filter.decide("any event"));
    }

    @Test
    public void decideReturnsNeutralWhenEvaluatorNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator eval = new DummyEvaluator(true);
        // evaluator is NOT started
        filter.setEvaluator(eval);
        filter.start();                // filter is started
        assertEquals("When the evaluator is not started, decide must return NEUTRAL",
                FilterReply.NEUTRAL, filter.decide("any event"));
    }

    @Test
    public void decideReturnsOnMatchWhenEvaluatorEvaluatesTrue() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator eval = new DummyEvaluator(true);
        eval.start();

        filter.setEvaluator(eval);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        assertEquals("When evaluator returns true, filter must return the onMatch reply",
                FilterReply.ACCEPT, filter.decide("some event"));
    }

    @Test
    public void decideReturnsOnMismatchWhenEvaluatorEvaluatesFalse() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator eval = new DummyEvaluator(false);
        eval.start();

        filter.setEvaluator(eval);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        assertEquals("When evaluator returns false, filter must return the onMismatch reply",
                FilterReply.DENY, filter.decide("some event"));
    }

    @Test
    public void decideReturnsNeutralWhenEvaluatorThrowsException() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator eval = new DummyEvaluator(true);
        eval.setThrow(true);          // force an EvaluationException
        eval.start();

        filter.setEvaluator(eval);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        assertEquals("When evaluator throws EvaluationException, filter must return NEUTRAL",
                FilterReply.NEUTRAL, filter.decide("event causing exception"));
    }
}
