package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import ch.qos.logback.core.boolex.Matcher;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class JaninoEventEvaluatorBaseTest {

    // -----------------------------------------------------------------------
    // Helper concrete class to be able to instantiate the abstract base class
    // -----------------------------------------------------------------------
    private static class StringEvaluator extends JaninoEventEvaluatorBase<String> {

        private final String expression;

        StringEvaluator(String expression) {
            this.expression = expression;
        }

        @Override
        protected String getDecoratedExpression() {
            // Janino requires a complete Java expression; we simply return the raw string.
            return expression;
        }

        @Override
        protected String[] getParameterNames() {
            // No parameters for these simple tests
            return new String[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            // No parameters for these simple tests
            return new Class[0];
        }

        @Override
        protected Object[] getParameterValues(String event) {
            // No parameters for these simple tests
            return new Object[0];
        }
    }

    private Context context;

    @Before
    public void setUp() {
        // Use a real Context implementation provided by Logback
        context = new ContextBase();
    }

    // -----------------------------------------------------------------------
    // 1. Public method signatures extracted
    // -----------------------------------------------------------------------
    // public void start()
    // public boolean evaluate(E event) throws EvaluationException
    // public String getExpression()
    // public void setExpression(String expression)
    // public void addMatcher(Matcher matcher)
    // public List<Matcher> getMatcherList()
    // -----------------------------------------------------------------------

    @Test
    public void testExpressionGetterSetter() {
        StringEvaluator evaluator = new StringEvaluator("true");
        evaluator.setContext(context);
        evaluator.setExpression("some expression");
        assertEquals("some expression", evaluator.getExpression());
    }

    @Test
    public void testStartInitialisesScriptEvaluator() throws Exception {
        StringEvaluator evaluator = new StringEvaluator("true");
        evaluator.setContext(context);
        evaluator.start();

        assertTrue(evaluator.isStarted());

        // Use reflection to verify that the private field scriptEvaluator is not null
        Field scriptEvalField = JaninoEventEvaluatorBase.class.getDeclaredField("scriptEvaluator");
        scriptEvalField.setAccessible(true);
        Object scriptEvaluator = scriptEvalField.get(evaluator);
        assertNotNull("scriptEvaluator should be initialised after start()", scriptEvaluator);
    }

    @Test
    public void testEvaluateTrueExpression() throws Exception {
        StringEvaluator evaluator = new StringEvaluator("true");
        evaluator.setContext(context);
        evaluator.start();

        boolean result = evaluator.evaluate("any event");
        assertTrue("Expression 'true' should evaluate to true", result);
    }

    @Test
    public void testEvaluateFalseExpression() throws Exception {
        StringEvaluator evaluator = new StringEvaluator("false");
        evaluator.setContext(context);
        evaluator.start();

        boolean result = evaluator.evaluate("any event");
        assertFalse("Expression 'false' should evaluate to false", result);
    }

    @Test(expected = IllegalStateException.class)
    public void testEvaluateWhenNotStartedThrows() throws Exception {
        StringEvaluator evaluator = new StringEvaluator("true");
        evaluator.setContext(context);
        // deliberately NOT calling start()
        evaluator.evaluate("event");
    }

    @Test
    public void testEvaluateExceptionHandlingAndErrorThreshold() throws Exception {
        // This expression will throw a NullPointerException at runtime
        StringEvaluator evaluator = new StringEvaluator("((Boolean) null).booleanValue()");
        evaluator.setContext(context);
        evaluator.start();

        int attempts = JaninoEventEvaluatorBase.ERROR_THRESHOLD;
        for (int i = 0; i < attempts; i++) {
            try {
                evaluator.evaluate("event");
                fail("Expected EvaluationException on attempt " + (i + 1));
            } catch (EvaluationException ex) {
                // Expected – continue
            }
        }

        // After reaching the threshold the evaluator must be stopped
        assertFalse("Evaluator should be stopped after reaching error threshold", evaluator.isStarted());

        // Verify that errorCount reached the threshold (via reflection)
        Field errorCountField = JaninoEventEvaluatorBase.class.getDeclaredField("errorCount");
        errorCountField.setAccessible(true);
        int errorCount = (int) errorCountField.get(evaluator);
        assertEquals("errorCount should equal ERROR_THRESHOLD", JaninoEventEvaluatorBase.ERROR_THRESHOLD, errorCount);
    }

    @Test
    public void testAddAndGetMatcherList() {
        StringEvaluator evaluator = new StringEvaluator("true");
        evaluator.setContext(context);
        evaluator.start();

        Matcher matcher = new Matcher();
        matcher.setContext(context);
        matcher.setRegex(".*");
        matcher.start();

        evaluator.addMatcher(matcher);
        List<Matcher> list = evaluator.getMatcherList();

        assertNotNull("Matcher list should not be null", list);
        assertEquals("Matcher list should contain exactly one matcher", 1, list.size());
        assertSame("The matcher returned should be the one that was added", matcher, list.get(0));
    }
}
