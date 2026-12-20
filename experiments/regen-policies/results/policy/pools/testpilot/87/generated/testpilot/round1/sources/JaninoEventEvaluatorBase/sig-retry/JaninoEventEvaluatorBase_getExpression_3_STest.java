package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_getExpression_3_STest {

    @Test
    public void testGetExpression() {
        // Create a concrete instance via an anonymous subclass (JaninoEventEvaluatorBase is abstract)
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }

            @Override
            protected Object[] getParameterValues(Object event) {
                // Stub implementation – not relevant for this test
                return null;
            }
        };

        // Initially the expression should be null
        assertNull("Expression should be null before being set", evaluator.getExpression());

        // Set an expression and verify the getter returns the same value
        String expr = "level == INFO";
        evaluator.setExpression(expr);
        assertEquals("Getter should return the expression that was set", expr, evaluator.getExpression());

        // Change the expression to another value and verify again
        String newExpr = "message.contains(\"error\")";
        evaluator.setExpression(newExpr);
        assertEquals("Getter should reflect the most recently set expression", newExpr, evaluator.getExpression());

        // Setting the expression to null should result in a null return value
        evaluator.setExpression(null);
        assertNull("Expression should be null after being set to null", evaluator.getExpression());
    }
}
