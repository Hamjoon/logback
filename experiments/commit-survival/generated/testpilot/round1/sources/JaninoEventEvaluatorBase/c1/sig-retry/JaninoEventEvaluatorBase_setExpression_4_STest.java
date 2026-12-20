package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link JaninoEventEvaluatorBase#setExpression(String)}.
 */
public class JaninoEventEvaluatorBase_setExpression_4_STest {

    @Test
    public void testSetExpression() throws Exception {
        // Create a concrete instance of the abstract class
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // dummy implementation – not used in this test
                return false;
            }

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // dummy implementation – not used in this test
                return null;
            }
        };

        // First call to setExpression
        String expr1 = "levelInt > 0";
        evaluator.setExpression(expr1);

        // Verify that the private/protected field 'expression' now holds the supplied value
        Field expressionField = JaninoEventEvaluatorBase.class.getDeclaredField("expression");
        expressionField.setAccessible(true);
        assertEquals("Expression field should contain the value passed to setExpression",
                expr1, expressionField.get(evaluator));

        // Verify that the compiled expression cache is cleared (should be null)
        Field compiledField = JaninoEventEvaluatorBase.class.getDeclaredField("compiledExpression");
        compiledField.setAccessible(true);
        assertNull("Compiled expression should be null after setting a new expression",
                compiledField.get(evaluator));

        // Simulate a compiled expression by manually setting a non‑null value
        Object dummyCompiled = new Object();
        compiledField.set(evaluator, dummyCompiled);
        assertNotNull("Setup: compiledExpression should now be non‑null", compiledField.get(evaluator));

        // Second call to setExpression with a different string should reset the cache again
        String expr2 = "message != null";
        evaluator.setExpression(expr2);

        // Verify the new expression value
        assertEquals("Expression field should be updated to the new value",
                expr2, expressionField.get(evaluator));

        // Verify that the compiled expression cache has been cleared again
        assertNull("Compiled expression should be cleared after a subsequent setExpression call",
                compiledField.get(evaluator));
    }
}
