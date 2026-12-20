package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JaninoEventEvaluatorBase#setExpression(String)}.
 */
public class JaninoEventEvaluatorBase_setExpression_4_SBTest {

    @Test
    public void testSetExpression() throws Exception {
        // Create a concrete instance of the (abstract) JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // trivial implementation – not used in this test
                return false;
            }

            @Override
            protected Object[] getParameterValues(Object event) {
                // not needed for this test – return an empty array
                return new Object[0];
            }
        };

        // First, set a non‑null expression and verify the internal field is updated
        String expr1 = "levelInt > 20000";
        evaluator.setExpression(expr1);

        Field expressionField = JaninoEventEvaluatorBase.class.getDeclaredField("expression");
        expressionField.setAccessible(true);
        Object storedValue = expressionField.get(evaluator);
        assertEquals("Expression should be stored exactly as supplied", expr1, storedValue);

        // Next, set a different expression and verify the change
        String expr2 = "message.contains(\"error\")";
        evaluator.setExpression(expr2);
        storedValue = expressionField.get(evaluator);
        assertEquals("Expression should be replaceable", expr2, storedValue);

        // Finally, set the expression to null and ensure the field becomes null
        evaluator.setExpression(null);
        storedValue = expressionField.get(evaluator);
        assertNull("Expression should be null after setting null", storedValue);
    }
}
