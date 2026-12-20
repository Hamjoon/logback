package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EvaluatorFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (signatures are listed in the comment block).</li>
 *   <li>Normal behaviour (happy path) of {@code decide(...)}.</li>
 *   <li>Edge‑cases: filter not started, evaluator not started, null evaluator, and
 *       {@link EvaluationException} thrown by the evaluator.</li>
 *   <li>Verification that the {@code onMatch} / {@code onMismatch} replies are honoured.</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete {@link EventEvaluator}
 * implementation is provided inside the test class.
 */
public class EvaluatorFilterTest {

    /** Simple concrete {@link EventEvaluator} used for the tests. */
    private static class SimpleEvaluator implements EventEvaluator<String> {
        private boolean started = false;
        private boolean result = false;          // value returned by evaluate()
        private boolean throwException = false; // whether evaluate() should throw
        private String name = "simple";

        /** configure the boolean result that evaluate() will return */
        void setResult(boolean result) {
            this.result = result;
        }

        /** configure whether evaluate() should throw an {@link EvaluationException} */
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
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op – not needed for these tests
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op – not needed for these tests
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }
    }

    // -----------------------------------------------------------------------
    //  Public methods of EvaluatorFilter (extracted for reference)
    // -----------------------------------------------------------------------
    //  public void start()
    //  public EventEvaluator<E> getEvaluator()
    //  public void setEvaluator(EventEvaluator<E> evaluator)
    //  public FilterReply decide(E event)
    // -----------------------------------------------------------------------

    private EvaluatorFilter<String> filter;
    private SimpleEvaluator evaluator;

    @Before
    public void setUp() {
        filter = new EvaluatorFilter<>();
        evaluator = new SimpleEvaluator();
    }

    /** Helper that starts both evaluator and filter (when appropriate). */
    private void startFilterWithEvaluator() {
        evaluator.start();               // evaluator must be started explicitly
        filter.setEvaluator(evaluator);   // plug it into the filter
        filter.start();                  // now start the filter itself
    }

    // -----------------------------------------------------------------------
    //  1. Basic start() behaviour
    // -----------------------------------------------------------------------
    @Test
    public void start_withoutEvaluator_doesNotStartFilter() {
        filter.start();                       // evaluator is still null
        assertFalse("Filter should NOT be started when evaluator is null",
                filter.isStarted());
    }

    @Test
    public void start_withEvaluator_startsFilter() {
        filter.setEvaluator(evaluator);
        filter.start();                       // evaluator is present, filter should start
        assertTrue("Filter should be started when evaluator is set", filter.isStarted());
    }

    // -----------------------------------------------------------------------
    //  2. Getter / Setter for evaluator
    // -----------------------------------------------------------------------
    @Test
    public void setAndGetEvaluator_workCorrectly() {
        filter.setEvaluator(evaluator);
        assertSame("Getter should return the same instance that was set",
                evaluator, filter.getEvaluator());
    }

    // -----------------------------------------------------------------------
    //  3. decide(...) normal flow
    // -----------------------------------------------------------------------
    @Test
    public void decide_whenFilterNotStarted_returnsNeutral() {
        // evaluator is started but filter is NOT started
        evaluator.start();
        filter.setEvaluator(evaluator);
        // deliberately DO NOT call filter.start()
        FilterReply reply = filter.decide("any event");
        assertEquals("When filter is not started, decide must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_whenEvaluatorNotStarted_returnsNeutral() {
        // filter is started, evaluator is NOT started
        filter.setEvaluator(evaluator);
        filter.start();               // filter becomes started
        // evaluator remains stopped
        FilterReply reply = filter.decide("any event");
        assertEquals("When evaluator is not started, decide must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_whenEvaluatorReturnsTrue_usesOnMatch() {
        evaluator.setResult(true);
        startFilterWithEvaluator();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY); // value irrelevant for this test

        FilterReply reply = filter.decide("event");
        assertEquals("evaluate==true should yield onMatch reply",
                FilterReply.ACCEPT, reply);
    }

    @Test
    public void decide_whenEvaluatorReturnsFalse_usesOnMismatch() {
        evaluator.setResult(false);
        startFilterWithEvaluator();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        FilterReply reply = filter.decide("event");
        assertEquals("evaluate==false should yield onMismatch reply",
                FilterReply.DENY, reply);
    }

    // -----------------------------------------------------------------------
    //  4. Edge cases – EvaluationException handling
    // -----------------------------------------------------------------------
    @Test
    public void decide_whenEvaluatorThrowsEvaluationException_returnsNeutral() {
        evaluator.setThrowException(true);
        startFilterWithEvaluator();

        // onMatch/onMismatch are set to non‑neutral values to ensure they are ignored
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        FilterReply reply = filter.decide("event");
        assertEquals("When evaluator throws, decide must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    // -----------------------------------------------------------------------
    //  5. Verify default onMatch / onMismatch values are NEUTRAL
    // -----------------------------------------------------------------------
    @Test
    public void defaultOnMatchAndOnMismatch_areNeutral() {
        evaluator.setResult(true);
        startFilterWithEvaluator();

        // do NOT change onMatch/onMismatch – they should stay at the default NEUTRAL
        FilterReply reply = filter.decide("event");
        assertEquals("Default onMatch is NEUTRAL, so true evaluation should give NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    // -----------------------------------------------------------------------
    //  6. Full cycle test (start → decide → stop) for completeness
    // -----------------------------------------------------------------------
    @Test
    public void fullLifecycle_happyPath() {
        evaluator.setResult(true);
        startFilterWithEvaluator();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // decide while started
        assertEquals(FilterReply.ACCEPT, filter.decide("event"));

        // stop both components
        filter.stop();
        evaluator.stop();

        assertFalse("Filter should report not started after stop()", filter.isStarted());
        assertFalse("Evaluator should report not started after stop()", evaluator.isStarted());

        // after stop, decide must fall back to NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.decide("event"));
    }
}
