package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link JaninoEventEvaluatorBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>setter / getter for the expression</li>
 *   <li>successful start (Janino compilation)</li>
 *   <li>evaluation of true / false results</li>
 *   <li>behaviour when the evaluator is not started</li>
 *   <li>error handling and automatic stop after the error threshold</li>
 *   <li>matcher handling (add / retrieve)</li>
 * </ul>
 *
 * A concrete subclass {@link TestStringEvaluator} is defined inside the test
 * file to provide the required abstract method implementations.
 */
public class JaninoEventEvaluatorBaseTest {

    /** Simple concrete evaluator for {@link String} events. */
    private static class TestStringEvaluator extends JaninoEventEvaluatorBase<String> {

        @Override
        protected String getDecoratedExpression() {
            // Use the raw expression supplied via setExpression().
            return getExpression();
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

    private TestStringEvaluator evaluator;
    private Context mockContext;

    @Before
    public void setUp() {
        evaluator = new TestStringEvaluator();
        // JaninoEventEvaluatorBase.start() asserts that a Context is present.
        mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);
        evaluator.setName("testEvaluator");
    }

    @Test
    public void testSetAndGetExpression() {
        String expr = "event.length() > 0";
        evaluator.setExpression(expr);
        assertEquals("Expression getter should return the value set via setter", expr,
                evaluator.getExpression());
    }

    @Test
    public void testStartCompilesExpression() {
        evaluator.setExpression("event.length() > 0");
        evaluator.start();
        assertTrue("Evaluator should be started after successful compilation", evaluator.isStarted());
    }

    @Test
    public void testEvaluateTrue() throws EvaluationException {
        evaluator.setExpression("event.length() > 0");
        evaluator.start();
        assertTrue("Non‑empty string should evaluate to true", evaluator.evaluate("hello"));
    }

    @Test
    public void testEvaluateFalse() throws EvaluationException {
        evaluator.setExpression("event.isEmpty()");
        evaluator.start();
        assertFalse("Empty string should evaluate to false for the expression \"event.isEmpty()\"",
                evaluator.evaluate("not empty"));
    }

    @Test(expected = IllegalStateException.class)
    public void testEvaluateWhenNotStartedThrows() throws EvaluationException {
        // No start() call – should throw IllegalStateException.
        evaluator.evaluate("anything");
    }

    @Test
    public void testErrorHandlingStopsAfterThreshold() {
        // Expression that always throws an exception (division by zero).
        evaluator.setExpression("event.length() / 0 == 0");
        evaluator.start();
        assertTrue(evaluator.isStarted());

        // Perform evaluations until the error threshold (4) is reached.
        for (int i = 1; i <= JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate("test");
                fail("EvaluationException expected on iteration " + i);
            } catch (EvaluationException ee) {
                // Expected – continue.
                if (i < JaninoEventEvaluatorBase.ERROR_THRESHOLD) {
                    assertTrue("Evaluator should still be started after " + i + " errors",
                            evaluator.isStarted());
                } else {
                    // After the threshold the evaluator must be stopped.
                    assertFalse("Evaluator should be stopped after reaching the error threshold",
                            evaluator.isStarted());
                }
            }
        }
    }

    @Test
    public void testAddMatcherAndGetMatcherList() {
        Matcher matcher = new Matcher();
        matcher.setContext(mockContext);
        matcher.setRegex(".*");
        matcher.start();

        evaluator.addMatcher(matcher);
        assertEquals("Matcher list size should be 1 after adding a matcher", 1,
                evaluator.getMatcherList().size());
        assertSame("The matcher retrieved from the list should be the same instance added",
                matcher, evaluator.getMatcherList().get(0));
    }
}
