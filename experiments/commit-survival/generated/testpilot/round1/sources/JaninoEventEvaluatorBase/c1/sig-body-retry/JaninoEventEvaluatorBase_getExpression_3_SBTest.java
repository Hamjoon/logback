package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_getExpression_3_SBTest {

    @Test
    public void testGetExpression() {
        // Create an anonymous concrete subclass of the abstract JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // Stub implementation required to satisfy the abstract contract
                return Collections.emptyMap();
            }
        };

        // Initially the expression should be null
        assertNull("Expression should be null before it is set", evaluator.getExpression());

        // Set a known expression and verify that getExpression returns it
        String expectedExpression = "level == INFO";
        evaluator.setExpression(expectedExpression);
        assertEquals("getExpression should return the expression that was set",
                     expectedExpression, evaluator.getExpression());
    }
}
