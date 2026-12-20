package ch.qos.logback.core.boolex;

import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class JaninoEventEvaluatorBase_setExpression_4_STest {

    @Test
    public void testSetExpression() {
        // Create a concrete instance of the abstract JaninoEventEvaluatorBase
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }

            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // Stub implementation – not relevant for this test
                return null;
            }
        };

        String expectedExpression = "level == INFO";
        evaluator.setExpression(expectedExpression);

        // Verify that the expression was stored correctly
        assertEquals(expectedExpression, evaluator.getExpression());
    }
}
