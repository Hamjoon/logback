package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Test that {@link JaninoEventEvaluatorBase#getExpression()} returns the value
 * set via {@link JaninoEventEvaluatorBase#setExpression(String)}.
 *
 * The abstract class requires an implementation of {@code getParameterValues},
 * which is provided here with a simple stub returning {@code null}.
 */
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

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // Stub implementation – not needed for this test
                return null;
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
