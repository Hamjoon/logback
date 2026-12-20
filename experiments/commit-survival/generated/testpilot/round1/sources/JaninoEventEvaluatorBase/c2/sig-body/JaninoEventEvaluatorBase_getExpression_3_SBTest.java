package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_getExpression_3_SBTest {

    @Test
    public void testGetExpression() {
        // Create a concrete instance of the abstract JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Initially the expression should be null
        assertNull("Expression should be null before it is set", evaluator.getExpression());

        // Set a known expression and verify that getExpression returns it
        String expectedExpression = "level == INFO";
        evaluator.setExpression(expectedExpression);
        assertEquals("getExpression should return the value set via setExpression",
                     expectedExpression, evaluator.getExpression());
    }
}
