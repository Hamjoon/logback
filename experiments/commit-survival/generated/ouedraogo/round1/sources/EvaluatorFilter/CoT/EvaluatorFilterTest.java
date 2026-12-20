package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Public methods of {@link EvaluatorFilter} (including inherited ones that are
 * overridden or introduced in this class):
 *
 * <ul>
 *   <li>void {@code start()}</li>
 *   <li>{@code EventEvaluator<E>} {@code getEvaluator() }</li>
 *   <li>void {@code setEvaluator(EventEvaluator<E> evaluator)}</li>
 *   <li>{@code FilterReply} {@code decide(E event)}</li>
 * </ul>
 *
 * The test suite below covers the normal behaviour of these methods as well
 * as the edge‑cases described in the class documentation.
 */
public class EvaluatorFilterTest {

    /**
     * Simple concrete implementation of {@link EventEvaluator} used for testing.
     * It allows us to control the return value of {@code evaluate}, whether it
     * throws {@link EvaluationException}, and its life‑cycle state.
     */
    private static class SimpleStringEvaluator extends ContextAwareBase implements EventEvaluator<String> {

        private boolean started = false;
        private boolean result = false;
        private boolean throwEvalException = false;
        private boolean throwNullPointer = false;
        private String name = "simple";

        /** configure the value that {@code evaluate} should return */
        void setResult(boolean result) {
            this.result = result;
        }

        /** configure whether {@code evaluate} should throw {@link EvaluationException} */
        void setThrowEvalException(boolean throwEvalException) {
            this.throwEvalException = throwEvalException;
        }

        /** configure whether {@code evaluate} should throw {@link NullPointerException} */
        void setThrowNullPointer(boolean throwNullPointer) {
            this.throwNullPointer = throwNullPointer;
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
        public boolean evaluate(String event) throws EvaluationException {
            if (throwEvalException) {
                throw new EvaluationException("forced evaluation exception");
            }
            if (throwNullPointer) {
                throw new NullPointerException("forced NPE");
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
    }

    /** Helper to create a fresh filter with a fresh evaluator */
    private EvaluatorFilter<String> createFilter(SimpleStringEvaluator evaluator) {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        filter.setEvaluator(evaluator);
        // default onMatch / onMismatch are NEUTRAL (inherited from AbstractMatcherFilter)
        return filter;
    }

    // -------------------------------------------------------------------------
    // Basic start() behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithEvaluator() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        EvaluatorFilter<String> filter = createFilter(evaluator);

        // both filter and evaluator are not started yet
        assertFalse(filter.isStarted());
        assertFalse(evaluator.isStarted());

        // start the evaluator first (as required by the filter)
        evaluator.start();

        // now start the filter
        filter.start();

        assertTrue("Filter should be started when evaluator is present", filter.isStarted());
    }

    @Test
    public void testStartWithoutEvaluator() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();

        // No evaluator is set
        filter.start();

        assertFalse("Filter must remain NOT started when evaluator is null", filter.isStarted());
    }

    // -------------------------------------------------------------------------
    // decide() when filter or evaluator is not started
    // -------------------------------------------------------------------------

    @Test
    public void testDecideWhenFilterNotStartedReturnsNeutral() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.start(); // evaluator is started
        EvaluatorFilter<String> filter = createFilter(evaluator);
        // filter.start() is NOT called -> filter not started

        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideWhenEvaluatorNotStartedReturnsNeutral() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        // evaluator NOT started
        EvaluatorFilter<String> filter = createFilter(evaluator);
        filter.start(); // filter is started (evaluator is null‑started, but filter checks both)

        // Since evaluator.isStarted() == false, we expect NEUTRAL
        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    // -------------------------------------------------------------------------
    // Normal evaluation paths (true / false)
    // -------------------------------------------------------------------------

    @Test
    public void testDecideWhenEvaluatorReturnsTrueUsesOnMatch() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(true);
        evaluator.start();

        EvaluatorFilter<String> filter = createFilter(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideWhenEvaluatorReturnsFalseUsesOnMismatch() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(false);
        evaluator.start();

        EvaluatorFilter<String> filter = createFilter(evaluator);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.DENY, reply);
    }

    // -------------------------------------------------------------------------
    // EvaluationException handling
    // -------------------------------------------------------------------------

    @Test
    public void testDecideWhenEvaluatorThrowsEvaluationExceptionReturnsNeutral() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setThrowEvalException(true);
        evaluator.start();

        EvaluatorFilter<String> filter = createFilter(evaluator);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    // -------------------------------------------------------------------------
    // NullPointerException propagation (not caught by filter)
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testDecideWhenEvaluatorThrowsNullPointerExceptionPropagates() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setThrowNullPointer(true);
        evaluator.start();

        EvaluatorFilter<String> filter = createFilter(evaluator);
        filter.start();

        // This call should throw NullPointerException
        filter.decide("event");
    }

    // -------------------------------------------------------------------------
    // Getter / Setter sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testGetterSetterEvaluator() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        assertNull("Evaluator should be null initially", filter.getEvaluator());

        filter.setEvaluator(evaluator);
        assertSame("Getter should return the same instance set via setter", evaluator, filter.getEvaluator());
    }

    @Test
    public void testOnMatchOnMismatchDefaultIsNeutral() {
        SimpleStringEvaluator evaluator = new SimpleStringEvaluator();
        evaluator.setResult(true);
        evaluator.start();

        EvaluatorFilter<String> filter = createFilter(evaluator);
        filter.start();

        // defaults are NEUTRAL (as per AbstractMatcherFilter javadoc)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Since evaluator returns true, we expect NEUTRAL (default onMatch)
        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }
}
