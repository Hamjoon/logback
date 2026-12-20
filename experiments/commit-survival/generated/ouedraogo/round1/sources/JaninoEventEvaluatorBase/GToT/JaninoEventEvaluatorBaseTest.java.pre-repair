package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JaninoEventEvaluatorBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public accessor methods (get/set expression, matcher handling)</li>
 *   <li>Lifecycle methods (start, stop, isStarted)</li>
 *   <li>Normal evaluation path (true / false results)</li>
 *   <li>Illegal state (evaluate before start)</li>
 *   <li>Exception handling inside the script and the error‑threshold logic</li>
 * </ul>
 */
public class JaninoEventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     * The generic type is {@code String} – the event that will be fed to the
     * Janino script.
     */
    private static class StringJaninoEvaluator extends JaninoEventEvaluatorBase<String> {

        private final String expressionToCompile;

        StringJaninoEvaluator(String expression) {
            this.expressionToCompile = expression;
        }

        @Override
        protected String getDecoratedExpression() {
            // In the real Logback code the expression is wrapped with imports, etc.
            // For the purpose of the test we simply return the raw expression.
            return expressionToCompile;
        }

        @Override
        protected String[] getParameterNames() {
            return new String[] { "event" };
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[] { String.class };
        }

        @Override
        protected Object[] getParameterValues(String event) {
            return new Object[] { event };
        }
    }

    private StringJaninoEvaluator evaluator;

    @Before
    public void setUp() {
        // a default, valid expression – will be overwritten in each test as needed
        evaluator = new StringJaninoEvaluator("event != null");
    }

    /* --------------------------------------------------------------
     *  Accessor tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetAndGetExpression() {
        String expr = "event.length() > 2";
        evaluator.setExpression(expr);
        assertEquals(expr, evaluator.getExpression());
    }

    @Test
    public void testAddMatcherAndGetMatcherList() {
        Matcher m = new Matcher();
        evaluator.addMatcher(m);
        List<Matcher> list = evaluator.getMatcherList();
        assertEquals(1, list.size());
        assertSame(m, list.get(0));
    }

    /* --------------------------------------------------------------
     *  Lifecycle tests
     * -------------------------------------------------------------- */

    @Test
    public void testStartSuccess() {
        evaluator.setExpression("event.length() > 0");
        evaluator.start();
        assertTrue("Evaluator should be started", evaluator.isStarted());
    }

    @Test
    public void testStartWithInvalidExpressionDoesNotStart() {
        // an expression that Janino cannot compile
        evaluator = new StringJaninoEvaluator("this is not valid java");
        evaluator.start();
        assertFalse("Evaluator must stay stopped when compilation fails", evaluator.isStarted());
    }

    /* --------------------------------------------------------------
     *  Normal evaluation tests
     * -------------------------------------------------------------- */

    @Test
    public void testEvaluateTrue() throws EvaluationException {
        evaluator = new StringJaninoEvaluator("event.length() > 3");
        evaluator.start();
        assertTrue(evaluator.evaluate("abcd"));
    }

    @Test
    public void testEvaluateFalse() throws EvaluationException {
        evaluator = new StringJaninoEvaluator("event.length() > 10");
        evaluator.start();
        assertFalse(evaluator.evaluate("short"));
    }

    /* --------------------------------------------------------------
     *  Illegal state test
     * -------------------------------------------------------------- */

    @Test
    public void testEvaluateWhenNotStartedThrowsIllegalStateException() {
        try {
            evaluator.evaluate("anything");
            fail("Expected IllegalStateException because evaluator is not started");
        } catch (IllegalStateException ise) {
            // expected
        } catch (EvaluationException e) {
            fail("Unexpected EvaluationException: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  Exception handling & error‑threshold tests
     * -------------------------------------------------------------- */

    @Test
    public void testEvaluationExceptionIncrementsErrorCountAndStopsAfterThreshold() {
        // This expression will throw StringIndexOutOfBoundsException for any input
        evaluator = new StringJaninoEvaluator("event.charAt(-1) == 'x'");
        evaluator.start();
        assertTrue(evaluator.isStarted());

        // invoke evaluate ERROR_THRESHOLD times – the evaluator must stop after the last call
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate("any");
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException ee) {
                // expected – ignore
            }
        }

        // after reaching the threshold the evaluator must be stopped
        assertFalse("Evaluator should be stopped after exceeding error threshold", evaluator.isStarted());
    }

    @Test
    public void testErrorCountDoesNotStopBeforeThreshold() {
        evaluator = new StringJaninoEvaluator("event.charAt(-1) == 'x'");
        evaluator.start();

        // invoke evaluate one less than the threshold
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD - 1; i++) {
            try {
                evaluator.evaluate("any");
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException ee) {
                // expected
            }
        }

        // evaluator must still be started
        assertTrue("Evaluator should still be started before reaching error threshold", evaluator.isStarted());
    }
}
