package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class JaninoEventEvaluatorBaseTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete class – supplies the minimal abstract members required */
    /* --------------------------------------------------------------------- */
    private static class SimpleEvaluator extends JaninoEventEvaluatorBase<String> {
        private final String expression;

        SimpleEvaluator(String expression) {
            this.expression = expression;
        }

        @Override
        protected String getDecoratedExpression() {
            // Janino expects a full Java expression; we simply forward the string.
            return expression;
        }

        @Override
        protected String[] getParameterNames() {
            // No parameters for the tests that use this class.
            return new String[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            // No parameters for the tests that use this class.
            return new Class[0];
        }

        @Override
        protected Object[] getParameterValues(String event) {
            // No parameters → empty array.
            return new Object[0];
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Successful start() – a valid Janino expression */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartSuccessful() throws Exception {
        SimpleEvaluator eval = new SimpleEvaluator("true");
        Context ctx = new ContextBase();               // concrete Context implementation
        eval.setContext(ctx);
        eval.setName("trueEvaluator");
        eval.start();

        assertTrue("Evaluator should be started", eval.isStarted());

        // evaluate() must return the boolean value of the expression
        boolean result = eval.evaluate("anyEvent");
        assertTrue("Expression \"true\" must evaluate to true", result);
    }

    /* --------------------------------------------------------------------- */
    /* 2. start() with a syntactically invalid expression – should not start */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartFailureInvalidExpression() {
        // Janino will throw a compilation exception for this nonsense string.
        SimpleEvaluator eval = new SimpleEvaluator("this is not valid java code");
        Context ctx = new ContextBase();
        eval.setContext(ctx);
        eval.setName("badEvaluator");
        eval.start();

        // start() should have caught the exception and left the evaluator stopped.
        assertFalse("Evaluator must not be started after a compilation error", eval.isStarted());

        // evaluate() now must throw IllegalStateException because the evaluator is stopped.
        try {
            eval.evaluate("event");
            fail("Expected IllegalStateException when evaluating a stopped evaluator");
        } catch (IllegalStateException ise) {
            // expected
        } catch (EvaluationException ee) {
            fail("Unexpected EvaluationException: " + ee.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /* 3. evaluate() returns false for a valid expression that evaluates to false */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEvaluateFalseExpression() throws Exception {
        SimpleEvaluator eval = new SimpleEvaluator("false");
        eval.setContext(new ContextBase());
        eval.setName("falseEvaluator");
        eval.start();

        assertTrue(eval.isStarted());
        assertFalse(eval.evaluate("ignored"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. evaluate() exception handling and automatic stop after ERROR_THRESHOLD */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEvaluateExceptionAndAutoStop() throws Exception {
        // The expression will throw a NullPointerException at runtime.
        SimpleEvaluator eval = new SimpleEvaluator("((Boolean) null).booleanValue()");
        eval.setContext(new ContextBase());
        eval.setName("exceptionEvaluator");
        eval.start();

        assertTrue("Evaluator should start even if the expression compiles", eval.isStarted());

        // Call evaluate repeatedly – each call should raise EvaluationException.
        for (int i = 1; i <= JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                eval.evaluate("event");
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException ee) {
                // Expected – the cause should be a NullPointerException.
                assertTrue(ee.getCause() instanceof NullPointerException);
            }
        }

        // After reaching the threshold the evaluator must have stopped.
        assertFalse("Evaluator must be stopped after reaching error threshold", eval.isStarted());

        // Any further call must raise IllegalStateException because it is stopped.
        try {
            eval.evaluate("event");
            fail("Expected IllegalStateException after evaluator has been stopped");
        } catch (IllegalStateException ise) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- */
    /* 5. Matcher handling – addMatcher() and getMatcherList() */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAddAndRetrieveMatcher() {
        SimpleEvaluator eval = new SimpleEvaluator("true");
        eval.setContext(new ContextBase());
        eval.setName("matcherEvaluator");
        eval.start();

        Matcher matcher = new Matcher();
        matcher.setContext(new ContextBase());
        matcher.setRegex(".*");          // matches any string
        matcher.start();

        eval.addMatcher(matcher);
        assertEquals("Matcher list size must be 1 after adding a matcher", 1, eval.getMatcherList().size());
        assertSame("Stored matcher must be the same instance that was added", matcher, eval.getMatcherList().get(0));
    }
}
