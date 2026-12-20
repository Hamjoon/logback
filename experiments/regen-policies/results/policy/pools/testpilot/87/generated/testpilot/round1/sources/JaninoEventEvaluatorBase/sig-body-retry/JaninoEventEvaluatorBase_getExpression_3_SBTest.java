package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_getExpression_3_SBTest {

    @Test
    public void testGetExpression() {
        // Create an anonymous concrete subclass of the abstract JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not used in this test
                return false;
            }

            @Override
            public Object getParameterValues(Object event) {
                // Stub implementation – not used in this test
                return null;
            }
        };

        // By default the expression should be null
        assertNull("Expression should be null before it is set", evaluator.getExpression());

        // Set a known expression and verify that getExpression returns it
        String expectedExpression = "level == INFO";
        evaluator.setExpression(expectedExpression);
        assertEquals("Expression returned by getExpression() does not match the value set",
                     expectedExpression, evaluator.getExpression());

        // Change the expression to another value and verify again
        String anotherExpression = "message.contains(\"error\")";
        evaluator.setExpression(anotherExpression);
        assertEquals("Expression should reflect the most recent value set",
                     anotherExpression, evaluator.getExpression());
    }
}
