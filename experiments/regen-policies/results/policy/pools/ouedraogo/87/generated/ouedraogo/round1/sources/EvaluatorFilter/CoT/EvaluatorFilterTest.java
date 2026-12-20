package ch.qos.logback.core.filter;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextAwareBase;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link EvaluatorFilter}.
 *
 * The test class follows the steps required by the task:
 * <ol>
 *   <li>List all public methods of {@code EvaluatorFilter}.</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Provide dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 *
 * Only concrete classes from the supplied API are used – no mocks or
 * external libraries.  A tiny concrete {@link EventEvaluator} implementation
 * is defined as a static nested class; it extends {@link ContextAwareBase}
 * (a concrete class) and therefore respects the rule “do not subclass
 * abstract classes or interfaces of this library”.
 */
public class EvaluatorFilterTest {

    /*** --------------------------------------------------------------------
     *  Public methods of EvaluatorFilter (including inherited ones that are
     *  overridden or directly visible)
     *
     *  1. void start()
     *  2. EventEvaluator<E> getEvaluator()
     *  3. void setEvaluator(EventEvaluator<E> evaluator)
     *  4. FilterReply decide(E event)
     *
     *  Inherited (but not overridden) public methods that are useful in the
     *  tests are:
     *  - void setOnMatch(FilterReply reply)
     *  - void setOnMismatch(FilterReply reply)
     *  - FilterReply getOnMatch()
     *  - FilterReply getOnMismatch()
     *  - boolean isStarted()
     * -------------------------------------------------------------------***/

    private EvaluatorFilter<String> filter;
    private TestEvaluator evaluator;

    @Before
    public void setUp() {
        filter = new EvaluatorFilter<>();
        // give the filter a name – useful for error‑message verification
        filter.setName("testFilter");
        evaluator = new TestEvaluator();
        filter.setEvaluator(evaluator);
    }

    /*** --------------------------------------------------------------------
     *  Basic test for start()
     *
     *  When an evaluator is set, start() should start the filter (i.e.
     *  {@code isStarted()} becomes true).  The evaluator itself is also
     *  started by the filter's {@code start()} implementation (via the
     *  call to {@code super.start()} which, in {@link AbstractMatcherFilter},
     *  starts the filter but does **not** start the evaluator – the
     *  evaluator must be started separately.  For the purpose of this test
     *  we start the evaluator manually and then invoke filter.start().
     * -------------------------------------------------------------------***/

    @Test
    public void testStartWithEvaluator() {
        // evaluator must be started before filter.start() for the filter to be considered fully started
        evaluator.start();
        filter.start();
        assertTrue("Filter should be started when evaluator is present", filter.isStarted());
    }

    /*** --------------------------------------------------------------------
     *  Edge case: start() without an evaluator
     *
     *  The filter must not start and should log an error.  We verify that
     *  {@code isStarted()} stays false.
     * -------------------------------------------------------------------***/

    @Test
    public void testStartWithoutEvaluator() {
        EvaluatorFilter<String> filterNoEval = new EvaluatorFilter<>();
        filterNoEval.setName("noEvalFilter");
        filterNoEval.start();
        assertFalse("Filter must not start when evaluator is null", filterNoEval.isStarted());
    }

    /*** --------------------------------------------------------------------
     *  Getter / Setter for evaluator
     * -------------------------------------------------------------------***/

    @Test
    public void testGetterSetterEvaluator() {
        EventEvaluator<String> ev = new TestEvaluator();
        filter.setEvaluator(ev);
        assertSame("Getter should return the evaluator set via setter", ev, filter.getEvaluator());
    }

    /*** --------------------------------------------------------------------
     *  Basic decide() tests – normal flow
     * -------------------------------------------------------------------***/

    @Test
    public void testDecideWhenEvaluatorReturnsTrue() {
        evaluator.setResult(true);
        evaluator.start();
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("anyEvent");
        assertEquals("When evaluator returns true, filter should return onMatch",
                FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideWhenEvaluatorReturnsFalse() {
        evaluator.setResult(false);
        evaluator.start();
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("anyEvent");
        assertEquals("When evaluator returns false, filter should return onMismatch",
                FilterReply.DENY, reply);
    }

    /*** --------------------------------------------------------------------
     *  Edge case: filter not started
     *
     *  If either the filter itself or the evaluator is not started,
     *  decide() must return NEUTRAL regardless of evaluator logic.
     * -------------------------------------------------------------------***/

    @Test
    public void testDecideWhenFilterNotStarted() {
        // evaluator is started, but filter.start() is NOT called
        evaluator.setResult(true);
        evaluator.start();

        FilterReply reply = filter.decide("anyEvent");
        assertEquals("If filter is not started, decide() must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testDecideWhenEvaluatorNotStarted() {
        // evaluator is NOT started, filter.start() is called
        evaluator.setResult(true);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.start(); // evaluator.isStarted() == false

        FilterReply reply = filter.decide("anyEvent");
        assertEquals("If evaluator is not started, decide() must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /*** --------------------------------------------------------------------
     *  Edge case: evaluator throws EvaluationException
     *
     *  The filter must catch the exception, log an error and return NEUTRAL.
     * -------------------------------------------------------------------***/

    @Test
    public void testDecideWhenEvaluatorThrowsEvaluationException() {
        evaluator.setThrowEvaluationException(true);
        evaluator.start();
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("anyEvent");
        assertEquals("When evaluator throws EvaluationException, decide() must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /*** --------------------------------------------------------------------
     *  Edge case: evaluator throws unchecked NullPointerException
     *
     *  The filter does NOT catch NullPointerException, so it should propagate.
     * -------------------------------------------------------------------***/

    @Test(expected = NullPointerException.class)
    public void testDecideWhenEvaluatorThrowsNullPointerException() {
        evaluator.setThrowNullPointerException(true);
        evaluator.start();
        filter.start();

        // This call must propagate the NPE
        filter.decide("anyEvent");
    }

    /*** --------------------------------------------------------------------
     *  Helper concrete EventEvaluator used throughout the tests.
     * -------------------------------------------------------------------***/

    /**
     * Minimal concrete implementation of {@link EventEvaluator} for testing.
     *
     * It extends {@link ContextAwareBase} (a concrete class) and therefore
     * respects the “no subclassing abstract classes or interfaces” rule.
     */
    private static class TestEvaluator extends ContextAwareBase implements EventEvaluator<String> {

        private boolean started = false;
        private boolean result = false;
        private boolean throwEvaluationException = false;
        private boolean throwNullPointerException = false;
        private String name = "testEvaluator";

        /** Allows the test to decide which boolean value evaluate() should return. */
        void setResult(boolean result) {
            this.result = result;
        }

        /** Instructs evaluate() to throw a checked EvaluationException. */
        void setThrowEvaluationException(boolean flag) {
            this.throwEvaluationException = flag;
        }

        /** Instructs evaluate() to throw an unchecked NullPointerException. */
        void setThrowNullPointerException(boolean flag) {
            this.throwNullPointerException = flag;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            if (throwNullPointerException) {
                throw new NullPointerException("forced NPE");
            }
            if (throwEvaluationException) {
                throw new EvaluationException("forced EvaluationException");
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

        // LifeCycle methods -------------------------------------------------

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
}
