package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link JaninoEventEvaluatorBase#getExpression()}.
 */
public class JaninoEventEvaluatorBase_getExpression_3_STest {

    @Test
    public void testGetExpression() {
        // Create a concrete instance of JaninoEventEvaluatorBase via an anonymous subclass.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            // Minimal implementation of the abstract method required by JaninoEventEvaluatorBase.
            @Override
            public Map<String, Object> getParameterValues(Object event) {
                // For the purpose of this test the parameter map is irrelevant.
                return Collections.emptyMap();
            }
        };

        // Initially the expression should be null.
        assertNull("Expression should be null before being set", evaluator.getExpression());

        // Define a test expression.
        String testExpression = "level == INFO";

        // Set the expression using the protected setter (accessible because the test is in the same package).
        evaluator.setExpression(testExpression);

        // Verify that getExpression returns the exact value that was set.
        assertThat("Expression returned by getExpression() should match the set value",
                evaluator.getExpression(),
                Matchers.equalTo(testExpression));
    }
}
