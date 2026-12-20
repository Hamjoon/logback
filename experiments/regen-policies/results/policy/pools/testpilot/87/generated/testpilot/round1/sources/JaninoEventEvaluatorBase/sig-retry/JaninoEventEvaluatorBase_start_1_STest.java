package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link JaninoEventEvaluatorBase#start()}.
 */
public class JaninoEventEvaluatorBase_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract base class via an anonymous subclass.
        JaninoEventEvaluatorBase<Object> evaluator = new JaninoEventEvaluatorBase<Object>() {
            @Override
            protected Object[] getParameterValues(Object event) {
                // No parameters are required for the simple expression used in this test.
                return new Object[0];
            }
        };

        // Supply a simple, always‑true expression that Janino can compile.
        evaluator.setExpression("return true;");

        // Invoke the method under test.
        evaluator.start();

        // The evaluator should now be marked as started.
        assertTrue("Evaluator should be started after a successful start()", evaluator.isStarted());

        // Verify that the compiled expression works as expected.
        Object dummyEvent = new Object(); // a placeholder event instance
        assertTrue("Evaluator should evaluate the expression to true", evaluator.evaluate(dummyEvent));
    }
}
