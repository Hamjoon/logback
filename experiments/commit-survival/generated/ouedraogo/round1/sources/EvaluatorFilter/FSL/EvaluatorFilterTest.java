package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /** Simple concrete EventEvaluator used in the tests. */
    private static class SimpleStringEvaluator extends ContextAwareBase implements EventEvaluator<String> {
        private boolean started = false;
        private boolean result = false;
        private boolean shouldThrow = false;
        private String name = "simple";

        /** configure the boolean result that evaluate() will return */
        void setResult(boolean result) {
            this.result = result;
        }

        /** configure whether evaluate() should throw EvaluationException */
        void setShouldThrow(boolean shouldThrow) {
            this.shouldThrow = shouldThrow;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (shouldThrow) {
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
    }

    @Test
    public void testStartWithoutEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        // no evaluator set
        filter.start();
        assertFalse("Filter must not be started when evaluator is missing", filter.isStarted());
    }

    @Test
    public void testStartWithEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.start(); // evaluator must be started for decide() later
        filter.setEvaluator(evaluator);
        filter.start();
        assertTrue("Filter should be started when evaluator is present", filter.isStarted());
        assertSame("getEvaluator() must return the evaluator that was set", evaluator, filter.getEvaluator());
    }

    @Test
    public void testDecideWhenFilterNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(true);
        evaluator.start();
        filter.setEvaluator(evaluator);
        // deliberately do NOT start the filter
        FilterReply reply = filter.decide("any event");
        assertEquals("When filter is not started, decide() must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideWhenEvaluatorNotStarted() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator(); // evaluator not started
        evaluator.setResult(true);
        filter.setEvaluator(evaluator);
        filter.start(); // filter starts because evaluator is non‑null
        assertTrue("Filter should be started", filter.isStarted());
        assertFalse("Evaluator is not started", evaluator.isStarted());

        FilterReply reply = filter.decide("any event");
        assertEquals("When evaluator is not started, decide() must return NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideMatchTrue() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(true);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator returns true, onMatch should be returned", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideMatchFalse() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(false);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator returns false, onMismatch should be returned", FilterReply.DENY, reply);
    }

    @Test
    public void testDecideEvaluationException() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setShouldThrow(true);
        evaluator.start();

        filter.setEvaluator(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator throws EvaluationException, decide() must return NEUTRAL", FilterReply.NEUTRAL, reply);
        // The error is logged via addError(), but we cannot inspect the StatusManager here; the contract is satisfied by the return value.
    }
}
