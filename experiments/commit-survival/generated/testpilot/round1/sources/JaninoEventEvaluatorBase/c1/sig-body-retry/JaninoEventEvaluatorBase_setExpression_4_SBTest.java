package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Test that {@link JaninoEventEvaluatorBase#setExpression(String)} correctly stores
 * and clears the {@code expression} field.
 */
public class JaninoEventEvaluatorBase_setExpression_4_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JaninoEventEvaluatorBase}
     * required for the test. The abstract {@code getParameterValues} method is
     * implemented to return an empty map because the test does not depend on its
     * behaviour.
     */
    private static class ConcreteEvaluator extends JaninoEventEvaluatorBase {
        @Override
        protected Map<String, Object> getParameterValues(Object event) {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetExpression() throws Exception {
        // Create a concrete instance of the abstract base class
        JaninoEventEvaluatorBase evaluator = new ConcreteEvaluator();

        // Verify that a non‑null expression is stored correctly
        String expr = "event.level == INFO";
        evaluator.setExpression(expr);

        Field expressionField = JaninoEventEvaluatorBase.class.getDeclaredField("expression");
        expressionField.setAccessible(true);
        Object storedValue = expressionField.get(evaluator);
        assertEquals(
                "The expression field should contain the value passed to setExpression()",
                expr,
                storedValue
        );

        // Verify that setting a null expression clears the field
        evaluator.setExpression(null);
        Object clearedValue = expressionField.get(evaluator);
        assertNull(
                "The expression field should be null after setting a null expression",
                clearedValue
        );
    }
}
