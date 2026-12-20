package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.codehaus.janino.ScriptEvaluator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link JaninoEventEvaluatorBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API signatures</li>
 *   <li>Normal operation of each method</li>
 *   <li>Edge‑cases such as calling {@code evaluate} before the evaluator is started</li>
 *   <li>Exception handling inside {@code evaluate} and the error‑threshold logic</li>
 * </ul>
 */
public class JaninoEventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link JaninoEventEvaluatorBase}
     * used for testing.  The evaluator works on {@link Object} events and does not
     * require any parameters for the script.
     */
    private static class ConcreteEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            // a trivial expression that Janino can compile; the real value does not matter
            // because the ScriptEvaluator will be replaced by a Mockito mock in the tests.
            return "true";
        }

        @Override
        protected String[] getParameterNames() {
            return new String[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class[0];
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }
    }

    private ConcreteEvaluator evaluator;
    private Context mockContext;

    @Before
    public void setUp() {
        evaluator = new ConcreteEvaluator();
        mockContext = Mockito.mock(Context.class);
        evaluator.setContext(mockContext);
    }

    /**
     * -----------------------------------------------------------------------
     *  List of public methods (signatures) extracted from JaninoEventEvaluatorBase
     * -----------------------------------------------------------------------
     *
     *   void start()
     *   boolean evaluate(E event) throws EvaluationException
     *   String getExpression()
     *   void setExpression(String expression)
     *   void addMatcher(Matcher matcher)
     *   List<Matcher> getMatcherList()
     *
     * -----------------------------------------------------------------------
     */

    @Test
    public void testSetAndGetExpression() {
        String expr = "level == INFO";
        evaluator.setExpression(expr);
        assertEquals("Expression getter should return the value set via setter", expr, evaluator.getExpression());
    }

    @Test
    public void testAddMatcherAndGetMatcherList() {
        Matcher matcher = new Matcher();
        matcher.setName("testMatcher");
        evaluator.addMatcher(matcher);

        List<Matcher> list = evaluator.getMatcherList();
        assertNotNull("Matcher list must never be null", list);
        assertEquals("Matcher list size should be 1 after adding a matcher", 1, list.size());
        assertSame("The added matcher should be the same instance returned by getMatcherList()", matcher, list.get(0));
    }

    @Test
    public void testStartInitialisesEvaluator() {
        // start should set the evaluator into the started state (isStarted() == true)
        evaluator.start();
        assertTrue("Evaluator must be started after calling start()", evaluator.isStarted());
    }

    @Test
    public void testEvaluateWhenStartedReturnsResult() throws Exception {
        evaluator.start();

        // Replace the real ScriptEvaluator with a Mockito mock that returns true
        ScriptEvaluator mockScript = mock(ScriptEvaluator.class);
        when(mockScript.evaluate(any(Object[].class))).thenReturn(Boolean.TRUE);

        // inject the mock via reflection
        Field scriptField = JaninoEventEvaluatorBase.class.getDeclaredField("scriptEvaluator");
        scriptField.setAccessible(true);
        scriptField.set(evaluator, mockScript);

        boolean result = evaluator.evaluate(new Object());
        assertTrue("evaluate should return true as supplied by the mock ScriptEvaluator", result);

        // verify that the mock was called once
        verify(mockScript, times(1)).evaluate(any(Object[].class));
    }

    @Test(expected = IllegalStateException.class)
    public void testEvaluateWhenNotStartedThrowsIllegalStateException() throws Exception {
        // Do NOT call start()
        evaluator.evaluate(new Object());
    }

    @Test
    public void testEvaluateExceptionHandlingAndErrorThreshold() throws Exception {
        evaluator.start();

        // Mock ScriptEvaluator to always throw a RuntimeException
        ScriptEvaluator mockScript = mock(ScriptEvaluator.class);
        when(mockScript.evaluate(any(Object[].class))).thenThrow(new RuntimeException("script failure"));

        // inject the mock
        Field scriptField = JaninoEventEvaluatorBase.class.getDeclaredField("scriptEvaluator");
        scriptField.setAccessible(true);
        scriptField.set(evaluator, mockScript);

        // Call evaluate 4 times – the 4th call should cause the evaluator to stop
        for (int i = 1; i <= JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate(new Object());
                fail("EvaluationException expected on call " + i);
            } catch (EvaluationException ee) {
                // expected – continue
            }
        }

        // After reaching the threshold the evaluator must be stopped
        assertFalse("Evaluator should be stopped after reaching the error threshold", evaluator.isStarted());

        // Subsequent calls should now throw IllegalStateException (stopped state)
        try {
            evaluator.evaluate(new Object());
            fail("IllegalStateException expected after evaluator has been stopped");
        } catch (IllegalStateException ise) {
            // expected
        }
    }
}
