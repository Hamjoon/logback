package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_getExpression_3_STest {

    @Test
    public void testGetExpression() {
        // Create a minimal concrete subclass of the abstract JaninoEventEvaluatorBase.
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            protected void compileExpression() throws Exception {
                // No compilation needed for this test.
            }

            @Override
            protected Object[] getParameterValues(Object event) {
                // No parameters are required for this test.
                return new Object[0];
            }
        };

        // By default the expression should be null.
        assertNull("Expression should be null before it is set", evaluator.getExpression());

        // Set a known expression and verify that the getter returns the same value.
        String expectedExpression = "level == INFO";
        evaluator.setExpression(expectedExpression);
        assertEquals("Getter should return the expression that was set", expectedExpression, evaluator.getExpression());
    }
}
