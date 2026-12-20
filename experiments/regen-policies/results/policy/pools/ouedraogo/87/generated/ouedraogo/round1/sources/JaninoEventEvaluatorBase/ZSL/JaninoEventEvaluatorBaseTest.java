package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.codehaus.janino.ScriptEvaluator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link JaninoEventEvaluatorBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic lifecycle (start / stop)</li>
 *   <li>expression handling (true, false, parameter usage)</li>
 *   <li>error handling and automatic stop after the error threshold</li>
 *   <li>getter / setter for the expression string</li>
 *   <li>matcher list management (add / retrieve)</li>
 * </ul>
 */
public class JaninoEventEvaluatorBaseTest {

    private static final String TRUE_EXPRESSION = "return true;";
    private static final String FALSE_EXPRESSION = "return false;";
    private static final String PARAM_EXPRESSION = "return event.flag;";

    // This expression triggers a NullPointerException at runtime because it tries to unbox a null Boolean.
    private static final String EXCEPTION_EXPRESSION = "return true && ((java.lang.Boolean)null);";

    private TestJaninoEventEvaluator evaluator;
    private Context mockContext;

    @Before
    public void setUp() {
        mockContext = Mockito.mock(Context.class);
        evaluator = new TestJaninoEventEvaluator();
        evaluator.setContext(mockContext);
        evaluator.setName("test-evaluator");
    }

    /**
     * Simple concrete subclass that supplies the abstract contract of JaninoEventEvaluatorBase.
     */
    private static class TestJaninoEventEvaluator extends JaninoEventEvaluatorBase<TestEvent> {

        @Override
        protected String getDecoratedExpression() {
            // In the real implementation the expression may be wrapped, but for the test we simply return it.
            return getExpression();
        }

        @Override
        protected String[] getParameterNames() {
            return new String[] { "event" };
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[] { TestEvent.class };
        }

        @Override
        protected Object[] getParameterValues(TestEvent event) {
            return new Object[] { event };
        }
    }

    /**
     * Minimal event class used as the generic type parameter of the evaluator.
     */
    private static class TestEvent {
        boolean flag;

        TestEvent(boolean flag) {
            this.flag = flag;
        }
    }

    @Test
    public void testExpressionGetterAndSetter() {
        evaluator.setExpression(TRUE_EXPRESSION);
        assertEquals(TRUE_EXPRESSION, evaluator.getExpression());
    }

    @Test
    public void testStartSuccessful() throws Exception {
        evaluator.setExpression(TRUE_EXPRESSION);
        evaluator.start();

        assertTrue("Evaluator should be started", evaluator.isStarted());

        // Verify that the internal ScriptEvaluator was created (reflection is used only for test verification).
        Field seField = JaninoEventEvaluatorBase.class.getDeclaredField("scriptEvaluator");
        seField.setAccessible(true);
        ScriptEvaluator se = (ScriptEvaluator) seField.get(evaluator);
        assertNotNull("ScriptEvaluator must be instantiated", se);
    }

    @Test
    public void testEvaluateTrueExpression() throws Exception {
        evaluator.setExpression(TRUE_EXPRESSION);
        evaluator.start();

        boolean result = evaluator.evaluate(new TestEvent(true));
        assertTrue("Expression 'return true;' must evaluate to true", result);
    }

    @Test
    public void testEvaluateFalseExpression() throws Exception {
        evaluator.setExpression(FALSE_EXPRESSION);
        evaluator.start();

        boolean result = evaluator.evaluate(new TestEvent(false));
        assertFalse("Expression 'return false;' must evaluate to false", result);
    }

    @Test
    public void testEvaluateWithParameter() throws Exception {
        evaluator.setExpression(PARAM_EXPRESSION);
        evaluator.start();

        boolean trueResult = evaluator.evaluate(new TestEvent(true));
        boolean falseResult = evaluator.evaluate(new TestEvent(false));

        assertTrue("When event.flag is true the expression should evaluate to true", trueResult);
        assertFalse("When event.flag is false the expression should evaluate to false", falseResult);
    }

    @Test
    public void testEvaluateWhenEvaluatorNotStarted() {
        evaluator.setExpression(TRUE_EXPRESSION);
        // Do NOT start the evaluator.
        try {
            evaluator.evaluate(new TestEvent(true));
            fail("Expected IllegalStateException because evaluator is not started");
        } catch (IllegalStateException ex) {
            assertThat(ex.getMessage(), containsString("was called in stopped state"));
        } catch (EvaluationException ee) {
            fail("Did not expect EvaluationException here");
        }
    }

    @Test
    public void testErrorHandlingAndAutomaticStopAfterThreshold() throws Exception {
        evaluator.setExpression(EXCEPTION_EXPRESSION);
        evaluator.start();

        // The expression will cause a NPE each time evaluate() is called.
        for (int i = 1; i <= JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate(new TestEvent(true));
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException ee) {
                // Expected – keep looping
            }
        }

        // After reaching the threshold the evaluator must have stopped.
        assertFalse("Evaluator should be stopped after reaching error threshold", evaluator.isStarted());
    }

    @Test
    public void testAddMatcherAndRetrieveList() {
        Matcher m1 = new Matcher();
        Matcher m2 = new Matcher();

        evaluator.addMatcher(m1);
        evaluator.addMatcher(m2);

        assertThat(evaluator.getMatcherList(), contains(m1, m2));
        assertEquals(2, evaluator.getMatcherList().size());
    }
}
