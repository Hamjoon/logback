package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JaninoEventEvaluatorBaseTest {

    /**
     * Minimal concrete subclass of the abstract {@link JaninoEventEvaluatorBase}
     * used for testing.  The evaluator does not need any parameters – the
     * expressions used in the tests are constant boolean literals or simple
     * Java expressions that do not depend on an event object.
     */
    private static class SimpleEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            // The expression that the ScriptEvaluator will compile is exactly
            // the one supplied via {@link #setExpression(String)}.
            return getExpression();
        }

        @Override
        protected String[] getParameterNames() {
            // No parameters are required for the constant expressions used
            // in the test suite.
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

    /** A dummy {@link Context} implementation created via a dynamic proxy. */
    private static Context dummyContext() {
        InvocationHandler handler = (proxy, method, args) -> {
            // All methods of Context return null / default values.
            Class<?> returnType = method.getReturnType();
            if (returnType.isPrimitive()) {
                if (returnType == boolean.class) return false;
                if (returnType == char.class)    return '\0';
                if (returnType == byte.class)    return (byte) 0;
                if (returnType == short.class)   return (short) 0;
                if (returnType == int.class)     return 0;
                if (returnType == long.class)    return 0L;
                if (returnType == float.class)   return 0f;
                if (returnType == double.class)  return 0d;
            }
            return null;
        };
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class},
                handler);
    }

    private SimpleEvaluator evaluator;

    @Before
    public void setUp() {
        evaluator = new SimpleEvaluator();
        evaluator.setContext(dummyContext());   // satisfies the assert in start()
    }

    /* --------------------------------------------------------------------- */
    /*  Public API extraction (for reference)                               */
    /* --------------------------------------------------------------------- */
    // public void start()
    // public boolean evaluate(E event) throws EvaluationException
    // public String getExpression()
    // public void setExpression(String expression)
    // public void addMatcher(Matcher matcher)
    // public List<Matcher> getMatcherList()
    // (inherited) public boolean isStarted()
    // (inherited) public void stop()
    // (inherited) public String getName()
    // (inherited) public void setName(String name)

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartAndEvaluateTrueExpression() throws Exception {
        evaluator.setExpression("true");
        evaluator.start();                     // compiles the expression
        assertTrue("Evaluator should be started", evaluator.isStarted());

        boolean result = evaluator.evaluate(new Object());
        assertTrue("Expression \"true\" must evaluate to true", result);
    }

    @Test
    public void testStartAndEvaluateFalseExpression() throws Exception {
        evaluator.setExpression("false");
        evaluator.start();

        boolean result = evaluator.evaluate(new Object());
        assertFalse("Expression \"false\" must evaluate to false", result);
    }

    @Test(expected = IllegalStateException.class)
    public void testEvaluateWhenNotStartedThrowsIllegalStateException() throws Exception {
        evaluator.setExpression("true");
        // deliberately NOT calling start()
        evaluator.evaluate(new Object());       // should throw IllegalStateException
    }

    @Test
    public void testGetAndSetExpression() {
        String expr = "true";
        evaluator.setExpression(expr);
        assertEquals("Getter must return the value set by the setter", expr, evaluator.getExpression());
    }

    /* --------------------------------------------------------------------- */
    /*  Matcher handling tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddMatcherAndRetrieveList() {
        Matcher matcher = new Matcher();
        matcher.setRegex(".*");   // simple regex that matches everything
        matcher.start();

        evaluator.addMatcher(matcher);
        assertEquals("Matcher list size must be 1 after adding a matcher",
                1, evaluator.getMatcherList().size());
        assertSame("The stored matcher must be the same instance that was added",
                matcher, evaluator.getMatcherList().get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    /**
     * The expression deliberately triggers a {@link NullPointerException}
     * during evaluation.  The evaluator should wrap it in an {@link EvaluationException},
     * increment its internal error counter and, after reaching the
     * {@code ERROR_THRESHOLD}, stop itself.
     */
    @Test
    public void testErrorThresholdStopsEvaluator() {
        // This expression dereferences a null reference at runtime.
        evaluator.setExpression("((java.lang.Integer) null).intValue() == 0");
        evaluator.start();

        // The evaluator is expected to throw EvaluationException on each call.
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                evaluator.evaluate(new Object());
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException e) {
                // expected – continue looping
            }
        }

        // After reaching the threshold the evaluator must be stopped.
        assertFalse("Evaluator must be stopped after error threshold is reached",
                evaluator.isStarted());
    }

    /**
     * Verify that a null expression does not cause a NullPointerException
     * inside {@code start()} – the script evaluator will receive a null
     * string which should lead to a start‑time error recorded via
     * {@code addError}.  The evaluator must remain in the stopped state.
     */
    @Test
    public void testStartWithNullExpressionKeepsEvaluatorStopped() {
        evaluator.setExpression(null);
        evaluator.start();

        // The evaluator should not be started because the script cannot be compiled.
        assertFalse("Evaluator must remain stopped when expression is null", evaluator.isStarted());
    }
}
