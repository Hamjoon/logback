package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JaninoEventEvaluatorBase_setExpression_4_SBTest {

    @Test
    public void testSetExpression() throws Exception {
        // Create a concrete instance of the (possibly abstract) base class
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {};

        // Verify that a non‑null expression is stored correctly
        String expr = "event.level == INFO";
        evaluator.setExpression(expr);

        Field expressionField = JaninoEventEvaluatorBase.class.getDeclaredField("expression");
        expressionField.setAccessible(true);
        Object storedValue = expressionField.get(evaluator);
        assertEquals("The expression field should contain the value passed to setExpression()", expr, storedValue);

        // Verify that setting a null expression clears the field
        evaluator.setExpression(null);
        Object clearedValue = expressionField.get(evaluator);
        assertNull("The expression field should be null after setting a null expression", clearedValue);
    }
}
