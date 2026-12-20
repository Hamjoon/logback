package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.JaninoEventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JaninoEventEvaluatorBase#getExpression()}.
 */
public class JaninoEventEvaluatorBase_getExpression_3_STest {

    @Test
    public void testGetExpression() {
        // Create a concrete instance of JaninoEventEvaluatorBase via an anonymous subclass.
        JaninoEventEvaluatorBase evaluator = new JaninoEventEvaluatorBase() {
            // No additional behaviour needed for this test.
        };

        // Initially the expression should be null.
        assertNull("Expression should be null before being set", evaluator.getExpression());

        // Define a test expression.
        String testExpression = "level == INFO";

        // Set the expression using the protected setter (exposed via the public API).
        evaluator.setExpression(testExpression);

        // Verify that getExpression returns the exact value that was set.
        assertThat("Expression returned by getExpression() should match the set value",
                evaluator.getExpression(),
                Matchers.equalTo(testExpression));
    }
}
