package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link JaninoEventEvaluatorBase#setExpression(String)}.
 */
public class JaninoEventEvaluatorBase_setExpression_4_STest {

    @Test
    public void testSetExpression() throws Exception {
        // Create a minimal concrete subclass of the abstract base class.
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // The actual evaluation logic is irrelevant for this test.
                return false;
            }

            @Override
            protected Map<String, Object> getParameterValues(Object event) {
                // No parameters are needed for this test.
                return Collections.emptyMap();
            }
        };

        // The expression we will set.
        String testExpression = "event != null";

        // Invoke the method under test.
        evaluator.setExpression(testExpression);

        // Use reflection to verify that the internal 'expression' field was updated.
        Field expressionField = JaninoEventEvaluatorBase.class.getDeclaredField("expression");
        expressionField.setAccessible(true);
        Object fieldValue = expressionField.get(evaluator);
        assertEquals("The expression field should contain the value passed to setExpression",
                     testExpression, fieldValue);

        // The compiled expression object (named 'expressionObject' in the source) should be cleared.
        // Not all versions of Logback expose this field, so we check its existence first.
        try {
            Field compiledField = JaninoEventEvaluatorBase.class.getDeclaredField("expressionObject");
            compiledField.setAccessible(true);
            Object compiledValue = compiledField.get(evaluator);
            assertNull("The compiled expression should be cleared after setExpression", compiledValue);
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist in the version under test, the test still passes.
        }
    }
}
