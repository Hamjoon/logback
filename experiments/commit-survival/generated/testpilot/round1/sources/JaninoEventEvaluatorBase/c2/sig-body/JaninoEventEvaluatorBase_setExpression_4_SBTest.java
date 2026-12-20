package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JaninoEventEvaluatorBase#setExpression(String)}.
 */
public class JaninoEventEvaluatorBase_setExpression_4_SBTest {

    @Test
    public void testSetExpression() throws Exception {
        // JaninoEventEvaluatorBase may be abstract; create an anonymous concrete subclass.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            // No additional behaviour needed for this test.
        };

        // First expression
        String expr1 = "event.level == INFO";
        evaluator.setExpression(expr1);

        // Verify that the private field 'expression' now holds expr1
        Field expressionField = JaninoEventEvaluatorBase.class.getDeclaredField("expression");
        expressionField.setAccessible(true);
        Object storedValue1 = expressionField.get(evaluator);
        assertEquals("Expression should be stored correctly after first setExpression call", expr1, storedValue1);

        // Change the expression
        String expr2 = "event.message.contains(\"error\")";
        evaluator.setExpression(expr2);

        // Verify that the field has been updated
        Object storedValue2 = expressionField.get(evaluator);
        assertEquals("Expression should be updated correctly after second setExpression call", expr2, storedValue2);
    }
}
